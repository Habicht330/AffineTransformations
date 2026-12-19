package com.cgvsu.math;

public class Vector3f {
    public static final float EPS = 1e-7f;

    public float x, y, z;

    public Vector3f(float x, float y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public float length() {
        return (float) Math.sqrt(x * x + y * y + z * z);
    }

    /** Возвращает нормализованную копию; нулевой вектор возвращается как есть. */
    public Vector3f normalized() {
        float len = length();
        if (len < EPS) {
            return new Vector3f(x, y, z);
        }
        return new Vector3f(x / len, y / len, z / len);
    }

    public boolean equals(Vector3f other) {
        return Math.abs(x - other.x) < EPS && Math.abs(y - other.y) < EPS && Math.abs(z - other.z) < EPS;
    }

    /** Сравнение с заданной точностью (повороты на float дают погрешность ~1e-7). */
    public boolean equals(Vector3f other, float eps) {
        return Math.abs(x - other.x) < eps && Math.abs(y - other.y) < eps && Math.abs(z - other.z) < eps;
    }

    @Override
    public String toString() {
        return "(" + x + ", " + y + ", " + z + ")";
    }
}
