package com.cgvsu.render_engine.raster;

import com.cgvsu.math.Vector2f;
import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;
import com.cgvsu.render_engine.mesh.MeshEdge;
import java.util.ArrayList;
import java.util.List;

public final class SoftwareRenderer {
    public static final int BACKGROUND = 0xfff4f4f4;
    public static final int WIRE_COLOR = 0xff303840;

    private final TriangleRasterizer triangles = new TriangleRasterizer();
    private final LineRasterizer lines = new LineRasterizer();
    private final FrustumClipper clipper = new FrustumClipper();

    public void render(FrameBuffer frame, List<DrawCall> calls) {
        frame.clear(BACKGROUND);
        List<ProjectedMesh> meshes = new ArrayList<>();
        for (DrawCall call : calls) {
            ClipVertex[] projected = project(call);
            drawFaces(frame, call, projected);
            if (call.options().wireframe()) {
                meshes.add(new ProjectedMesh(call, projected));
            }
        }
        for (ProjectedMesh mesh : meshes) {
            drawEdges(frame, mesh.call(), mesh.vertices());
        }
    }

    private ClipVertex[] project(DrawCall call) {
        Model model = call.mesh().model();
        ClipVertex[] result = new ClipVertex[model.vertices.size()];
        for (int i = 0; i < result.length; i++) {
            result[i] = call.transform().transform(model.vertices.get(i), model.normals.get(i));
        }
        return result;
    }

    private void drawFaces(FrameBuffer frame, DrawCall call, ClipVertex[] projected) {
        Model model = call.mesh().model();
        FragmentShader textured = new FragmentShader(call.options(), call.texture(), call.light());
        FragmentShader solid = new FragmentShader(call.options(), null, call.light());
        for (Polygon polygon : model.polygons) {
            List<Integer> ids = polygon.getVertexIndices();
            List<Integer> textureIds = polygon.getTextureVertexIndices();
            boolean useTexture = call.options().textured() && call.texture() != null && textureIds.size() == 3;
            ClipVertex a = projected[ids.get(0)], b = projected[ids.get(1)], c = projected[ids.get(2)];
            if (useTexture) {
                a = withUv(a, model.textureVertices.get(textureIds.get(0)));
                b = withUv(b, model.textureVertices.get(textureIds.get(1)));
                c = withUv(c, model.textureVertices.get(textureIds.get(2)));
            }
            List<ClipVertex> clipped = clipper.clipTriangle(a, b, c);
            if (clipped.size() < 3) {
                continue;
            }
            ScreenVertex first = screen(clipped.get(0), frame);
            for (int i = 1; i < clipped.size() - 1; i++) {
                triangles.draw(frame, first, screen(clipped.get(i), frame), screen(clipped.get(i + 1), frame),
                        useTexture ? textured : solid);
            }
        }
    }

    private void drawEdges(FrameBuffer frame, DrawCall call, ClipVertex[] projected) {
        for (MeshEdge edge : call.mesh().edges()) {
            List<ClipVertex> clipped = clipper.clipLine(projected[edge.first()], projected[edge.second()]);
            if (clipped.size() == 2) {
                lines.draw(frame, screen(clipped.get(0), frame), screen(clipped.get(1), frame), WIRE_COLOR);
            }
        }
    }

    private ScreenVertex screen(ClipVertex vertex, FrameBuffer frame) {
        return ScreenVertex.from(vertex, frame.width(), frame.height());
    }

    private ClipVertex withUv(ClipVertex vertex, Vector2f uv) {
        return vertex.withUv(uv.x, uv.y);
    }

    private record ProjectedMesh(DrawCall call, ClipVertex[] vertices) {}
}
