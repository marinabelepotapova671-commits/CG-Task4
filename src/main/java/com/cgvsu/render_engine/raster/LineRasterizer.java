package com.cgvsu.render_engine.raster;

public final class LineRasterizer {
    private static final float DEPTH_BIAS = 0.00005f;

    public void draw(FrameBuffer frame, ScreenVertex a, ScreenVertex b, int color) {
        double dx = b.x() - a.x(), dy = b.y() - a.y();
        int steps = (int) Math.ceil(Math.max(Math.abs(dx), Math.abs(dy)));
        for (int i = 0; i <= steps; i++) {
            double t = steps == 0 ? 0 : (double) i / steps;
            int x = (int) Math.floor(a.x() + dx * t);
            int y = (int) Math.floor(a.y() + dy * t);
            float z = (float) (a.z() + (b.z() - a.z()) * t);
            if (frame.depth().isVisible(x, y, z, DEPTH_BIAS)) {
                frame.setColor(x, y, color);
            }
        }
    }
}
