package com.cgvsu.render_engine.mesh;

import com.cgvsu.math.Vector2f;
import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class MeshPreparer {
    private final Triangulator triangulator = new Triangulator();
    private final NormalCalculator normalCalculator = new NormalCalculator();

    public PreparedMesh prepare(Model source) {
        Model model = new Model();
        for (Vector3f vertex : source.vertices) {
            if (!Float.isFinite(vertex.x) || !Float.isFinite(vertex.y) || !Float.isFinite(vertex.z)) {
                throw new IllegalArgumentException("Invalid vertex coordinates");
            }
            model.vertices.add(new Vector3f(vertex.x, vertex.y, vertex.z));
        }
        for (Vector2f uv : source.textureVertices) {
            if (!Float.isFinite(uv.x) || !Float.isFinite(uv.y)) {
                throw new IllegalArgumentException("Invalid texture coordinates");
            }
            model.textureVertices.add(new Vector2f(uv.x, uv.y));
        }
        Set<MeshEdge> edges = new LinkedHashSet<>();
        for (Polygon polygon : source.polygons) {
            List<Integer> ids = polygon.getVertexIndices();
            if (ids.size() < 3) {
                throw new IllegalArgumentException("A polygon must have at least three vertices");
            }
            validateIndices(ids, model.vertices.size());
            List<Integer> uv = polygon.getTextureVertexIndices();
            if (!uv.isEmpty() && uv.size() != ids.size()) {
                throw new IllegalArgumentException("Incomplete texture coordinates in a face");
            }
            validateIndices(uv, model.textureVertices.size());
            for (int i = 0; i < ids.size(); i++) {
                edges.add(new MeshEdge(ids.get(i), ids.get((i + 1) % ids.size())));
            }
        }
        model.polygons.addAll(triangulator.triangulate(source));
        normalCalculator.recalculate(model);
        return new PreparedMesh(model, new ArrayList<>(edges));
    }

    private void validateIndices(List<Integer> indices, int size) {
        for (int index : indices) {
            if (index < 0 || index >= size) {
                throw new IllegalArgumentException("Vertex index out of bounds: " + (index + 1));
            }
        }
    }
}
