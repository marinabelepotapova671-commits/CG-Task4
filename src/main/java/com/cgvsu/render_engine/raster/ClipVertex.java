package com.cgvsu.render_engine.raster;

public record ClipVertex(double x, double y, double z, double w,
                         double nx, double ny, double nz, double u, double v) {
    public ClipVertex withUv(double u, double v) {
        return new ClipVertex(x, y, z, w, nx, ny, nz, u, v);
    }

    public ClipVertex interpolate(ClipVertex other, double t) {
        return new ClipVertex(
                mix(x, other.x, t), mix(y, other.y, t), mix(z, other.z, t), mix(w, other.w, t),
                mix(nx, other.nx, t), mix(ny, other.ny, t), mix(nz, other.nz, t),
                mix(u, other.u, t), mix(v, other.v, t));
    }

    public boolean finite() {
        return Double.isFinite(x) && Double.isFinite(y) && Double.isFinite(z) && Double.isFinite(w)
                && Double.isFinite(nx) && Double.isFinite(ny) && Double.isFinite(nz);
    }

    private static double mix(double a, double b, double t) {
        return a + (b - a) * t;
    }
}
