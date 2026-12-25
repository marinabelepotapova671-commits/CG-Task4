package com.cgvsu.render_engine;

import com.cgvsu.math.*;

public final class GraphicConveyor {
    public static Matrix4f rotateScaleTranslate() {
        return Matrix4f.identity();
    }

    public static Matrix4f lookAt(Vector3f eye, Vector3f target) {
        Vector3f back = eye.minus(target).unit();
        if (back.length() == 0) back = new Vector3f(0, 0, 1);
        Vector3f up = Math.abs(back.y) > 0.99999 ? new Vector3f(0, 0, 1) : new Vector3f(0, 1, 0);
        Vector3f right = up.cross(back).unit();
        up = back.cross(right).unit();
        return new Matrix4f(
                right.x,
                right.y,
                right.z,
                -right.dot(eye),
                up.x,
                up.y,
                up.z,
                -up.dot(eye),
                back.x,
                back.y,
                back.z,
                -back.dot(eye),
                0,
                0,
                0,
                1);
    }

    public static Matrix4f perspective(float fov, float aspect, float near, float far) {
        if (!(near > 0 && far > near && aspect > 0 && fov > 0 && fov < Math.PI))
            throw new IllegalArgumentException("Invalid frustum");
        double f = 1 / Math.tan(fov / 2);
        return new Matrix4f(
                f / aspect,
                0,
                0,
                0,
                0,
                f,
                0,
                0,
                0,
                0,
                -(far + near) / (far - near),
                -2.0 * near * far / (far - near),
                0,
                0,
                -1,
                0);
    }
}
