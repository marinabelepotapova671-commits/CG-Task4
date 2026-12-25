package com.cgvsu.math;

// Это заготовка для собственной библиотеки для работы с линейной алгеброй
public class Vector3f {
    public Vector3f(float x, float y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public boolean equals(Vector3f other) {
        // todo: желательно, чтобы это была глобальная константа
        final float eps = 1e-7f;
        return Math.abs(x - other.x) < eps
                && Math.abs(y - other.y) < eps
                && Math.abs(z - other.z) < eps;
    }

    public float x, y, z;

    public Vector3f(Vector3f v) {
        this(v.x, v.y, v.z);
    }

    public void add(Vector3f v) {
        x += v.x;
        y += v.y;
        z += v.z;
    }

    public Vector3f plus(Vector3f v) {
        return new Vector3f(x + v.x, y + v.y, z + v.z);
    }

    public Vector3f minus(Vector3f v) {
        return new Vector3f(x - v.x, y - v.y, z - v.z);
    }

    public Vector3f times(double k) {
        return new Vector3f((float) (x * k), (float) (y * k), (float) (z * k));
    }

    public double dot(Vector3f v) {
        return (double) x * v.x + (double) y * v.y + (double) z * v.z;
    }

    public Vector3f cross(Vector3f v) {
        return new Vector3f(y * v.z - z * v.y, z * v.x - x * v.z, x * v.y - y * v.x);
    }

    public double length() {
        return Math.sqrt(dot(this));
    }

    public Vector3f unit() {
        double len = length();
        return len > 0 ? times(1 / len) : new Vector3f(0, 0, 0);
    }
}
