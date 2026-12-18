package com.cgvsu.render_engine.raster;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RasterizerTest {
    private static final int RED = 0xffff0000;
    private static final int BLUE = 0xff0000ff;
    private static final int BACKGROUND = 0xffeeeeee;
    private static final Light LIGHT = new Light(0, 0, 1, 0.25);

    private final TriangleRasterizer rasterizer = new TriangleRasterizer();

    private ScreenVertex v(double x, double y, double z) {
        return new ScreenVertex(x, y, z, 1, 0, 0, 1, 0, 0);
    }

    private FragmentShader shader(int color) {
        return new FragmentShader(new RenderOptions(false, false, false, color), null, LIGHT);
    }

    private void drawTriangle(FrameBuffer frame, double depth, int color) {
        rasterizer.draw(frame, v(1, 1, depth), v(8, 1, depth), v(1, 8, depth), shader(color));
    }

    @Test
    void depthBufferKeepsClosestFragmentAndClears() {
        ZBuffer z = new ZBuffer(5, 5);
        assertTrue(z.testAndSet(2, 2, 0.8f));
        assertTrue(z.testAndSet(2, 2, -0.5f));
        assertFalse(z.testAndSet(2, 2, 0.1f));
        assertFalse(z.testAndSet(2, 2, -0.5f));
        assertFalse(z.testAndSet(-1, 2, -1));
        assertFalse(z.testAndSet(2, 2, Float.NaN));
        assertEquals(-0.5, z.get(2, 2), 1e-6);
        z.clear();
        assertEquals(Float.POSITIVE_INFINITY, z.get(2, 2));
    }

    @Test
    void depthOrderingDoesNotDependOnDrawingOrder() {
        FrameBuffer frame = new FrameBuffer(10, 10);
        frame.clear(BACKGROUND);
        drawTriangle(frame, -0.5, RED);
        drawTriangle(frame, 0.5, BLUE);
        assertEquals(RED, frame.colorAt(2, 2));
        frame.clear(BACKGROUND);
        drawTriangle(frame, 0.5, BLUE);
        drawTriangle(frame, -0.5, RED);
        assertEquals(RED, frame.colorAt(2, 2));
        assertEquals(BACKGROUND, frame.colorAt(9, 9));
    }

    @Test
    void interpolatesDepthAtPixelCenter() {
        FrameBuffer frame = new FrameBuffer(10, 10);
        rasterizer.draw(frame, v(0, 0, 0), v(10, 0, 0.5), v(0, 10, 1), shader(RED));
        assertEquals(0.375, frame.depth().get(2, 2), 1e-6);
    }

    @Test
    void supportsEitherWinding() {
        FrameBuffer frame = new FrameBuffer(10, 10);
        frame.clear(BACKGROUND);
        rasterizer.draw(frame, v(1, 1, 0), v(1, 8, 0), v(8, 1, 0), shader(RED));
        assertEquals(RED, frame.colorAt(2, 2));
    }

    @Test
    void clipsRasterBoundsAndIgnoresDegenerateTriangles() {
        FrameBuffer frame = new FrameBuffer(10, 10);
        frame.clear(BACKGROUND);
        rasterizer.draw(frame, v(-10, -10, 0), v(20, -10, 0), v(-10, 20, 0), shader(RED));
        assertEquals(RED, frame.colorAt(0, 0));
        rasterizer.draw(frame, v(0, 0, -0.5), v(1, 1, -0.5), v(2, 2, -0.5), shader(BLUE));
        assertEquals(RED, frame.colorAt(0, 0));
    }

    @Test
    void adjacentTrianglesCoverRectangleWithoutCracks() {
        FrameBuffer frame = new FrameBuffer(8, 8);
        frame.clear(BACKGROUND);
        rasterizer.draw(frame, v(1, 1, 0), v(7, 1, 0), v(7, 7, 0), shader(RED));
        rasterizer.draw(frame, v(1, 1, 0), v(7, 7, 0), v(1, 7, 0), shader(BLUE));
        for (int y = 1; y < 7; y++) {
            for (int x = 1; x < 7; x++) {
                assertNotEquals(BACKGROUND, frame.colorAt(x, y));
            }
        }
    }

    @Test
    void hiddenWireframeDoesNotOverwriteNearerSurface() {
        FrameBuffer frame = new FrameBuffer(10, 10);
        drawTriangle(frame, -0.5, RED);
        LineRasterizer lines = new LineRasterizer();
        lines.draw(frame, v(2, 2, 0.5), v(4, 2, 0.5), BLUE);
        assertEquals(RED, frame.colorAt(3, 2));
        lines.draw(frame, v(2, 2, -0.5), v(4, 2, -0.5), BLUE);
        assertEquals(BLUE, frame.colorAt(3, 2));
    }
}
