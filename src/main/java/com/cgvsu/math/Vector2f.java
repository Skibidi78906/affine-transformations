package com.cgvsu.math;

import java.util.Objects;

public class Vector2f {
    public static final float EPS = 1e-6f;
    private float x;
    private float y;

    public Vector2f(float x, float y) {
        if (!Float.isFinite(x) || !Float.isFinite(y)) {
            throw new IllegalArgumentException("Vector coordinates must be finite numbers.");
        }
        this.x = x;
        this.y = y;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public boolean equalsEps(Vector2f other) {
        if (other == null) {
            return false;
        }
        return Math.abs(this.x - other.x) < EPS && Math.abs(this.y - other.y) < EPS;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Vector2f)) return false;
        return equalsEps((Vector2f) o);
    }

    @Override
    public int hashCode() {
        return Objects.hash(Math.round(x / EPS), Math.round(y / EPS));
    }

    @Override
    public String toString() {
        return "(" + x + ", " + y + ")";
    }
}
