package com.cgvsu.affinetransformation;

import com.cgvsu.math.Matrix4f;
import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.objreader.ObjReader;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AffineTransformerTest {

    @Test
    void testDefaultTransformerDoesNotChangeModel() {
        Model model = createSimpleTriangleModel();
        new AffineTransformer().applyTo(model);

        assertEquals(new Vector3f(1f, 0f, 0f), model.getVertices().get(0));
        assertEquals(new Vector3f(0f, 1f, 0f), model.getVertices().get(1));
        assertEquals(new Vector3f(0f, 0f, 1f), model.getVertices().get(2));
    }

    @Test
    void testCompositeTransformationScaleRotateTranslate() {
        Model model = new Model();
        model.getVertices().add(new Vector3f(1f, 0f, 0f));

        // 1) Масштаб по X в 2 раза -> (2, 0, 0)
        // 2) Поворот вокруг Z на 90 градусов -> (0, 2, 0)
        // 3) Перемещение на (10, 5, -3) -> (10, 7, -3)
        new AffineTransformer()
                .scale(2f, 1f, 1f)
                .rotateZDegrees(90f)
                .translate(10f, 5f, -3f)
                .applyTo(model);

        assertTrue(new Vector3f(10f, 7f, -3f).equalsEps(model.getVertices().get(0), 1e-4f));
    }

    @Test
    void testCreateTrsMatrixDegrees() {
        Matrix4f trs = AffineTransformer.createTrsMatrixDegrees(
                new Vector3f(2f, 3f, 4f),
                new Vector3f(0f, 90f, 0f),
                new Vector3f(1f, 2f, 3f)
        );
        // Точка (0, 0, 1) -> scale -> (0, 0, 4) -> rotY(90) -> (4, 0, 0) -> translate -> (5, 2, 3)
        Vector3f res = trs.multiplyPoint(new Vector3f(0f, 0f, 1f));
        assertTrue(new Vector3f(5f, 2f, 3f).equalsEps(res, 1e-4f));
    }

    @Test
    void testNormalsTransformedCorrectlyUnderNonUniformScale() {
        // Наклонный отрезок с нормалью (1/sqrt(2), 1/sqrt(2), 0)
        // При сжатии по Y в 2 раза (sx=1, sy=0.5, sz=1) нормаль должна измениться пропорционально inverse-transpose (1, 2, 0) и нормализоваться
        String obj = "v 0 0 0\n"
                + "v 1 0 0\n"
                + "v 0 1 0\n"
                + "vn 0.70710678 0.70710678 0.0\n"
                + "f 1//1 2//1 3//1\n";
        Model model = ObjReader.read(obj);
        new AffineTransformer().scale(1f, 0.5f, 1f).applyTo(model);

        Vector3f expectedNormal = new Vector3f(1f, 2f, 0f).normalized();
        assertTrue(expectedNormal.equalsEps(model.getNormals().get(0), 1e-4f));
    }

    @Test
    void testEmptyModelTransformationDoesNotFail() {
        Model emptyModel = new Model();
        assertDoesNotThrow(() -> new AffineTransformer()
                .translate(1f, 2f, 3f)
                .rotateXDegrees(45f)
                .scale(2f, 2f, 2f)
                .applyTo(emptyModel));
        assertTrue(emptyModel.getVertices().isEmpty());
    }

    @Test
    void testEdgeCasesNullAndNaNArgumentsThrow() {
        AffineTransformer transformer = new AffineTransformer();

        assertThrows(IllegalArgumentException.class, () -> new AffineTransformer(null));
        assertThrows(IllegalArgumentException.class, () -> transformer.translate(null));
        assertThrows(IllegalArgumentException.class, () -> transformer.rotateXDegrees(Float.NaN));
        assertThrows(IllegalArgumentException.class, () -> transformer.rotateYDegrees(Float.POSITIVE_INFINITY));
        assertThrows(IllegalArgumentException.class, () -> transformer.rotateZDegrees(Float.NEGATIVE_INFINITY));
        assertThrows(IllegalArgumentException.class, () -> transformer.applyTo(null));
        assertThrows(IllegalArgumentException.class, () -> AffineTransformer.applyMatrix(new Model(), null));
        assertThrows(IllegalArgumentException.class, () ->
                AffineTransformer.createTrsMatrixDegrees(null, new Vector3f(0, 0, 0), new Vector3f(0, 0, 0)));
    }

    private Model createSimpleTriangleModel() {
        Model model = new Model();
        model.getVertices().add(new Vector3f(1f, 0f, 0f));
        model.getVertices().add(new Vector3f(0f, 1f, 0f));
        model.getVertices().add(new Vector3f(0f, 0f, 1f));
        return model;
    }
}
