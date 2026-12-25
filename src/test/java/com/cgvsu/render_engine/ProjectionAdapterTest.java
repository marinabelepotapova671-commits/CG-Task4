package com.cgvsu.render_engine;

import static org.junit.jupiter.api.Assertions.*;

import com.cgvsu.math.Matrix4f;
import com.cgvsu.math.Vector3f;
import com.cgvsu.objreader.ObjReader;
import com.cgvsu.render_engine.raster.ClipVertex;
import com.cgvsu.render_engine.raster.ScreenVertex;

import org.junit.jupiter.api.Test;

class ProjectionAdapterTest {
    private final Camera camera =
            new Camera(
                    new com.cgvsu.math.Vector3f(0, 0, 6),
                    new com.cgvsu.math.Vector3f(0, 0, 0),
                    1,
                    1,
                    0.1f,
                    100);

    @Test
    void projectsOriginIntoCenterAndDepthInFrustum() {
        ProjectionAdapter adapter =
                new ProjectionAdapter(camera, GraphicConveyor.rotateScaleTranslate());
        ClipVertex result = adapter.transform(new Vector3f(0, 0, 0), new Vector3f(0, 0, 1));
        assertTrue(result.w() > 0);
        assertTrue(Math.abs(result.z()) < result.w());
        ScreenVertex p = ScreenVertex.from(result, 100, 80);
        assertEquals(50, p.x(), 1e-6);
        assertEquals(40, p.y(), 1e-6);
    }

    @Test
    void transformsNormalsWithInverseTransposeAndIgnoresTranslation() {
        Matrix4f model = GraphicConveyor.rotateScaleTranslate();
        model = Matrix4f.translation(7, 0, 0).mul(Matrix4f.scale(2, 1, 1));
        ProjectionAdapter adapter = new ProjectionAdapter(camera, model);
        ClipVertex result = adapter.transform(new Vector3f(0, 0, 0), new Vector3f(1, 1, 0));
        assertEquals(1 / Math.sqrt(5), result.nx(), 1e-6);
        assertEquals(2 / Math.sqrt(5), result.ny(), 1e-6);
        assertEquals(0, result.nz(), 1e-6);
    }

    @Test
    void framingCentersAndFitsOffsetModel() {
        var model =
                ObjReader.read(
                        """
                        v 10 20 30
                        v 12 20 30
                        v 11 22 30
                        f 1 2 3
                        """);
        Camera framed = new CameraFramer().frame(model, 0.7f);
        assertEquals(11, framed.getTarget().x, 1e-6);
        assertEquals(21, framed.getTarget().y, 1e-6);
        assertEquals(30, framed.getTarget().z, 1e-6);
        ProjectionAdapter adapter =
                new ProjectionAdapter(framed, GraphicConveyor.rotateScaleTranslate());
        for (Vector3f vertex : model.vertices) {
            ClipVertex p = adapter.transform(vertex, new Vector3f(0, 0, 1));
            assertTrue(Math.abs(p.x()) < p.w());
            assertTrue(Math.abs(p.y()) < p.w());
            assertTrue(Math.abs(p.z()) < p.w());
        }
    }
}
