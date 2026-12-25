package com.cgvsu.render_engine.raster;

import java.util.Arrays;

public final class ZBuffer {
    private final int width;
    private final int height;
    private final float[] depths;

    public ZBuffer(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Invalid buffer size");
        }
        this.width = width;
        this.height = height;
        this.depths = new float[Math.multiplyExact(width, height)];
        clear();
    }

    public void clear() {
        Arrays.fill(depths, Float.POSITIVE_INFINITY);
    }

    public boolean testAndSet(int x, int y, float depth) {
        if (!contains(x, y) || !Float.isFinite(depth)) {
            return false;
        }
        int index = y * width + x;
        if (depth >= depths[index]) {
            return false;
        }
        depths[index] = depth;
        return true;
    }

    public boolean isVisible(int x, int y, float depth, float bias) {
        return contains(x, y) && Float.isFinite(depth) && depth <= depths[y * width + x] + bias;
    }

    public float get(int x, int y) {
        if (!contains(x, y)) {
            throw new IndexOutOfBoundsException();
        }
        return depths[y * width + x];
    }

    private boolean contains(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }
}
