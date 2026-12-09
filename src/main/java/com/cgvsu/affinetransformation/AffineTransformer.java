package com.cgvsu.affinetransformation;

import com.cgvsu.math.Matrix4f;
import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;

import java.util.List;

/**
 * Класс для построения и применения аффинных преобразований 3D-модели на основе матриц 4x4.
 * Поддерживает перемещение (translation), поворот вокруг осей X, Y, Z (rotation)
 * и масштабирование вдоль осей X, Y, Z (scale), а также произвольную композицию операций.
 */
public class AffineTransformer {

    private Matrix4f transformationMatrix;

    public AffineTransformer() {
        this.transformationMatrix = Matrix4f.createIdentity();
    }

    public AffineTransformer(Matrix4f initialMatrix) {
        if (initialMatrix == null) {
            throw new IllegalArgumentException("Initial matrix cannot be null.");
        }
        this.transformationMatrix = initialMatrix;
    }

    public Matrix4f getTransformationMatrix() {
        return transformationMatrix;
    }

    /**
     * Добавляет перемещение на вектор (tx, ty, tz) поверх текущих преобразований: M_new = T * M_old.
     */
    public AffineTransformer translate(float tx, float ty, float tz) {
        Matrix4f t = Matrix4f.createTranslation(tx, ty, tz);
        this.transformationMatrix = t.multiply(this.transformationMatrix);
        return this;
    }

    public AffineTransformer translate(Vector3f offset) {
        if (offset == null) {
            throw new IllegalArgumentException("Translation vector cannot be null.");
        }
        return translate(offset.getX(), offset.getY(), offset.getZ());
    }

    /**
     * Добавляет масштабирование вдоль осей X, Y, Z поверх текущих преобразований: M_new = S * M_old.
     */
    public AffineTransformer scale(float sx, float sy, float sz) {
        Matrix4f s = Matrix4f.createScale(sx, sy, sz);
        this.transformationMatrix = s.multiply(this.transformationMatrix);
        return this;
    }

    /**
     * Поворот вокруг оси X на угол в градусах.
     */
    public AffineTransformer rotateXDegrees(float angleDegrees) {
        validateAngle(angleDegrees);
        return rotateXRadians((float) Math.toRadians(angleDegrees));
    }

    /**
     * Поворот вокруг оси Y на угол в градусах.
     */
    public AffineTransformer rotateYDegrees(float angleDegrees) {
        validateAngle(angleDegrees);
        return rotateYRadians((float) Math.toRadians(angleDegrees));
    }

    /**
     * Поворот вокруг оси Z на угол в градусах.
     */
    public AffineTransformer rotateZDegrees(float angleDegrees) {
        validateAngle(angleDegrees);
        return rotateZRadians((float) Math.toRadians(angleDegrees));
    }

    /**
     * Поворот вокруг оси X на угол в радианах.
     */
    public AffineTransformer rotateXRadians(float angleRadians) {
        Matrix4f rx = Matrix4f.createRotationX(angleRadians);
        this.transformationMatrix = rx.multiply(this.transformationMatrix);
        return this;
    }

    /**
     * Поворот вокруг оси Y на угол в радианах.
     */
    public AffineTransformer rotateYRadians(float angleRadians) {
        Matrix4f ry = Matrix4f.createRotationY(angleRadians);
        this.transformationMatrix = ry.multiply(this.transformationMatrix);
        return this;
    }

    /**
     * Поворот вокруг оси Z на угол в радианах.
     */
    public AffineTransformer rotateZRadians(float angleRadians) {
        Matrix4f rz = Matrix4f.createRotationZ(angleRadians);
        this.transformationMatrix = rz.multiply(this.transformationMatrix);
        return this;
    }

    /**
     * Создаёт комбинированную матрицу TRS: сначала Scale, затем RotateX -> RotateY -> RotateZ, затем Translate.
     */
    public static Matrix4f createTrsMatrixDegrees(
            Vector3f scale,
            Vector3f rotationDegrees,
            Vector3f translation) {
        if (scale == null || rotationDegrees == null || translation == null) {
            throw new IllegalArgumentException("Scale, rotation, and translation vectors cannot be null.");
        }
        return new AffineTransformer()
                .scale(scale.getX(), scale.getY(), scale.getZ())
                .rotateXDegrees(rotationDegrees.getX())
                .rotateYDegrees(rotationDegrees.getY())
                .rotateZDegrees(rotationDegrees.getZ())
                .translate(translation.getX(), translation.getY(), translation.getZ())
                .getTransformationMatrix();
    }

    /**
     * Применяет накопленную матрицу к модели (ко всем вершинам и нормалям).
     */
    public void applyTo(Model model) {
        applyMatrix(model, this.transformationMatrix);
    }

    /**
     * Применяет переданную матрицу 4x4 к вершинам и нормалям модели.
     */
    public static void applyMatrix(Model model, Matrix4f matrix) {
        if (model == null) {
            throw new IllegalArgumentException("Model cannot be null.");
        }
        if (matrix == null) {
            throw new IllegalArgumentException("Transformation matrix cannot be null.");
        }

        List<Vector3f> vertices = model.getVertices();
        for (int i = 0; i < vertices.size(); i++) {
            Vector3f v = vertices.get(i);
            if (v == null) {
                throw new IllegalArgumentException("Model contains null vertex at index " + i);
            }
            vertices.set(i, matrix.multiplyPoint(v));
        }

        List<Vector3f> normals = model.getNormals();
        if (!normals.isEmpty()) {
            Matrix4f normalMatrix = matrix.createNormalMatrix();
            if (normalMatrix != null) {
                for (int i = 0; i < normals.size(); i++) {
                    Vector3f n = normals.get(i);
                    if (n == null) {
                        throw new IllegalArgumentException("Model contains null normal at index " + i);
                    }
                    Vector3f transformedNormal = normalMatrix.multiplyDirection(n);
                    if (transformedNormal.length() >= Vector3f.EPS) {
                        transformedNormal = transformedNormal.normalized();
                    }
                    normals.set(i, transformedNormal);
                }
            }
        }
    }

    private static void validateAngle(float angle) {
        if (!Float.isFinite(angle)) {
            throw new IllegalArgumentException("Rotation angle must be a finite number.");
        }
    }
}
