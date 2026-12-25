package com.cgvsu.objreader;

import com.cgvsu.math.*;
import com.cgvsu.model.*;

import java.util.*;

public final class ObjReader {
    public static Model read(String content) {
        Model model = new Model();
        int line = 0;
        for (String raw : (Iterable<String>) content.lines()::iterator) {
            line++;
            int comment = raw.indexOf('#');
            String s =
                    (comment < 0 ? raw : raw.substring(0, comment)).replace("\uFEFF", "").strip();
            if (s.isEmpty()) continue;
            String[] t = s.split("\\s+");
            try {
                switch (t[0]) {
                    case "v", "vn" -> {
                        boolean normal = t[0].equals("vn");
                        if (t.length != 4 && (normal || t.length != 5))
                            throw new IllegalArgumentException("Expected 3 coordinates");
                        float w = t.length == 5 ? number(t[4]) : 1;
                        if (w == 0) throw new IllegalArgumentException("Zero vertex weight");
                        Vector3f v =
                                new Vector3f(number(t[1]) / w, number(t[2]) / w, number(t[3]) / w);
                        if (!Double.isFinite(v.length()))
                            throw new IllegalArgumentException("Vertex overflow");
                        (normal ? model.normals : model.vertices).add(v);
                    }
                    case "vt" -> {
                        if (t.length < 2 || t.length > 4)
                            throw new IllegalArgumentException("Expected 1–3 UV coordinates");
                        if (t.length == 4) number(t[3]);
                        model.textureVertices.add(
                                new Vector2f(number(t[1]), t.length >= 3 ? number(t[2]) : 0));
                    }
                    case "f" -> model.polygons.add(face(t, model));
                }
            } catch (IllegalArgumentException ex) {
                throw new ObjReaderException(ex.getMessage(), line);
            }
        }
        return model;
    }

    private static float number(String s) {
        float v = Float.parseFloat(s);
        if (!Float.isFinite(v)) throw new IllegalArgumentException("Non-finite coordinate");
        return v;
    }

    private static int index(String s, int size) {
        int i = Integer.parseInt(s);
        if (i == 0 || i > size || i < -size)
            throw new IllegalArgumentException("Invalid OBJ index " + i);
        return i < 0 ? size + i : i - 1;
    }

    private static Polygon face(String[] t, Model model) {
        if (t.length < 4) throw new IllegalArgumentException("Face needs at least 3 vertices");
        Polygon p = new Polygon();
        for (int i = 1; i < t.length; i++) {
            String[] a = t[i].split("/", -1);
            if (a.length > 3 || a[a.length - 1].isEmpty())
                throw new IllegalArgumentException("Invalid face " + t[i]);
            p.getVertexIndices().add(index(a[0], model.vertices.size()));
            if (a.length > 1 && !a[1].isEmpty())
                p.getTextureVertexIndices().add(index(a[1], model.textureVertices.size()));
            if (a.length == 3) p.getNormalIndices().add(index(a[2], model.normals.size()));
        }
        for (var ids : List.of(p.getTextureVertexIndices(), p.getNormalIndices()))
            if (!ids.isEmpty() && ids.size() != t.length - 1)
                throw new IllegalArgumentException("Inconsistent face indices");
        return p;
    }
}
