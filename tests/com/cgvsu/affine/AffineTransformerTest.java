package com.cgvsu.affine;

import com.cgvsu.math.Matrix4f;
import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.objreader.ObjReader;
import com.cgvsu.objwriter.ObjWriter;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class AffineTransformerTest {

    @Test
    public void testTranslation() {
        Vector3f r = Matrix4f.translation(1, 2, 3).transformPoint(new Vector3f(1, 1, 1));
        Assertions.assertTrue(r.equals(new Vector3f(2, 3, 4)));
    }

    @Test
    public void testTranslationDoesNotAffectDirection() {
        Vector3f r = Matrix4f.translation(1, 2, 3).transformDirection(new Vector3f(1, 1, 1));
        Assertions.assertTrue(r.equals(new Vector3f(1, 1, 1)));
    }

    @Test
    public void testScale() {
        Vector3f r = Matrix4f.scale(2, 0.5f, -1).transformPoint(new Vector3f(1, 4, 3));
        Assertions.assertTrue(r.equals(new Vector3f(2, 2, -3)));
    }

    @Test
    public void testRotationX90() {
        Vector3f r = Matrix4f.rotationX((float) Math.PI / 2).transformPoint(new Vector3f(0, 1, 0));
        Assertions.assertTrue(r.equals(new Vector3f(0, 0, 1), 1e-6f));
    }

    @Test
    public void testRotationY90() {
        Vector3f r = Matrix4f.rotationY((float) Math.PI / 2).transformPoint(new Vector3f(0, 0, 1));
        Assertions.assertTrue(r.equals(new Vector3f(1, 0, 0), 1e-6f));
    }

    @Test
    public void testRotationZ90() {
        Vector3f r = Matrix4f.rotationZ((float) Math.PI / 2).transformPoint(new Vector3f(1, 0, 0));
        Assertions.assertTrue(r.equals(new Vector3f(0, 1, 0), 1e-6f));
    }

    @Test
    public void testCompositeOrderScaleRotateTranslate() {
        AffineTransformer.Params p = new AffineTransformer.Params(1, 2, 3, 0, 0, 90, 2, 1, 1);
        Vector3f r = AffineTransformer.buildMatrix(p).transformPoint(new Vector3f(1, 0, 0));
        Assertions.assertTrue(r.equals(new Vector3f(1, 4, 3), 1e-6f));
    }

    @Test
    public void testIdentityLeavesModelUnchanged() {
        Model m = ObjReader.read("v 1 2 3\nv 4 5 6\nv 7 8 9\nf 1 2 3\n");
        Model r = AffineTransformer.transform(m, new AffineTransformer.Params());
        for (int i = 0; i < 3; i++) {
            Assertions.assertTrue(m.vertices.get(i).equals(r.vertices.get(i)));
        }
    }

    @Test
    public void testOriginalModelIsNotModified() {
        Model m = ObjReader.read("v 1 2 3\nv 4 5 6\nv 7 8 9\nf 1 2 3\n");
        AffineTransformer.transform(m, new AffineTransformer.Params(10, 0, 0, 0, 0, 0, 1, 1, 1));
        Assertions.assertTrue(m.vertices.get(0).equals(new Vector3f(1, 2, 3)));
    }

    @Test
    public void testZeroScaleThrows() {
        Model m = ObjReader.read("v 1 2 3\nv 4 5 6\nv 7 8 9\nf 1 2 3\n");
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> AffineTransformer.transform(m, new AffineTransformer.Params(0, 0, 0, 0, 0, 0, 0, 1, 1)));
    }

    @Test
    public void testNormalStaysPerpendicularUnderNonUniformScale() {
        // Плоскость x + y = const, нормаль (1,1,0)/sqrt2. После масштаба x*2 нормаль должна стать (1,2,0)/sqrt5... т.е. (0.5,1,0) нормированная
        Model m = ObjReader.read("v 0 0 0\nv 1 -1 0\nv 0 0 1\nvn 1 1 0\nf 1//1 2//1 3//1\n");
        Model r = AffineTransformer.transform(m, new AffineTransformer.Params(0, 0, 0, 0, 0, 0, 2, 1, 1));
        Vector3f edge = new Vector3f(
                r.vertices.get(1).x - r.vertices.get(0).x,
                r.vertices.get(1).y - r.vertices.get(0).y,
                r.vertices.get(1).z - r.vertices.get(0).z);
        Vector3f n = r.normals.get(0);
        float dot = edge.x * n.x + edge.y * n.y + edge.z * n.z;
        Assertions.assertEquals(0f, dot, 1e-5f);
    }

    @Test
    public void testWriterReaderRoundTrip() {
        String src = "v 1 2 3\nv 4 5 6\nv 7 8 9\nvt 0 0\nvt 1 0\nvt 0 1\nvn 0 0 1\nf 1/1/1 2/2/1 3/3/1\n";
        Model m = ObjReader.read(src);
        Model back = ObjReader.read(ObjWriter.toObjString(m));
        Assertions.assertEquals(3, back.vertices.size());
        Assertions.assertEquals(3, back.textureVertices.size());
        Assertions.assertEquals(1, back.normals.size());
        Assertions.assertEquals(m.polygons.get(0).getVertexIndices(), back.polygons.get(0).getVertexIndices());
        Assertions.assertEquals(m.polygons.get(0).getTextureVertexIndices(), back.polygons.get(0).getTextureVertexIndices());
        Assertions.assertEquals(m.polygons.get(0).getNormalIndices(), back.polygons.get(0).getNormalIndices());
    }
}
