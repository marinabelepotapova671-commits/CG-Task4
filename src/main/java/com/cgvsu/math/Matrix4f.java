package com.cgvsu.math;

public final class Matrix4f {
    private final double[] m;

    public Matrix4f(double... values) {
        if (values.length != 16) throw new IllegalArgumentException("Expected 4x4 matrix");
        m = values.clone();
    }

    public static Matrix4f identity() {
        return scale(1, 1, 1);
    }

    public static Matrix4f scale(double x, double y, double z) {
        return new Matrix4f(x, 0, 0, 0, 0, y, 0, 0, 0, 0, z, 0, 0, 0, 0, 1);
    }

    public static Matrix4f translation(double x, double y, double z) {
        return new Matrix4f(1, 0, 0, x, 0, 1, 0, y, 0, 0, 1, z, 0, 0, 0, 1);
    }

    public static Matrix4f rotation(int axis, double degrees) {
        if (axis < 0 || axis > 2) throw new IllegalArgumentException("Unknown axis");
        int a = (axis + 1) % 3, b = (axis + 2) % 3;
        double angle = Math.toRadians(degrees);
        Matrix4f r = identity();
        r.m[5 * a] = r.m[5 * b] = Math.cos(angle);
        r.m[4 * a + b] = -Math.sin(angle);
        r.m[4 * b + a] = Math.sin(angle);
        return r;
    }

    public Matrix4f mul(Matrix4f other) {
        double[] out = new double[16];
        for (int i = 0; i < 4; i++)
            for (int j = 0; j < 4; j++)
                for (int k = 0; k < 4; k++) out[4 * i + j] += m[4 * i + k] * other.m[4 * k + j];
        return new Matrix4f(out);
    }

    public double row(int row, Vector3f v, double w) {
        int i = 4 * row;
        return m[i] * v.x + m[i + 1] * v.y + m[i + 2] * v.z + m[i + 3] * w;
    }

    public Vector3f apply(Vector3f v, double w) {
        return new Vector3f((float) row(0, v, w), (float) row(1, v, w), (float) row(2, v, w));
    }

    public double determinant3() {
        return m[0] * (m[5] * m[10] - m[6] * m[9])
                - m[1] * (m[4] * m[10] - m[6] * m[8])
                + m[2] * (m[4] * m[9] - m[5] * m[8]);
    }

    public Matrix4f normalMatrix() {
        double d = determinant3();
        if (d == 0) throw new IllegalArgumentException("Zero scale");
        double[] result = new double[16];
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++) {
                int a = 4 * ((i + 1) % 3), b = 4 * ((i + 2) % 3), c = (j + 1) % 3, e = (j + 2) % 3;
                result[4 * i + j] = (m[a + c] * m[b + e] - m[a + e] * m[b + c]) / d;
            }
        result[15] = 1;
        return new Matrix4f(result);
    }
}
