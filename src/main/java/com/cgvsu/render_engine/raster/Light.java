package com.cgvsu.render_engine.raster;

public record Light(double x, double y, double z, double ambient) {
    public Light {
        double length = Math.sqrt(x * x + y * y + z * z);
        if (!Double.isFinite(length) || length == 0 || !Double.isFinite(ambient) || ambient < 0 || ambient > 1) {
            throw new IllegalArgumentException("Invalid light");
        }
        x /= length;
        y /= length;
        z /= length;
    }

    public double intensity(double nx, double ny, double nz) {
        double length = Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (length == 0 || !Double.isFinite(length)) {
            return ambient;
        }
        double cosine = Math.max(0, Math.min(1, (nx * x + ny * y + nz * z) / length));
        return ambient + (1 - ambient) * cosine;
    }

    public int illuminate(int argb, double nx, double ny, double nz) {
        double intensity = intensity(nx, ny, nz);
        int red = (int) Math.round(((argb >>> 16) & 255) * intensity);
        int green = (int) Math.round(((argb >>> 8) & 255) * intensity);
        int blue = (int) Math.round((argb & 255) * intensity);
        return (argb & 0xff000000) | (red << 16) | (green << 8) | blue;
    }
}
