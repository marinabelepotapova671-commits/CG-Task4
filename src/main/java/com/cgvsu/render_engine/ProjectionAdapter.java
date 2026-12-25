package com.cgvsu.render_engine;

import com.cgvsu.math.*;
import com.cgvsu.render_engine.raster.*;

public final class ProjectionAdapter implements VertexTransform {
    private final Matrix4f mvp, normals;

    public ProjectionAdapter(Camera camera, Matrix4f model) {
        mvp = camera.getProjectionMatrix().mul(camera.getViewMatrix()).mul(model);
        normals = model.normalMatrix();
    }

    public ClipVertex transform(Vector3f v, Vector3f normal) {
        Vector3f n = normals.apply(normal, 0).unit();
        return new ClipVertex(
                mvp.row(0, v, 1),
                mvp.row(1, v, 1),
                mvp.row(2, v, 1),
                mvp.row(3, v, 1),
                n.x,
                n.y,
                n.z,
                0,
                0);
    }
}
