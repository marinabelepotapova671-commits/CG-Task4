package com.cgvsu.render_engine.mesh;

import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;

import java.util.ArrayList;
import java.util.List;

public final class Triangulator {
    public List<Polygon> triangulate(Model model) {
        List<Polygon> triangles = new ArrayList<>();
        for (Polygon polygon : model.polygons) {
            triangulatePolygon(model, polygon, triangles);
        }
        return triangles;
    }

    private void triangulatePolygon(Model model, Polygon polygon, List<Polygon> triangles) {
        int count = polygon.getVertexIndices().size();
        if (count < 3) {
            throw new IllegalArgumentException("A polygon must have at least three vertices");
        }
        if (count == 3) {
            triangles.add(triangle(polygon, 0, 1, 2));
            return;
        }

        Point[] points = project(model, polygon);
        double area = signedArea(points);
        if (area == 0) {
            for (int i = 1; i < count - 1; i++) {
                triangles.add(triangle(polygon, 0, i, i + 1));
            }
            return;
        }
        double orientation = Math.signum(area);
        boolean convex = true;
        for (int i = 0; i < count; i++) {
            if (orientation * cross(points[(i + count - 1) % count], points[i], points[(i + 1) % count]) < 0) {
                convex = false;
                break;
            }
        }
        if (convex) {
            for (int i = 1; i < count - 1; i++) {
                triangles.add(triangle(polygon, 0, i, i + 1));
            }
            return;
        }

        List<Integer> remaining = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            remaining.add(i);
        }
        while (remaining.size() > 3) {
            boolean found = false;
            for (int i = 0; i < remaining.size(); i++) {
                int a = remaining.get((i + remaining.size() - 1) % remaining.size());
                int b = remaining.get(i);
                int c = remaining.get((i + 1) % remaining.size());
                if (orientation * cross(points[a], points[b], points[c]) <= 0) {
                    continue;
                }
                boolean contains = false;
                for (int j : remaining) {
                    if (j != a && j != b && j != c && inside(points[j], points[a], points[b], points[c], orientation)) {
                        contains = true;
                        break;
                    }
                }
                if (!contains) {
                    triangles.add(triangle(polygon, a, b, c));
                    remaining.remove(i);
                    found = true;
                    break;
                }
            }
            if (!found) {
                throw new IllegalArgumentException("Cannot triangulate a non-simple polygon");
            }
        }
        triangles.add(triangle(polygon, remaining.get(0), remaining.get(1), remaining.get(2)));
    }

    private Point[] project(Model model, Polygon polygon) {
        List<Integer> indices = polygon.getVertexIndices();
        double nx = 0, ny = 0, nz = 0;
        for (int i = 0; i < indices.size(); i++) {
            Vector3f a = model.vertices.get(indices.get(i));
            Vector3f b = model.vertices.get(indices.get((i + 1) % indices.size()));
            nx += ((double) a.y - b.y) * ((double) a.z + b.z);
            ny += ((double) a.z - b.z) * ((double) a.x + b.x);
            nz += ((double) a.x - b.x) * ((double) a.y + b.y);
        }
        Point[] result = new Point[indices.size()];
        for (int i = 0; i < result.length; i++) {
            Vector3f v = model.vertices.get(indices.get(i));
            if (Math.abs(nx) >= Math.abs(ny) && Math.abs(nx) >= Math.abs(nz)) {
                result[i] = new Point(v.y, v.z);
            } else if (Math.abs(ny) >= Math.abs(nz)) {
                result[i] = new Point(v.x, v.z);
            } else {
                result[i] = new Point(v.x, v.y);
            }
        }
        return result;
    }

    private double signedArea(Point[] points) {
        double area = 0;
        for (int i = 0; i < points.length; i++) {
            Point a = points[i];
            Point b = points[(i + 1) % points.length];
            area += a.x * b.y - a.y * b.x;
        }
        return area;
    }

    private double cross(Point a, Point b, Point c) {
        return (b.x - a.x) * (c.y - a.y) - (b.y - a.y) * (c.x - a.x);
    }

    private boolean inside(Point p, Point a, Point b, Point c, double orientation) {
        return orientation * cross(a, b, p) >= 0
                && orientation * cross(b, c, p) >= 0
                && orientation * cross(c, a, p) >= 0;
    }

    private Polygon triangle(Polygon source, int a, int b, int c) {
        Polygon result = new Polygon();
        result.setVertexIndices(select(source.getVertexIndices(), a, b, c));
        if (source.getTextureVertexIndices().size() == source.getVertexIndices().size()) {
            result.setTextureVertexIndices(select(source.getTextureVertexIndices(), a, b, c));
        }
        return result;
    }

    private ArrayList<Integer> select(List<Integer> indices, int a, int b, int c) {
        return new ArrayList<>(List.of(indices.get(a), indices.get(b), indices.get(c)));
    }

    private record Point(double x, double y) {}
}
