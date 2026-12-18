package com.cgvsu.render_engine.raster;

import java.util.ArrayList;
import java.util.List;

public final class FrustumClipper {
    private static final int PLANE_COUNT = 6;

    public List<ClipVertex> clipTriangle(ClipVertex a, ClipVertex b, ClipVertex c) {
        if (!a.finite() || !b.finite() || !c.finite()) {
            return List.of();
        }
        int ma = outcode(a), mb = outcode(b), mc = outcode(c);
        if ((ma & mb & mc) != 0) {
            return List.of();
        }
        if ((ma | mb | mc) == 0) {
            return a.w() > 0 && b.w() > 0 && c.w() > 0 ? List.of(a, b, c) : List.of();
        }
        List<ClipVertex> polygon = List.of(a, b, c);
        for (int plane = 0; plane < PLANE_COUNT && !polygon.isEmpty(); plane++) {
            List<ClipVertex> output = new ArrayList<>();
            ClipVertex previous = polygon.get(polygon.size() - 1);
            double previousDistance = distance(previous, plane);
            for (ClipVertex current : polygon) {
                double currentDistance = distance(current, plane);
                boolean currentInside = currentDistance >= 0;
                if (currentInside != (previousDistance >= 0)) {
                    output.add(previous.interpolate(current, previousDistance / (previousDistance - currentDistance)));
                }
                if (currentInside) {
                    output.add(current);
                }
                previous = current;
                previousDistance = currentDistance;
            }
            polygon = output;
        }
        if (polygon.stream().anyMatch(v -> v.w() <= 0)) {
            return List.of();
        }
        return polygon;
    }

    public List<ClipVertex> clipLine(ClipVertex a, ClipVertex b) {
        if (!a.finite() || !b.finite()) {
            return List.of();
        }
        for (int plane = 0; plane < PLANE_COUNT; plane++) {
            double da = distance(a, plane), db = distance(b, plane);
            if (da < 0 && db < 0) {
                return List.of();
            }
            if (da < 0 || db < 0) {
                ClipVertex intersection = a.interpolate(b, da / (da - db));
                if (da < 0) {
                    a = intersection;
                } else {
                    b = intersection;
                }
            }
        }
        return a.w() > 0 && b.w() > 0 ? List.of(a, b) : List.of();
    }

    private int outcode(ClipVertex vertex) {
        int result = 0;
        for (int plane = 0; plane < PLANE_COUNT; plane++) {
            if (distance(vertex, plane) < 0) {
                result |= 1 << plane;
            }
        }
        return result;
    }

    private double distance(ClipVertex v, int plane) {
        return switch (plane) {
            case 0 -> v.w() + v.x();
            case 1 -> v.w() - v.x();
            case 2 -> v.w() + v.y();
            case 3 -> v.w() - v.y();
            case 4 -> v.w() + v.z();
            case 5 -> v.w() - v.z();
            default -> throw new IllegalArgumentException("Invalid clipping plane");
        };
    }
}
