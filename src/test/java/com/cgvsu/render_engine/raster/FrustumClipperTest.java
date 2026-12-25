package com.cgvsu.render_engine.raster;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class FrustumClipperTest {
    private final FrustumClipper clipper = new FrustumClipper();

    private ClipVertex v(double x, double y, double z, double w, double u) {
        return new ClipVertex(x, y, z, w, 0, 0, 1, u, 0);
    }

    @Test
    void rejectsTriangleEntirelyBehindCamera() {
        assertTrue(clipper.clipTriangle(v(0, 0, 0, -1, 0), v(0.5, 0, 0, -1, 1), v(0, 0.5, 0, -1, 0)).isEmpty());
    }

    @Test
    void clipsNearPlaneWithInterpolatedAttributes() {
        List<ClipVertex> clipped = clipper.clipTriangle(v(0, 0, -2, 1, 0), v(0.5, 0, 0, 1, 1), v(0, 0.5, 0, 1, 1));
        assertEquals(4, clipped.size());
        assertEquals(2, clipped.stream().filter(p -> Math.abs(p.z() + 1) < 1e-6).count());
        for (ClipVertex p : clipped) {
            assertTrue(p.z() >= -p.w() - 1e-6);
            if (Math.abs(p.z() + 1) < 1e-6) {
                assertEquals(0.5, p.u(), 1e-6);
            }
        }
    }

    @Test
    void clipsLineToViewport() {
        List<ClipVertex> clipped = clipper.clipLine(v(-2, 0, 0, 1, 0), v(2, 0, 0, 1, 1));
        assertEquals(-1, clipped.get(0).x(), 1e-6);
        assertEquals(1, clipped.get(1).x(), 1e-6);
        assertEquals(0.25, clipped.get(0).u(), 1e-6);
        assertEquals(0.75, clipped.get(1).u(), 1e-6);
    }

    @Test
    void viewportMappingUsesHalfWidthAndFlipsScreenY() {
        ScreenVertex p = ScreenVertex.from(v(-1, 1, 0, 1, 0), 100, 80);
        assertEquals(0, p.x(), 1e-6);
        assertEquals(0, p.y(), 1e-6);
        p = ScreenVertex.from(v(0, 0, 0, 1, 0), 100, 80);
        assertEquals(50, p.x(), 1e-6);
        assertEquals(40, p.y(), 1e-6);
    }
}
