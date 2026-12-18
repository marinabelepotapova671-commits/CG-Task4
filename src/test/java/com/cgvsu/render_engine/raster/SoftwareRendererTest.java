package com.cgvsu.render_engine.raster;

import com.cgvsu.objreader.ObjReader;
import com.cgvsu.render_engine.mesh.MeshPreparer;
import com.cgvsu.render_engine.mesh.PreparedMesh;
import org.junit.jupiter.api.Test;

import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class SoftwareRendererTest {
    private static final int RED = 0xffff0000;
    private static final int BLUE = 0xff0000ff;
    private static final Light LIGHT = new Light(0, 0, 1, 0.25);
    private final SoftwareRenderer renderer = new SoftwareRenderer();
    private final PreparedMesh quad = new MeshPreparer().prepare(ObjReader.read("""
            v -0.5 -0.5 0
            v 0.5 -0.5 0
            v 0.5 0.5 0
            v -0.5 0.5 0
            vt 0 0
            vt 1 0
            vt 1 1
            vt 0 1
            f 1/1 2/2 3/3 4/4
            """));

    private DrawCall object(int color, double z, boolean wireframe) {
        return new DrawCall(quad, (v, n) -> new ClipVertex(v.x, v.y, z, 1, n.x, n.y, n.z, 0, 0),
                new RenderOptions(wireframe, false, false, color), null, LIGHT);
    }

    @Test
    void sceneSharesOneZBufferAcrossModels() {
        FrameBuffer frame = new FrameBuffer(40, 40);
        renderer.render(frame, List.of(object(RED, -0.5, false), object(BLUE, 0.5, false)));
        assertEquals(RED, frame.colorAt(20, 20));
        renderer.render(frame, List.of(object(BLUE, 0.5, false), object(RED, -0.5, false)));
        assertEquals(RED, frame.colorAt(20, 20));
    }

    @Test
    void meshOverlayDoesNotDrawTriangulationDiagonal() {
        FrameBuffer frame = new FrameBuffer(40, 40);
        renderer.render(frame, List.of(object(RED, 0, true)));
        assertEquals(RED, frame.colorAt(20, 19));
        assertEquals(SoftwareRenderer.WIRE_COLOR, frame.colorAt(10, 20));
    }

    @Test
    void resetsFrameBetweenRenders() {
        FrameBuffer frame = new FrameBuffer(40, 40);
        renderer.render(frame, List.of(object(RED, -0.5, false)));
        renderer.render(frame, List.of(object(BLUE, 0.5, false)));
        assertEquals(BLUE, frame.colorAt(20, 20));
        renderer.render(frame, List.of());
        assertEquals(SoftwareRenderer.BACKGROUND, frame.colorAt(20, 20));
    }

    @Test
    void rendersAllEightCombinationsOfTheThreeFlags() {
        FrameBuffer frame = new FrameBuffer(40, 40);
        Texture texture = new Texture(1, 1, new int[]{BLUE});
        Light sideLight = new Light(1, 0, 0, 0.25);
        for (int bits = 0; bits < 8; bits++) {
            boolean wire = (bits & 1) != 0, textured = (bits & 2) != 0, lit = (bits & 4) != 0;
            DrawCall call = new DrawCall(quad,
                    (v, n) -> new ClipVertex(v.x, v.y, 0, 1, n.x, n.y, n.z, 0, 0),
                    new RenderOptions(wire, textured, lit, RED), texture, sideLight);
            renderer.render(frame, List.of(call));
            int expected = textured ? BLUE : RED;
            if (lit) {
                expected = sideLight.illuminate(expected, 0, 0, 1);
            }
            assertEquals(expected, frame.colorAt(20, 20), "mode " + bits);
            assertEquals(wire ? SoftwareRenderer.WIRE_COLOR : expected, frame.colorAt(10, 20), "edge mode " + bits);
        }
    }
}
