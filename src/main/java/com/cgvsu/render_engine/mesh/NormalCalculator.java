package com.cgvsu.render_engine.mesh;

import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;
import java.util.ArrayList;
import java.util.List;

public final class NormalCalculator {
    public void recalculate(Model model) {
        double[][] sums = new double[model.vertices.size()][3];
        for (Polygon triangle : model.polygons) {
            List<Integer> indices = triangle.getVertexIndices();
            if (indices.size() != 3) {
                throw new IllegalArgumentException("Normals require a triangulated model");
            }
            Vector3f a = model.vertices.get(indices.get(0));
            Vector3f b = model.vertices.get(indices.get(1));
            Vector3f c = model.vertices.get(indices.get(2));
            double ux = (double) b.x - a.x, uy = (double) b.y - a.y, uz = (double) b.z - a.z;
            double vx = (double) c.x - a.x, vy = (double) c.y - a.y, vz = (double) c.z - a.z;
            double nx = uy * vz - uz * vy;
            double ny = uz * vx - ux * vz;
            double nz = ux * vy - uy * vx;
            for (int index : indices) {
                sums[index][0] += nx;
                sums[index][1] += ny;
                sums[index][2] += nz;
            }
            triangle.setNormalIndices(new ArrayList<>(indices));
        }
        model.normals.clear();
        for (double[] n : sums) {
            double length = Math.sqrt(n[0] * n[0] + n[1] * n[1] + n[2] * n[2]);
            model.normals.add(length > 0 && Double.isFinite(length)
                    ? new Vector3f((float) (n[0] / length), (float) (n[1] / length), (float) (n[2] / length))
                    : new Vector3f(0, 0, 0));
        }
    }
}
