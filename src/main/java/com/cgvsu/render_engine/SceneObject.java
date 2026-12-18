package com.cgvsu.render_engine;

import com.cgvsu.render_engine.mesh.PreparedMesh;
import com.cgvsu.render_engine.raster.RenderOptions;
import com.cgvsu.render_engine.raster.Texture;
import javax.vecmath.Matrix4f;

public record SceneObject(PreparedMesh mesh, Matrix4f modelMatrix, RenderOptions options, Texture texture) {}
