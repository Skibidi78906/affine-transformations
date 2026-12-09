package com.cgvsu.math;

import java.util.Objects;

public class Vector3f {
    public static final float EPS = 1e-5f;

    private float x;
    private float y;
    private float z;

    public Vector3f(float x, float y, float z) {
        if (!Float.isFinite(x) || !Float.isFinite(y) || !Float.isFinite(z)) {
            throw new IllegalArgumentException("Vector coordinates must be finite numbers.");
        }
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public Vector3f(Vector3f other) {
        if (other == null) {
            throw new IllegalArgumentException("Source vector cannot be null.");
        }
        this.x = other.x;
        this.y = other.y;
        this.z = other.z;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public float getZ() {
        return z;
    }

    public void setX(float x) {
        if (!Float.isFinite(x)) {
            throw new IllegalArgumentException("X must be a finite number.");
        }
        this.x = x;
    }

    public void setY(float y) {
        if (!Float.isFinite(y)) {
            throw new IllegalArgumentException("Y must be a finite number.");
        }
        this.y = y;
    }

    public void setZ(float z) {
        if (!Float.isFinite(z)) {
            throw new IllegalArgumentException("Z must be a finite number.");
        }
        this.z = z;
    }

    public float length() {
        return (float) Math.sqrt(x * x + y * y + z * z);
    }

    public Vector3f normalized() {
        float len = length();
        if (Math.abs(len) < EPS) {
            throw new ArithmeticException("Cannot normalize zero-length vector.");
        }
        return new Vector3f(x / len, y / len, z / len);
    }

    public boolean equalsEps(Vector3f other) {
        return equalsEps(other, EPS);
    }

    public boolean equalsEps(Vector3f other, float eps) {
        if (other == null) {
            return false;
        }
        return Math.abs(this.x - other.x) < eps
                && Math.abs(this.y - other.y) < eps
                && Math.abs(this.z - other.z) < eps;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Vector3f)) return false;
        return equalsEps((Vector3f) o);
    }

    @Override
    public int hashCode() {
        return Objects.hash(Math.round(x / EPS), Math.round(y / EPS), Math.round(z / EPS));
    }

    @Override
    public String toString() {
        return "(" + x + ", " + y + ", " + z + ")";
    }
}
