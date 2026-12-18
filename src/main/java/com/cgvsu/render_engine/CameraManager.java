package com.cgvsu.render_engine;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class CameraManager {
    public record Entry(String name, Camera camera) {}

    private final List<Entry> cameras = new ArrayList<>();
    private int activeIndex;
    private int nextNumber = 1;

    public CameraManager(Camera initial) {
        cameras.add(new Entry("Camera " + nextNumber++, Objects.requireNonNull(initial)));
    }

    public List<Entry> entries() {
        return List.copyOf(cameras);
    }

    public int activeIndex() {
        return activeIndex;
    }

    public Camera active() {
        return cameras.get(activeIndex).camera();
    }

    public void select(int index) {
        if (index < 0 || index >= cameras.size()) {
            throw new IndexOutOfBoundsException("Invalid camera index");
        }
        activeIndex = index;
    }

    public void addCamera() {
        cameras.add(new Entry("Camera " + nextNumber++, active().copy()));
        activeIndex = cameras.size() - 1;
    }

    public boolean deleteActive() {
        if (cameras.size() == 1) {
            return false;
        }
        cameras.remove(activeIndex);
        activeIndex = Math.min(activeIndex, cameras.size() - 1);
        return true;
    }

    public void replaceActive(Camera camera) {
        cameras.set(activeIndex, new Entry(cameras.get(activeIndex).name(), Objects.requireNonNull(camera)));
    }
}
