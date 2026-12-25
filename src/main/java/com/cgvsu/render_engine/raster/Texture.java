package com.cgvsu.render_engine.raster;

public final class Texture {
    private final int width;
    private final int height;
    private final int[] pixels;

    public Texture(int width, int height, int[] pixels) {
        if (width <= 0 || height <= 0 || pixels.length != Math.multiplyExact(width, height)) {
            throw new IllegalArgumentException("Invalid texture size");
        }
        this.width = width;
        this.height = height;
        this.pixels = pixels.clone();
    }

    public int sample(double u, double v) {
        double clampedU = Math.max(0, Math.min(1, u));
        double clampedV = Math.max(0, Math.min(1, v));
        int x = (int) Math.round(clampedU * (width - 1));
        int y = (int) Math.round((1 - clampedV) * (height - 1));
        return 0xff000000 | (pixels[y * width + x] & 0x00ffffff);
    }
}
