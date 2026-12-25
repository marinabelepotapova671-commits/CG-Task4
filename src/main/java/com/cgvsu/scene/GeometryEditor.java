package com.cgvsu.scene;

import com.cgvsu.model.*;

import java.util.*;

public final class GeometryEditor {
    public static Model delete(Model source, boolean vertex, int index) {
        Objects.checkIndex(index, vertex ? source.vertices.size() : source.polygons.size());
        Model out = new Model();
        out.vertices.addAll(source.vertices);
        out.textureVertices.addAll(source.textureVertices);
        if (vertex) out.vertices.remove(index);
        for (int i = 0; i < source.polygons.size(); i++) {
            Polygon p = source.polygons.get(i);
            if (vertex ? p.getVertexIndices().contains(index) : i == index) continue;
            Polygon q = new Polygon();
            for (int id : p.getVertexIndices())
                q.getVertexIndices().add(vertex && id > index ? id - 1 : id);
            q.getTextureVertexIndices().addAll(p.getTextureVertexIndices());
            out.polygons.add(q);
        }
        return out;
    }
}
