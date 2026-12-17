package com.cgvsu.objwriter;

import com.cgvsu.math.Vector2f;
import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

/** Сохранение модели в формат OBJ (индексы в файле начинаются с единицы). */
public class ObjWriter {

    public static void write(Model model, Path path) throws IOException {
        Files.writeString(path, toObjString(model));
    }

    public static String toObjString(Model model) {
        StringBuilder sb = new StringBuilder();
        sb.append("# Saved by AffineTransformations\n");

        for (Vector3f v : model.vertices) {
            sb.append(String.format(Locale.US, "v %f %f %f\n", v.x, v.y, v.z));
        }
        for (Vector2f vt : model.textureVertices) {
            sb.append(String.format(Locale.US, "vt %f %f\n", vt.x, vt.y));
        }
        for (Vector3f vn : model.normals) {
            sb.append(String.format(Locale.US, "vn %f %f %f\n", vn.x, vn.y, vn.z));
        }
        for (Polygon p : model.polygons) {
            sb.append(faceLine(p));
        }
        return sb.toString();
    }

    private static String faceLine(Polygon p) {
        List<Integer> vi = p.getVertexIndices();
        List<Integer> ti = p.getTextureVertexIndices();
        List<Integer> ni = p.getNormalIndices();
        boolean hasTex = ti.size() == vi.size();
        boolean hasNormal = ni.size() == vi.size();

        StringBuilder sb = new StringBuilder("f");
        for (int i = 0; i < vi.size(); i++) {
            sb.append(' ').append(vi.get(i) + 1);
            if (hasTex && hasNormal) {
                sb.append('/').append(ti.get(i) + 1).append('/').append(ni.get(i) + 1);
            } else if (hasTex) {
                sb.append('/').append(ti.get(i) + 1);
            } else if (hasNormal) {
                sb.append("//").append(ni.get(i) + 1);
            }
        }
        return sb.append('\n').toString();
    }
}
