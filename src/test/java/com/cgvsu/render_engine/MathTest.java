package com.cgvsu.render_engine;

import static org.junit.jupiter.api.Assertions.*;

import com.cgvsu.math.*;

import org.junit.jupiter.api.Test;

class MathTest {
    private final Vector3f x = new Vector3f(1, 0, 0),
            y = new Vector3f(0, 1, 0),
            z = new Vector3f(0, 0, 1);
    private final Camera camera = new Camera(z.times(5), x.times(0), 1, 1, .1f, 100);

    void near(Vector3f expected, Vector3f actual) {
        assertEquals(0, actual.minus(expected).length(), 1e-5);
    }

    @Test
    void rotations() {
        near(z, Matrix4f.rotation(0, 90).apply(y, 1));
        near(x, Matrix4f.rotation(1, 90).apply(z, 1));
        near(y, Matrix4f.rotation(2, 90).apply(x, 1));
    }

    @Test
    void order() {
        Matrix4f m = new Transform(3, 4, 5, 0, 0, 90, 2, 3, 4).matrix();
        near(new Vector3f(3, 6, 5), m.apply(x, 1));
        near(y.times(2), m.apply(x, 0));
    }

    @Test
    void normalOrthogonal() {
        Matrix4f m = new Transform(2, 3, 4, 22, 44, 55, 2, 3, -4).matrix();
        assertEquals(0, m.normalMatrix().apply(x.plus(y), 0).dot(m.apply(x.minus(y), 0)), 1e-5);
    }

    @Test
    void invalidScale() {
        assertThrows(
                IllegalArgumentException.class, () -> new Transform(0, 0, 0, 0, 0, 0, 1, 0, 1));
    }

    @Test
    void orbitDistance() {
        CameraControls.orbit(camera, .5, 9);
        assertEquals(5, camera.getPosition().length(), 1e-5);
    }

    @Test
    void panBoth() {
        CameraControls.pan(camera, .2, 0);
        near(x, camera.getTarget());
        near(x.plus(z.times(5)), camera.getPosition());
    }

    @Test
    void zoom() {
        CameraControls.zoom(camera, .5);
        near(z.times(2.5), camera.getPosition());
    }

    @Test
    void parallelUp() {
        assertTrue(Double.isFinite(GraphicConveyor.lookAt(y, x.times(0)).row(0, x, 1)));
    }
}
