package com.cgvsu.render_engine;

import com.cgvsu.math.Vector3f;
import com.cgvsu.render_engine.raster.ClipVertex;
import com.cgvsu.render_engine.raster.VertexTransform;
import javax.vecmath.Matrix4f;
import javax.vecmath.SingularMatrixException;

public final class ProjectionAdapter implements VertexTransform {
    private final Matrix4f mvp;
    private final Matrix4f normalMatrix;

    public ProjectionAdapter(Camera camera, Matrix4f modelMatrix) {
        mvp = new Matrix4f(modelMatrix);
        mvp.mul(camera.getViewMatrix());
        mvp.mul(camera.getProjectionMatrix());

        normalMatrix = new Matrix4f(modelMatrix);
        try {
            normalMatrix.invert();
            normalMatrix.transpose();
        } catch (SingularMatrixException ex) {
            normalMatrix.setZero();
        }
    }

    @Override
    public ClipVertex transform(Vector3f vertex, Vector3f normal) {
        double x = vertex.x, y = vertex.y, z = vertex.z;
        double nx = normal.x, ny = normal.y, nz = normal.z;
        double transformedNx = nx * normalMatrix.m00 + ny * normalMatrix.m10 + nz * normalMatrix.m20;
        double transformedNy = nx * normalMatrix.m01 + ny * normalMatrix.m11 + nz * normalMatrix.m21;
        double transformedNz = nx * normalMatrix.m02 + ny * normalMatrix.m12 + nz * normalMatrix.m22;
        double length = Math.sqrt(transformedNx * transformedNx + transformedNy * transformedNy + transformedNz * transformedNz);
        if (length > 0 && Double.isFinite(length)) {
            transformedNx /= length;
            transformedNy /= length;
            transformedNz /= length;
        }
        return new ClipVertex(
                x * mvp.m00 + y * mvp.m10 + z * mvp.m20 + mvp.m30,
                x * mvp.m01 + y * mvp.m11 + z * mvp.m21 + mvp.m31,
                x * mvp.m02 + y * mvp.m12 + z * mvp.m22 + mvp.m32,
                x * mvp.m03 + y * mvp.m13 + z * mvp.m23 + mvp.m33,
                transformedNx, transformedNy, transformedNz, 0, 0);
    }
}
