package com.cgvsu.render_engine.raster;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ShadingTest {
    private static final int RED = 0xffff0000;
    private static final int GREEN = 0xff00ff00;
    private static final int BLUE = 0xff0000ff;
    private static final int WHITE = 0xffffffff;
    private static final int BLACK = 0xff000000;
    private final Texture texture = new Texture(2, 2, new int[]{RED, GREEN, BLUE, WHITE});
    private final Light light = new Light(0, 0, 1, 0.25);

    @Test
    void samplesObjUvWithBottomLeftOriginAndClamps() {
        assertEquals(BLUE, texture.sample(0, 0));
        assertEquals(WHITE, texture.sample(1, 0));
        assertEquals(RED, texture.sample(0, 1));
        assertEquals(GREEN, texture.sample(1, 1));
        assertEquals(GREEN, texture.sample(2, 3));
    }

    @Test
    void lightingNormalizesNormalsAndClampsBackFacingLight() {
        assertEquals(1, light.intensity(0, 0, 7), 1e-6);
        assertEquals(0.25, light.intensity(0, 0, -1), 1e-6);
        assertEquals(0.25, light.intensity(1, 0, 0), 1e-6);
        assertEquals(0.25, light.intensity(0, 0, 0), 1e-6);
        assertEquals(0xff404040, light.illuminate(WHITE, 0, 0, -1));
    }

    @Test
    void usesPerspectiveCorrectUvInterpolation() {
        Texture twoColors = new Texture(2, 1, new int[]{RED, GREEN});
        FragmentShader shader = new FragmentShader(new RenderOptions(false, true, false, BLACK), twoColors, light);
        ScreenVertex a = vertex(1, 0, 0, 1);
        ScreenVertex b = vertex(0.25, 1, 0, 1);
        ScreenVertex c = vertex(1, 0, 0, 1);
        assertEquals(RED, shader.shade(a, b, c, 0.2, 0.6, 0.2));
    }

    @Test
    void combinesTextureAndLightingAndFallsBackToBaseColor() {
        ScreenVertex v = vertex(1, 0, 1, -1);
        RenderOptions options = new RenderOptions(true, true, true, BLUE);
        assertEquals(0xff400000, new FragmentShader(options, texture, light).shade(v, v, v, 1, 0, 0));
        assertEquals(0xff000040, new FragmentShader(options, null, light).shade(v, v, v, 1, 0, 0));
    }

    @Test
    void smoothsNormalAcrossTriangle() {
        FragmentShader shader = new FragmentShader(new RenderOptions(false, false, true, WHITE), null, light);
        ScreenVertex a = vertex(1, 0, 0, 1);
        ScreenVertex b = new ScreenVertex(0, 0, 0, 1, 1, 0, 0, 0, 0);
        int middle = shader.shade(a, b, a, 0.5, 0.5, 0);
        int brightness = middle & 255;
        assertTrue(brightness > 64 && brightness < 255);
    }

    private ScreenVertex vertex(double inverseW, double u, double v, double normalZ) {
        return new ScreenVertex(0, 0, 0, inverseW, 0, 0, normalZ, u, v);
    }
}
