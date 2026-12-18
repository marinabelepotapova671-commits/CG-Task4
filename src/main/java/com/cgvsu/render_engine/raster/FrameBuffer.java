package com.cgvsu.render_engine.raster;

import java.util.Arrays;

public final class FrameBuffer {
    private final int width;
    private final int height;
    private final int[] pixels;
    private final ZBuffer zBuffer;

    public FrameBuffer(int width, int height) {
        this.zBuffer = new ZBuffer(width, height);
        this.width = width;
        this.height = height;
        this.pixels = new int[Math.multiplyExact(width, height)];
        clear(0xfff4f4f4);
    }

    public void clear(int color) {
        Arrays.fill(pixels, color);
        zBuffer.clear();
    }

    public int width() { return width; }
    public int height() { return height; }
    public ZBuffer depth() { return zBuffer; }
    public int colorAt(int x, int y) { return pixels[y * width + x]; }

    public void setColor(int x, int y, int color) {
        pixels[y * width + x] = color;
    }

    public void copyPixelsTo(int[] destination) {
        if (destination.length != pixels.length) {
            throw new IllegalArgumentException("Incorrect pixel array size");
        }
        System.arraycopy(pixels, 0, destination, 0, pixels.length);
    }
}
