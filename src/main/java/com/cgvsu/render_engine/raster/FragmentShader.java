package com.cgvsu.render_engine.raster;

public final class FragmentShader {
    private final RenderOptions options;
    private final Texture texture;
    private final Light light;

    public FragmentShader(RenderOptions options, Texture texture, Light light) {
        this.options = options;
        this.texture = texture;
        this.light = light;
    }

    public int shade(ScreenVertex a, ScreenVertex b, ScreenVertex c, double alpha, double beta, double gamma) {
        int color = options.baseColor();
        boolean useTexture = options.textured() && texture != null;
        if (!useTexture && !options.lighting()) {
            return color;
        }
        double wa = alpha * a.inverseW();
        double wb = beta * b.inverseW();
        double wc = gamma * c.inverseW();
        double denominator = wa + wb + wc;
        if (denominator <= 0) {
            return color;
        }
        wa /= denominator;
        wb /= denominator;
        wc /= denominator;
        if (useTexture) {
            double u = wa * a.u() + wb * b.u() + wc * c.u();
            double v = wa * a.v() + wb * b.v() + wc * c.v();
            color = texture.sample(u, v);
        }
        if (options.lighting()) {
            double nx = wa * a.nx() + wb * b.nx() + wc * c.nx();
            double ny = wa * a.ny() + wb * b.ny() + wc * c.ny();
            double nz = wa * a.nz() + wb * b.nz() + wc * c.nz();
            color = light.illuminate(color, nx, ny, nz);
        }
        return color;
    }
}
