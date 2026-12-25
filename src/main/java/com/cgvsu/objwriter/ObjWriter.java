package com.cgvsu.objwriter;

import com.cgvsu.math.*;
import com.cgvsu.model.*;

public final class ObjWriter {
    public static String write(Model model, Matrix4f matrix) {
        StringBuilder out = new StringBuilder();
        for (Vector3f v : model.vertices) append(out, "v ", matrix.apply(v, 1));
        for (Vector2f v : model.textureVertices)
            out.append("vt ").append(v.x).append(' ').append(v.y).append('\n');
        Matrix4f normals = matrix.normalMatrix();
        for (Vector3f n : model.normals) append(out, "vn ", normals.apply(n, 0).unit());
        boolean reverse = matrix.determinant3() < 0;
        for (Polygon p : model.polygons) {
            out.append("f");
            var ids = p.getVertexIndices();
            var uv = p.getTextureVertexIndices();
            var ns = p.getNormalIndices();
            for (int j = 0; j < ids.size(); j++) {
                int i = reverse ? ids.size() - 1 - j : j;
                out.append(' ').append(ids.get(i) + 1);
                if (!uv.isEmpty() || !ns.isEmpty()) out.append('/');
                if (!uv.isEmpty()) out.append(uv.get(i) + 1);
                if (!ns.isEmpty()) out.append('/').append(ns.get(i) + 1);
            }
            out.append('\n');
        }
        return out.toString();
    }

    private static void append(StringBuilder s, String type, Vector3f v) {
        if (!Double.isFinite(v.length())) throw new IllegalArgumentException("Coordinate overflow");
        s.append(type).append(v.x).append(' ').append(v.y).append(' ').append(v.z).append('\n');
    }
}
