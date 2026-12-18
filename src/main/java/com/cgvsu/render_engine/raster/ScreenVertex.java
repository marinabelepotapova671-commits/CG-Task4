package com.cgvsu.render_engine.raster;

public record ScreenVertex(double x, double y, double z, double inverseW,
                           double nx, double ny, double nz, double u, double v) {
    public static ScreenVertex from(ClipVertex vertex, int width, int height) {
        double inverseW = 1 / vertex.w();
        return new ScreenVertex(
                (vertex.x() * inverseW + 1) * width * 0.5,
                (1 - vertex.y() * inverseW) * height * 0.5,
                vertex.z() * inverseW, inverseW,
                vertex.nx(), vertex.ny(), vertex.nz(), vertex.u(), vertex.v());
    }
}
