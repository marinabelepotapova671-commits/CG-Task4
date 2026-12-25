package com.cgvsu.render_engine.raster;

import com.cgvsu.math.Vector3f;

@FunctionalInterface
public interface VertexTransform {
    ClipVertex transform(Vector3f vertex, Vector3f normal);
}
