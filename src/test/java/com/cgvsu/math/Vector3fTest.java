package com.cgvsu.math;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class Vector3fTest {

    @Test
    void testConstructorAndGetters() {
        Vector3f v = new Vector3f(1.5f, -2.5f, 3.0f);
        assertEquals(1.5f, v.getX(), Vector3f.EPS);
        assertEquals(-2.5f, v.getY(), Vector3f.EPS);
        assertEquals(3.0f, v.getZ(), Vector3f.EPS);
    }

    @Test
    void testCopyConstructor() {
        Vector3f original = new Vector3f(4f, 5f, 6f);
        Vector3f copy = new Vector3f(original);
        assertEquals(original, copy);
        copy.setX(100f);
        assertEquals(4f, original.getX(), Vector3f.EPS);
    }

    @Test
    void testCopyConstructorNullThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Vector3f(null));
    }

    @Test
    void testNonFiniteCoordinatesThrow() {
        assertThrows(IllegalArgumentException.class, () -> new Vector3f(Float.NaN, 0f, 0f));
        assertThrows(IllegalArgumentException.class, () -> new Vector3f(0f, Float.POSITIVE_INFINITY, 0f));
        assertThrows(IllegalArgumentException.class, () -> new Vector3f(0f, 0f, Float.NEGATIVE_INFINITY));

        Vector3f v = new Vector3f(1f, 2f, 3f);
        assertThrows(IllegalArgumentException.class, () -> v.setX(Float.NaN));
        assertThrows(IllegalArgumentException.class, () -> v.setY(Float.POSITIVE_INFINITY));
        assertThrows(IllegalArgumentException.class, () -> v.setZ(Float.NEGATIVE_INFINITY));
    }

    @Test
    void testLengthAndNormalization() {
        Vector3f v = new Vector3f(3f, 4f, 0f);
        assertEquals(5f, v.length(), Vector3f.EPS);

        Vector3f norm = v.normalized();
        assertEquals(1f, norm.length(), Vector3f.EPS);
        assertEquals(new Vector3f(0.6f, 0.8f, 0f), norm);
    }

    @Test
    void testNormalizeZeroVectorThrowsDivisionByZero() {
        Vector3f zero = new Vector3f(0f, 0f, 0f);
        assertThrows(ArithmeticException.class, zero::normalized);
    }

    @Test
    void testVector2fValidationAndEquals() {
        Vector2f vt1 = new Vector2f(0.5f, 0.25f);
        Vector2f vt2 = new Vector2f(0.5000001f, 0.25f);
        assertEquals(vt1, vt2);
        assertThrows(IllegalArgumentException.class, () -> new Vector2f(Float.NaN, 1f));
        assertThrows(IllegalArgumentException.class, () -> new Vector2f(1f, Float.POSITIVE_INFINITY));
    }
}
