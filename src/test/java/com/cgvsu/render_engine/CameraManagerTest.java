package com.cgvsu.render_engine;

import static org.junit.jupiter.api.Assertions.*;

import com.cgvsu.math.Vector3f;

import org.junit.jupiter.api.Test;

class CameraManagerTest {
    private final Camera initial =
            new Camera(new Vector3f(0, 0, 6), new Vector3f(0, 0, 0), 1, 1, 0.1f, 100);

    @Test
    void newCameraIsIndependentAndCanBeSelected() {
        CameraManager manager = new CameraManager(initial);
        manager.addCamera();
        assertEquals(2, manager.entries().size());
        assertEquals(1, manager.activeIndex());
        assertNotSame(initial, manager.active());
        manager.active().movePosition(new Vector3f(1, 0, 0));
        assertEquals(1, manager.active().getPosition().x);
        manager.select(0);
        assertEquals(0, manager.active().getPosition().x);
        manager.select(1);
        assertEquals(1, manager.active().getPosition().x);
    }

    @Test
    void cameraCanBeDeletedButLastCameraStays() {
        CameraManager manager = new CameraManager(initial);
        assertFalse(manager.deleteActive());
        manager.addCamera();
        manager.addCamera();
        manager.select(1);
        assertTrue(manager.deleteActive());
        assertEquals(2, manager.entries().size());
        assertEquals("Camera 3", manager.entries().get(manager.activeIndex()).name());
        assertTrue(manager.deleteActive());
        assertEquals(initial, manager.active());
        assertFalse(manager.deleteActive());
    }

    @Test
    void invalidSelectionDoesNotChangeCurrentCamera() {
        CameraManager manager = new CameraManager(initial);
        assertThrows(IndexOutOfBoundsException.class, () -> manager.select(100));
        assertSame(initial, manager.active());
    }
}
