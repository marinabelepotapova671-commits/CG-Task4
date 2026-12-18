package com.cgvsu.render_engine.mesh;

import com.cgvsu.model.Model;
import java.util.List;

public record PreparedMesh(Model model, List<MeshEdge> edges) {
    public PreparedMesh {
        edges = List.copyOf(edges);
    }

    public boolean hasTextureCoordinates() {
        return model.polygons.stream().anyMatch(p -> p.getTextureVertexIndices().size() == 3);
    }
}
