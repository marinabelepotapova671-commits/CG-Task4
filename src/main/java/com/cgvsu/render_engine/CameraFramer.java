package com.cgvsu.render_engine;

import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;

public final class CameraFramer {
    public Camera frame(Model model, float aspectRatio) {
        if (model.vertices.isEmpty()) {
            throw new IllegalArgumentException("The model has no vertices");
        }
        double minX = Double.POSITIVE_INFINITY, minY = minX, minZ = minX;
        double maxX = Double.NEGATIVE_INFINITY, maxY = maxX, maxZ = maxX;
        for (Vector3f vertex : model.vertices) {
            minX = Math.min(minX, vertex.x);
            minY = Math.min(minY, vertex.y);
            minZ = Math.min(minZ, vertex.z);
            maxX = Math.max(maxX, vertex.x);
            maxY = Math.max(maxY, vertex.y);
            maxZ = Math.max(maxZ, vertex.z);
        }

        double x = (minX + maxX) / 2, y = (minY + maxY) / 2, z = (minZ + maxZ) / 2;
        double dx = maxX - x, dy = maxY - y, dz = maxZ - z;
        double radius = Math.max(0.001, Math.sqrt(dx * dx + dy * dy + dz * dz));
        float fov = 1.0f;
        double vertical = fov / 2;
        double horizontal = Math.atan(Math.tan(vertical) * Math.max(0.01, aspectRatio));
        double distance = radius * 1.15 / Math.sin(Math.min(vertical, horizontal));
        return new Camera(
                new com.cgvsu.math.Vector3f((float) x, (float) y, (float) (z + distance)),
                new com.cgvsu.math.Vector3f((float) x, (float) y, (float) z),
                fov,
                aspectRatio,
                (float) (radius * 0.05),
                (float) (distance + radius * 100));
    }
}
