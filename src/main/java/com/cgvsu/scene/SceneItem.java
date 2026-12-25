package com.cgvsu.scene;

import com.cgvsu.math.*;
import com.cgvsu.model.Model;
import com.cgvsu.render_engine.mesh.*;
import com.cgvsu.render_engine.raster.Texture;

public final class SceneItem {
    private final String name;
    private PreparedMesh prepared;
    private Model model;
    public Transform transform = Transform.IDENTITY;
    public Texture texture;
    public boolean textured;
    public int color = 0xff7399bd;

    public SceneItem(String name, Model model) {
        this.name = name;
        replace(model);
    }

    private void replace(Model value) {
        PreparedMesh result = new MeshPreparer().prepare(value);
        model = value;
        prepared = result;
        if (!result.hasTextureCoordinates()) textured = false;
    }

    public void delete(boolean vertex, int index) {
        replace(GeometryEditor.delete(model, vertex, index));
    }

    public PreparedMesh mesh() {
        return prepared;
    }

    public Model model() {
        return model;
    }

    public void addWorldVertices(Model destination) {
        Matrix4f matrix = transform.matrix();
        for (Vector3f v : model.vertices) destination.vertices.add(matrix.apply(v, 1));
    }

    public String toString() {
        return name;
    }
}
