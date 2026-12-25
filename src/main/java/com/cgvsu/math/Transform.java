package com.cgvsu.math;

public record Transform(
        double tx,
        double ty,
        double tz,
        double rx,
        double ry,
        double rz,
        double sx,
        double sy,
        double sz) {
    public static final Transform IDENTITY = new Transform(0, 0, 0, 0, 0, 0, 1, 1, 1);

    public Transform {
        for (double v : new double[] {tx, ty, tz, rx, ry, rz, sx, sy, sz})
            if (!Double.isFinite(v) || Math.abs(v) > 1e8)
                throw new IllegalArgumentException("Допустимы числа от −10⁸ до 10⁸");
        if (Math.min(Math.abs(sx), Math.min(Math.abs(sy), Math.abs(sz))) < 1e-6)
            throw new IllegalArgumentException("Модуль масштаба должен быть не меньше 0.000001");
    }

    public Matrix4f matrix() {
        return Matrix4f.translation(tx, ty, tz)
                .mul(Matrix4f.rotation(2, rz))
                .mul(Matrix4f.rotation(1, ry))
                .mul(Matrix4f.rotation(0, rx))
                .mul(Matrix4f.scale(sx, sy, sz));
    }
}
