package com.cgvsu.render_engine.raster;

import com.cgvsu.render_engine.mesh.PreparedMesh;
import java.util.Objects;

public record DrawCall(PreparedMesh mesh, VertexTransform transform, RenderOptions options,
                       Texture texture, Light light) {
    public DrawCall {
        Objects.requireNonNull(mesh);
        Objects.requireNonNull(transform);
        Objects.requireNonNull(options);
        Objects.requireNonNull(light);
    }
}
