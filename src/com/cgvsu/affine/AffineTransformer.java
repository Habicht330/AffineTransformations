package com.cgvsu.affine;

import com.cgvsu.math.Matrix4f;
import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;

import java.util.ArrayList;

/**
 * Аффинные преобразования модели. Каждая операция задаётся матрицей 4x4.
 * Порядок применения к вершинам: масштаб -> поворот X -> поворот Y -> поворот Z -> перенос,
 * т.е. итоговая матрица M = T * Rz * Ry * Rx * S.
 */
public class AffineTransformer {

    /** Параметры преобразования. Углы в градусах. */
    public static class Params {
        public float tx = 0, ty = 0, tz = 0;
        public float rotX = 0, rotY = 0, rotZ = 0;
        public float sx = 1, sy = 1, sz = 1;

        public Params() {
        }

        public Params(float tx, float ty, float tz,
                      float rotX, float rotY, float rotZ,
                      float sx, float sy, float sz) {
            this.tx = tx;
            this.ty = ty;
            this.tz = tz;
            this.rotX = rotX;
            this.rotY = rotY;
            this.rotZ = rotZ;
            this.sx = sx;
            this.sy = sy;
            this.sz = sz;
        }
    }

    public static Matrix4f translationMatrix(float tx, float ty, float tz) {
        return Matrix4f.translation(tx, ty, tz);
    }

    public static Matrix4f rotationMatrix(float degX, float degY, float degZ) {
        Matrix4f rx = Matrix4f.rotationX((float) Math.toRadians(degX));
        Matrix4f ry = Matrix4f.rotationY((float) Math.toRadians(degY));
        Matrix4f rz = Matrix4f.rotationZ((float) Math.toRadians(degZ));
        return rz.multiply(ry).multiply(rx);
    }

    public static Matrix4f scaleMatrix(float sx, float sy, float sz) {
        return Matrix4f.scale(sx, sy, sz);
    }

    /** Итоговая матрица модели M = T * R * S. */
    public static Matrix4f buildMatrix(Params p) {
        Matrix4f t = translationMatrix(p.tx, p.ty, p.tz);
        Matrix4f r = rotationMatrix(p.rotX, p.rotY, p.rotZ);
        Matrix4f s = scaleMatrix(p.sx, p.sy, p.sz);
        return t.multiply(r).multiply(s);
    }

    /**
     * Матрица для нормалей: поворот и обратный масштаб, перенос не применяется.
     * Это то же, что обратная транспонированная левая верхняя 3x3 часть M = T*R*S: (R*S^-1).
     * При неравномерном масштабе так нормали остаются перпендикулярными поверхности.
     */
    public static Matrix4f buildNormalMatrix(Params p) {
        if (Math.abs(p.sx) < Vector3f.EPS || Math.abs(p.sy) < Vector3f.EPS || Math.abs(p.sz) < Vector3f.EPS) {
            throw new IllegalArgumentException("Масштаб по оси не может быть нулевым");
        }
        Matrix4f r = rotationMatrix(p.rotX, p.rotY, p.rotZ);
        Matrix4f invS = scaleMatrix(1 / p.sx, 1 / p.sy, 1 / p.sz);
        return r.multiply(invS);
    }

    /** Применяет преобразование и возвращает НОВУЮ модель, исходная не меняется. */
    public static Model transform(Model model, Params p) {
        if (Math.abs(p.sx) < Vector3f.EPS || Math.abs(p.sy) < Vector3f.EPS || Math.abs(p.sz) < Vector3f.EPS) {
            throw new IllegalArgumentException("Масштаб по оси не может быть нулевым");
        }
        return transform(model, buildMatrix(p), buildNormalMatrix(p));
    }

    public static Model transform(Model model, Matrix4f modelMatrix, Matrix4f normalMatrix) {
        Model result = new Model();

        for (Vector3f v : model.vertices) {
            result.vertices.add(modelMatrix.transformPoint(v));
        }
        for (Vector3f n : model.normals) {
            result.normals.add(normalMatrix.transformDirection(n).normalized());
        }
        // Текстурные координаты и топология полигонов не меняются
        result.textureVertices.addAll(model.textureVertices);
        for (Polygon src : model.polygons) {
            Polygon copy = new Polygon();
            copy.setVertexIndices(new ArrayList<>(src.getVertexIndices()));
            // Пустые списки (нет текстур/нормалей) не устанавливаем: в сеттерах Polygon стоит assert size >= 3
            if (!src.getTextureVertexIndices().isEmpty()) {
                copy.setTextureVertexIndices(new ArrayList<>(src.getTextureVertexIndices()));
            }
            if (!src.getNormalIndices().isEmpty()) {
                copy.setNormalIndices(new ArrayList<>(src.getNormalIndices()));
            }
            result.polygons.add(copy);
        }
        return result;
    }
}
