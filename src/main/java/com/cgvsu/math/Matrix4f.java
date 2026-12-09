package com.cgvsu.math;

public class Matrix4f {
    public static final float EPS = 1e-5f;
    private final float[][] matrix;

    public Matrix4f() {
        this.matrix = new float[4][4];
    }

    public Matrix4f(float[][] values) {
        if (values == null || values.length != 4) {
            throw new IllegalArgumentException("Matrix values must be a 4x4 array.");
        }
        this.matrix = new float[4][4];
        for (int r = 0; r < 4; r++) {
            if (values[r] == null || values[r].length != 4) {
                throw new IllegalArgumentException("Each row of Matrix4f must have length 4.");
            }
            for (int c = 0; c < 4; c++) {
                if (!Float.isFinite(values[r][c])) {
                    throw new IllegalArgumentException("Matrix elements must be finite numbers.");
                }
                this.matrix[r][c] = values[r][c];
            }
        }
    }

    public static Matrix4f createIdentity() {
        Matrix4f m = new Matrix4f();
        m.matrix[0][0] = 1f;
        m.matrix[1][1] = 1f;
        m.matrix[2][2] = 1f;
        m.matrix[3][3] = 1f;
        return m;
    }

    public static Matrix4f createTranslation(float tx, float ty, float tz) {
        validateFinite(tx, ty, tz);
        Matrix4f m = createIdentity();
        m.matrix[0][3] = tx;
        m.matrix[1][3] = ty;
        m.matrix[2][3] = tz;
        return m;
    }

    public static Matrix4f createScale(float sx, float sy, float sz) {
        validateFinite(sx, sy, sz);
        Matrix4f m = createIdentity();
        m.matrix[0][0] = sx;
        m.matrix[1][1] = sy;
        m.matrix[2][2] = sz;
        return m;
    }

    public static Matrix4f createRotationX(float angleRad) {
        validateFinite(angleRad);
        Matrix4f m = createIdentity();
        float cos = (float) Math.cos(angleRad);
        float sin = (float) Math.sin(angleRad);
        m.matrix[1][1] = cos;
        m.matrix[1][2] = -sin;
        m.matrix[2][1] = sin;
        m.matrix[2][2] = cos;
        return m;
    }

    public static Matrix4f createRotationY(float angleRad) {
        validateFinite(angleRad);
        Matrix4f m = createIdentity();
        float cos = (float) Math.cos(angleRad);
        float sin = (float) Math.sin(angleRad);
        m.matrix[0][0] = cos;
        m.matrix[0][2] = sin;
        m.matrix[2][0] = -sin;
        m.matrix[2][2] = cos;
        return m;
    }

    public static Matrix4f createRotationZ(float angleRad) {
        validateFinite(angleRad);
        Matrix4f m = createIdentity();
        float cos = (float) Math.cos(angleRad);
        float sin = (float) Math.sin(angleRad);
        m.matrix[0][0] = cos;
        m.matrix[0][1] = -sin;
        m.matrix[1][0] = sin;
        m.matrix[1][1] = cos;
        return m;
    }

    private static void validateFinite(float... values) {
        for (float v : values) {
            if (!Float.isFinite(v)) {
                throw new IllegalArgumentException("Transformation parameters must be finite numbers.");
            }
        }
    }

    public float get(int row, int col) {
        checkBounds(row, col);
        return matrix[row][col];
    }

    public void set(int row, int col, float value) {
        checkBounds(row, col);
        if (!Float.isFinite(value)) {
            throw new IllegalArgumentException("Matrix element must be finite.");
        }
        matrix[row][col] = value;
    }

    private void checkBounds(int row, int col) {
        if (row < 0 || row >= 4 || col < 0 || col >= 4) {
            throw new IndexOutOfBoundsException("Matrix4f indices must be in [0..3], got (" + row + ", " + col + ").");
        }
    }

    /**
     * Умножает матрицу 4x4 на 3D-точку в однородных координатах (x, y, z, 1) с перспективным делением на w.
     */
    public Vector3f multiplyPoint(Vector3f v) {
        if (v == null) {
            throw new IllegalArgumentException("Vector cannot be null.");
        }
        float vx = v.getX();
        float vy = v.getY();
        float vz = v.getZ();

        float newX = matrix[0][0] * vx + matrix[0][1] * vy + matrix[0][2] * vz + matrix[0][3];
        float newY = matrix[1][0] * vx + matrix[1][1] * vy + matrix[1][2] * vz + matrix[1][3];
        float newZ = matrix[2][0] * vx + matrix[2][1] * vy + matrix[2][2] * vz + matrix[2][3];
        float w = matrix[3][0] * vx + matrix[3][1] * vy + matrix[3][2] * vz + matrix[3][3];

        if (Math.abs(w) < EPS) {
            throw new ArithmeticException("Homogeneous coordinate w is zero; division by zero.");
        }
        if (Math.abs(w - 1f) > EPS) {
            newX /= w;
            newY /= w;
            newZ /= w;
        }
        return new Vector3f(newX, newY, newZ);
    }

    /**
     * Умножает матрицу на направляющий вектор (x, y, z, 0) — без учёта сдвига (translation).
     */
    public Vector3f multiplyDirection(Vector3f v) {
        if (v == null) {
            throw new IllegalArgumentException("Vector cannot be null.");
        }
        float vx = v.getX();
        float vy = v.getY();
        float vz = v.getZ();

        float newX = matrix[0][0] * vx + matrix[0][1] * vy + matrix[0][2] * vz;
        float newY = matrix[1][0] * vx + matrix[1][1] * vy + matrix[1][2] * vz;
        float newZ = matrix[2][0] * vx + matrix[2][1] * vy + matrix[2][2] * vz;
        return new Vector3f(newX, newY, newZ);
    }

    /**
     * Умножение матрицы на матрицу: this * other.
     */
    public Matrix4f multiply(Matrix4f other) {
        if (other == null) {
            throw new IllegalArgumentException("Other matrix cannot be null.");
        }
        Matrix4f result = new Matrix4f();
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 4; col++) {
                float sum = 0f;
                for (int i = 0; i < 4; i++) {
                    sum += this.matrix[row][i] * other.matrix[i][col];
                }
                result.matrix[row][col] = sum;
            }
        }
        return result;
    }

    /**
     * Транспонирование верхней левой подматрицы 3x3 и её обращение (для корректной трансформации нормалей).
     * Возвращает null, если определитель равен 0 (вырожденное масштабирование).
     */
    public Matrix4f createNormalMatrix() {
        float a00 = matrix[0][0], a01 = matrix[0][1], a02 = matrix[0][2];
        float a10 = matrix[1][0], a11 = matrix[1][1], a12 = matrix[1][2];
        float a20 = matrix[2][0], a21 = matrix[2][1], a22 = matrix[2][2];

        float c00 = a11 * a22 - a12 * a21;
        float c01 = -(a10 * a22 - a12 * a20);
        float c02 = a10 * a21 - a11 * a20;

        float det = a00 * c00 + a01 * c01 + a02 * c02;
        if (Math.abs(det) < EPS) {
            return null;
        }

        float c10 = -(a01 * a22 - a02 * a21);
        float c11 = a00 * a22 - a02 * a20;
        float c12 = -(a00 * a21 - a01 * a20);

        float c20 = a01 * a12 - a02 * a11;
        float c21 = -(a00 * a12 - a02 * a10);
        float c22 = a00 * a11 - a01 * a10;

        float invDet = 1.0f / det;

        // Обратная транспонированная матрица (inverse-transpose) совпадает с матрицей алгебраических дополнений / det!
        Matrix4f normalMat = createIdentity();
        normalMat.matrix[0][0] = c00 * invDet;
        normalMat.matrix[0][1] = c01 * invDet;
        normalMat.matrix[0][2] = c02 * invDet;

        normalMat.matrix[1][0] = c10 * invDet;
        normalMat.matrix[1][1] = c11 * invDet;
        normalMat.matrix[1][2] = c12 * invDet;

        normalMat.matrix[2][0] = c20 * invDet;
        normalMat.matrix[2][1] = c21 * invDet;
        normalMat.matrix[2][2] = c22 * invDet;
        return normalMat;
    }

    public boolean equalsEps(Matrix4f other) {
        return equalsEps(other, EPS);
    }

    public boolean equalsEps(Matrix4f other, float eps) {
        if (other == null) {
            return false;
        }
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                if (Math.abs(this.matrix[r][c] - other.matrix[r][c]) >= eps) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Matrix4f)) return false;
        return equalsEps((Matrix4f) o);
    }

    @Override
    public int hashCode() {
        int result = 1;
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                result = 31 * result + Math.round(matrix[r][c] / EPS);
            }
        }
        return result;
    }
}
