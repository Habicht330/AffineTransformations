package com.cgvsu.math;

/**
 * Матрица 4x4 для аффинных преобразований в однородных координатах.
 * Используется соглашение "вектор-столбец": v' = M * v, где v = (x, y, z, 1).
 * Поэтому составная матрица читается справа налево:
 * M = T * Rz * Ry * Rx * S  означает "сначала масштаб, потом повороты, потом перенос".
 */
public class Matrix4f {
    private final float[][] m = new float[4][4];

    public Matrix4f() {
    }

    public Matrix4f(float[][] values) {
        if (values.length != 4) {
            throw new IllegalArgumentException("Матрица должна быть 4x4");
        }
        for (int i = 0; i < 4; i++) {
            if (values[i].length != 4) {
                throw new IllegalArgumentException("Матрица должна быть 4x4");
            }
            System.arraycopy(values[i], 0, m[i], 0, 4);
        }
    }

    public float get(int row, int col) {
        return m[row][col];
    }

    public void set(int row, int col, float value) {
        m[row][col] = value;
    }

    // ---------- Фабрики матриц преобразований ----------

    public static Matrix4f identity() {
        Matrix4f r = new Matrix4f();
        for (int i = 0; i < 4; i++) {
            r.m[i][i] = 1;
        }
        return r;
    }

    /** Перенос на вектор (tx, ty, tz). */
    public static Matrix4f translation(float tx, float ty, float tz) {
        Matrix4f r = identity();
        r.m[0][3] = tx;
        r.m[1][3] = ty;
        r.m[2][3] = tz;
        return r;
    }

    /** Масштабирование вдоль осей (sx, sy, sz); значения < 1 сжимают, > 1 растягивают. */
    public static Matrix4f scale(float sx, float sy, float sz) {
        Matrix4f r = identity();
        r.m[0][0] = sx;
        r.m[1][1] = sy;
        r.m[2][2] = sz;
        return r;
    }

    /** Поворот вокруг оси X на угол в радианах (правая система координат, против часовой при взгляде с +X). */
    public static Matrix4f rotationX(float angleRad) {
        float c = (float) Math.cos(angleRad);
        float s = (float) Math.sin(angleRad);
        Matrix4f r = identity();
        r.m[1][1] = c;
        r.m[1][2] = -s;
        r.m[2][1] = s;
        r.m[2][2] = c;
        return r;
    }

    /** Поворот вокруг оси Y на угол в радианах. */
    public static Matrix4f rotationY(float angleRad) {
        float c = (float) Math.cos(angleRad);
        float s = (float) Math.sin(angleRad);
        Matrix4f r = identity();
        r.m[0][0] = c;
        r.m[0][2] = s;
        r.m[2][0] = -s;
        r.m[2][2] = c;
        return r;
    }

    /** Поворот вокруг оси Z на угол в радианах. */
    public static Matrix4f rotationZ(float angleRad) {
        float c = (float) Math.cos(angleRad);
        float s = (float) Math.sin(angleRad);
        Matrix4f r = identity();
        r.m[0][0] = c;
        r.m[0][1] = -s;
        r.m[1][0] = s;
        r.m[1][1] = c;
        return r;
    }

    // ---------- Операции ----------

    /** Произведение this * other (сначала применяется other, затем this). */
    public Matrix4f multiply(Matrix4f other) {
        Matrix4f r = new Matrix4f();
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                float sum = 0;
                for (int k = 0; k < 4; k++) {
                    sum += m[i][k] * other.m[k][j];
                }
                r.m[i][j] = sum;
            }
        }
        return r;
    }

    public Matrix4f transposed() {
        Matrix4f r = new Matrix4f();
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                r.m[i][j] = m[j][i];
            }
        }
        return r;
    }

    /** Преобразование точки: считается (x, y, z, 1), результат делится на w (для аффинных w = 1). */
    public Vector3f transformPoint(Vector3f v) {
        float x = m[0][0] * v.x + m[0][1] * v.y + m[0][2] * v.z + m[0][3];
        float y = m[1][0] * v.x + m[1][1] * v.y + m[1][2] * v.z + m[1][3];
        float z = m[2][0] * v.x + m[2][1] * v.y + m[2][2] * v.z + m[2][3];
        float w = m[3][0] * v.x + m[3][1] * v.y + m[3][2] * v.z + m[3][3];
        if (Math.abs(w) > Vector3f.EPS && Math.abs(w - 1) > Vector3f.EPS) {
            return new Vector3f(x / w, y / w, z / w);
        }
        return new Vector3f(x, y, z);
    }

    /** Преобразование направления: (x, y, z, 0), перенос не влияет. */
    public Vector3f transformDirection(Vector3f v) {
        return new Vector3f(
                m[0][0] * v.x + m[0][1] * v.y + m[0][2] * v.z,
                m[1][0] * v.x + m[1][1] * v.y + m[1][2] * v.z,
                m[2][0] * v.x + m[2][1] * v.y + m[2][2] * v.z);
    }

    public boolean equals(Matrix4f other) {
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                if (Math.abs(m[i][j] - other.m[i][j]) > 1e-5f) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                sb.append(String.format(java.util.Locale.US, "%9.4f", m[i][j]));
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}
