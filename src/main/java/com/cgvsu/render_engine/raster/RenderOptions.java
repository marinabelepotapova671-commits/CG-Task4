package com.cgvsu.render_engine.raster;

public record RenderOptions(boolean wireframe, boolean textured, boolean lighting, int baseColor) {
    public static RenderOptions defaults() {
        return new RenderOptions(false, false, false, 0xff7399bd);
    }
}
