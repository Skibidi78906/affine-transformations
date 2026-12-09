package com.cgvsu.math;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class Matrix4fTest {

    @Test
    void testIdentityMatrixLeavesVectorUnchanged() {
        Matrix4f identity = Matrix4f.createIdentity();
        Vector3f point = new Vector3f(-3.5f, 7.2f, 11.0f);
        assertEquals(point, identity.multiplyPoint(point));
    }

    @Test
    void testTranslationMatrixPositiveNegativeAndZero() {
        Matrix4f t = Matrix4f.createTranslation(10f, -5f, 0.5f);
        Vector3f p = new Vector3f(1f, 2f, 3f);
        assertEquals(new Vector3f(11f, -3f, 3.5f), t.multiplyPoint(p));

        // Перемещение на нулевой вектор не меняет координаты
        Matrix4f zeroT = Matrix4f.createTranslation(0f, 0f, 0f);
        assertEquals(p, zeroT.multiplyPoint(p));

        // Направляющий вектор не должен сдвигаться при translation
        assertEquals(p, t.multiplyDirection(p));
    }

    @Test
    void testScaleMatrixStretchCompressReflectAndCollapse() {
        Vector3f p = new Vector3f(2f, -4f, 6f);

        // Растяжение и сжатие
        Matrix4f scale = Matrix4f.createScale(2f, 0.5f, 1.5f);
        assertEquals(new Vector3f(4f, -2f, 9f), scale.multiplyPoint(p));

        // Отражение (отрицательный масштаб)
        Matrix4f reflect = Matrix4f.createScale(-1f, -1f, -1f);
        assertEquals(new Vector3f(-2f, 4f, -6f), reflect.multiplyPoint(p));

        // Крайний случай: нулевой масштаб (схлопывание в начало координат)
        Matrix4f zeroScale = Matrix4f.createScale(0f, 0f, 0f);
        assertEquals(new Vector3f(0f, 0f, 0f), zeroScale.multiplyPoint(p));
    }

    @Test
    void testRotationAroundXAxis() {
        // Поворот на +90 градусов вокруг X: (0, 1, 0) -> (0, 0, 1)
        Matrix4f rotX90 = Matrix4f.createRotationX((float) Math.toRadians(90));
        assertEquals(new Vector3f(0f, 0f, 1f), rotX90.multiplyPoint(new Vector3f(0f, 1f, 0f)));

        // Поворот на 360 градусов возвращает точку на место
        Matrix4f rotX360 = Matrix4f.createRotationX((float) Math.toRadians(360));
        Vector3f arbitrary = new Vector3f(3f, -2f, 5f);
        assertTrue(arbitrary.equalsEps(rotX360.multiplyPoint(arbitrary), 1e-4f));
    }

    @Test
    void testRotationAroundYAxis() {
        // Поворот на +90 градусов вокруг Y: (0, 0, 1) -> (1, 0, 0)
        Matrix4f rotY90 = Matrix4f.createRotationY((float) Math.toRadians(90));
        assertEquals(new Vector3f(1f, 0f, 0f), rotY90.multiplyPoint(new Vector3f(0f, 0f, 1f)));

        // Отрицательный угол -90 градусов вокруг Y: (1, 0, 0) -> (0, 0, 1)
        Matrix4f rotYMinus90 = Matrix4f.createRotationY((float) Math.toRadians(-90));
        assertEquals(new Vector3f(0f, 0f, 1f), rotYMinus90.multiplyPoint(new Vector3f(1f, 0f, 0f)));
    }

    @Test
    void testRotationAroundZAxis() {
        // Поворот на +90 градусов вокруг Z: (1, 0, 0) -> (0, 1, 0)
        Matrix4f rotZ90 = Matrix4f.createRotationZ((float) Math.toRadians(90));
        assertEquals(new Vector3f(0f, 1f, 0f), rotZ90.multiplyPoint(new Vector3f(1f, 0f, 0f)));

        // Поворот на 180 градусов вокруг Z: (1, 2, 3) -> (-1, -2, 3)
        Matrix4f rotZ180 = Matrix4f.createRotationZ((float) Math.toRadians(180));
        assertTrue(new Vector3f(-1f, -2f, 3f).equalsEps(rotZ180.multiplyPoint(new Vector3f(1f, 2f, 3f)), 1e-4f));
    }

    @Test
    void testMatrixMultiplicationOrderMatters() {
        Matrix4f scale = Matrix4f.createScale(2f, 2f, 2f);
        Matrix4f translate = Matrix4f.createTranslation(5f, 0f, 0f);
        Vector3f p = new Vector3f(1f, 0f, 0f);

        // Сначала масштаб (1 -> 2), затем сдвиг (+5) = 7
        Matrix4f translateAfterScale = translate.multiply(scale);
        assertEquals(new Vector3f(7f, 0f, 0f), translateAfterScale.multiplyPoint(p));

        // Сначала сдвиг (1 + 5 = 6), затем масштаб (*2) = 12
        Matrix4f scaleAfterTranslate = scale.multiply(translate);
        assertEquals(new Vector3f(12f, 0f, 0f), scaleAfterTranslate.multiplyPoint(p));
    }

    @Test
    void testHomogeneousDivisionAndZeroWEdgeCase() {
        // Матрица с w = 2 (координаты должны поделиться на 2)
        Matrix4f m = Matrix4f.createIdentity();
        m.set(3, 3, 2f);
        Vector3f res = m.multiplyPoint(new Vector3f(4f, -6f, 8f));
        assertEquals(new Vector3f(2f, -3f, 4f), res);

        // Крайний случай: w = 0 -> деление на ноль выбрасывает ArithmeticException
        Matrix4f zeroW = Matrix4f.createIdentity();
        zeroW.set(3, 3, 0f);
        assertThrows(ArithmeticException.class, () -> zeroW.multiplyPoint(new Vector3f(1f, 2f, 3f)));
    }

    @Test
    void testInvalidArgumentsAndBoundsThrowExceptions() {
        Matrix4f m = Matrix4f.createIdentity();

        assertThrows(IllegalArgumentException.class, () -> m.multiply((Matrix4f) null));
        assertThrows(IllegalArgumentException.class, () -> m.multiplyPoint(null));
        assertThrows(IllegalArgumentException.class, () -> m.multiplyDirection(null));

        assertThrows(IndexOutOfBoundsException.class, () -> m.get(-1, 0));
        assertThrows(IndexOutOfBoundsException.class, () -> m.get(0, 4));
        assertThrows(IndexOutOfBoundsException.class, () -> m.set(4, 0, 1f));

        assertThrows(IllegalArgumentException.class, () -> Matrix4f.createTranslation(Float.NaN, 0f, 0f));
        assertThrows(IllegalArgumentException.class, () -> Matrix4f.createScale(1f, Float.POSITIVE_INFINITY, 1f));
        assertThrows(IllegalArgumentException.class, () -> Matrix4f.createRotationX(Float.NaN));

        assertThrows(IllegalArgumentException.class, () -> new Matrix4f(null));
        assertThrows(IllegalArgumentException.class, () -> new Matrix4f(new float[3][4]));
        assertThrows(IllegalArgumentException.class, () -> new Matrix4f(new float[][]{{1, 2}, {1, 2, 3, 4}, {1, 2, 3, 4}, {1, 2, 3, 4}}));
    }

    @Test
    void testNormalMatrixSingularReturnsNull() {
        // При нулевом масштабе определитель равен 0 -> обратная матрица не существует
        Matrix4f zeroScale = Matrix4f.createScale(0f, 1f, 1f);
        assertNull(zeroScale.createNormalMatrix());
    }
}
