package com.epirate163.minegl.api.transform;

import java.util.Objects;

public class Affine3d implements AffineTransform3d {

    private Affine3d cachedInverse;
    private boolean inverseAttempted = false;


    private final double m00;
    private final double m01;
    private final double m02;
    private final double m03;
    private final double m10;
    private final double m11;
    private final double m12;
    private final double m13;
    private final double m20;
    private final double m21;
    private final double m22;
    private final double m23;

    public Affine3d(
            double m00, double m01, double m02, double m03,
            double m10, double m11, double m12, double m13,
            double m20, double m21, double m22, double m23
    ) {
        requireFinite(
                m00, m01, m02, m03,
                m10, m11, m12, m13,
                m20, m21, m22, m23
        );

        this.m00 = normalizeZero(m00);
        this.m01 = normalizeZero(m01);
        this.m02 = normalizeZero(m02);
        this.m03 = normalizeZero(m03);
        this.m10 = normalizeZero(m10);
        this.m11 = normalizeZero(m11);
        this.m12 = normalizeZero(m12);
        this.m13 = normalizeZero(m13);
        this.m20 = normalizeZero(m20);
        this.m21 = normalizeZero(m21);
        this.m22 = normalizeZero(m22);
        this.m23 = normalizeZero(m23);
    }

    @Override
    public final double m00() {
        return m00;
    }

    @Override
    public final double m01() {
        return m01;
    }

    @Override
    public final double m02() {
        return m02;
    }

    @Override
    public final double m03() {
        return m03;
    }

    @Override
    public final double m10() {
        return m10;
    }

    @Override
    public final double m11() {
        return m11;
    }

    @Override
    public final double m12() {
        return m12;
    }

    @Override
    public final double m13() {
        return m13;
    }

    @Override
    public final double m20() {
        return m20;
    }

    @Override
    public final double m21() {
        return m21;
    }

    @Override
    public final double m22() {
        return m22;
    }

    @Override
    public final double m23() {
        return m23;
    }

    @Override
    public final double m30() {
        return 0;
    }

    @Override
    public final double m31() {
        return 0;
    }

    @Override
    public final double m32() {
        return 0;
    }

    @Override
    public final double m33() {
        return 1;
    }

    @Override
    public final double get(int row, int column) {
        if (row < 0 || row > 3 || column < 0 || column > 3) {
            throw new IndexOutOfBoundsException(
                    "Row and column must be between 0 and 3"
            );
        }

        return switch (row * 4 + column) {
            case 0 -> m00;
            case 1 -> m01;
            case 2 -> m02;
            case 3 -> m03;
            case 4 -> m10;
            case 5 -> m11;
            case 6 -> m12;
            case 7 -> m13;
            case 8 -> m20;
            case 9 -> m21;
            case 10 -> m22;
            case 11 -> m23;
            case 12, 13, 14 -> 0.0;
            case 15 -> 1.0;
            default -> throw new AssertionError();
        };
    }

    @Override
    public final Vector3d getTranslationVector() {
        return new Vector3d(m03, m13, m23);
    }

    @Override
    public final Affine3d getLinear() {
        return new Affine3d(
                m00, m01, m02, 0.0,
                m10, m11, m12, 0.0,
                m20, m21, m22, 0.0
        );
    }

    @Override
    public final Vector3d applyToPoint(Vector3d point) {
        Objects.requireNonNull(point, "Point must not be null.");

        double x = point.x();
        double y = point.y();
        double z = point.z();

        return new Vector3d(
                m00 * x + m01 * y + m02 * z + m03,
                m10 * x + m11 * y + m12 * z + m13,
                m20 * x + m21 * y + m22 * z + m23
        );
    }

    @Override
    public final Vector3d applyToVector(Vector3d vector) {
        Objects.requireNonNull(vector, "Vector must not be null.");

        double x = vector.x();
        double y = vector.y();
        double z = vector.z();

        return new Vector3d(
                m00 * x + m01 * y + m02 * z,
                m10 * x + m11 * y + m12 * z,
                m20 * x + m21 * y + m22 * z
        );
    }

    @Override
    public final double determinant() {
        return m00 * (m11 * m22 - m12 * m21)
                - m01 * (m10 * m22 - m12 * m20)
                + m02 * (m10 * m21 - m11 * m20);
    }

    @Override
    public synchronized boolean hasNumericalInverse() {
        if (cachedInverse != null) {
            return true;
        }
        if (inverseAttempted) {
            return false;
        }
        cachedInverse = linearInverseOrNull();
        inverseAttempted = true;

        return cachedInverse != null;
    }

    public InvertibleAffine3d toInvertible() {
        if (!hasNumericalInverse()) {
            throw new ArithmeticException("Transformation has no numerically stable finite inverse.");
        }
        return new InvertibleAffine3d(this, cachedInverse);
    }

    @Override
    public Affine3d compose(AffineTransform3d right) {
        Objects.requireNonNull(right, "Right transformation must not be null");
        return new Affine3d(
                m00 * right.m00() + m01 * right.m10() + m02 * right.m20(),
                m00 * right.m01() + m01 * right.m11() + m02 * right.m21(),
                m00 * right.m02() + m01 * right.m12() + m02 * right.m22(),
                m00 * right.m03() + m01 * right.m13() + m02 * right.m23() + m03,

                m10 * right.m00() + m11 * right.m10() + m12 * right.m20(),
                m10 * right.m01() + m11 * right.m11() + m12 * right.m21(),
                m10 * right.m02() + m11 * right.m12() + m12 * right.m22(),
                m10 * right.m03() + m11 * right.m13() + m12 * right.m23() + m13,

                m20 * right.m00() + m21 * right.m10() + m22 * right.m20(),
                m20 * right.m01() + m21 * right.m11() + m22 * right.m21(),
                m20 * right.m02() + m21 * right.m12() + m22 * right.m22(),
                m20 * right.m03() + m21 * right.m13() + m22 * right.m23() + m23
        );
    }

    @Override
    public final boolean approximatelyEquals(AffineTransform3d other) {

        Objects.requireNonNull(other, "Other transformation must not be null.");

        return approximatelyEqual(m00, other.m00())
                && approximatelyEqual(m01, other.m01())
                && approximatelyEqual(m02, other.m02())
                && approximatelyEqual(m03, other.m03())
                && approximatelyEqual(m10, other.m10())
                && approximatelyEqual(m11, other.m11())
                && approximatelyEqual(m12, other.m12())
                && approximatelyEqual(m13, other.m13())
                && approximatelyEqual(m20, other.m20())
                && approximatelyEqual(m21, other.m21())
                && approximatelyEqual(m22, other.m22())
                && approximatelyEqual(m23, other.m23());
    }

    @Override
    public final boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof AffineTransform3d other)) {
            return false;
        }

        return m00 == other.m00()
                && m01 == other.m01()
                && m02 == other.m02()
                && m03 == other.m03()
                && m10 == other.m10()
                && m11 == other.m11()
                && m12 == other.m12()
                && m13 == other.m13()
                && m20 == other.m20()
                && m21 == other.m21()
                && m22 == other.m22()
                && m23 == other.m23();
    }

    @Override
    public final int hashCode() {
        int result = Double.hashCode(m00);
        result = 31 * result + Double.hashCode(m01);
        result = 31 * result + Double.hashCode(m02);
        result = 31 * result + Double.hashCode(m03);
        result = 31 * result + Double.hashCode(m10);
        result = 31 * result + Double.hashCode(m11);
        result = 31 * result + Double.hashCode(m12);
        result = 31 * result + Double.hashCode(m13);
        result = 31 * result + Double.hashCode(m20);
        result = 31 * result + Double.hashCode(m21);
        result = 31 * result + Double.hashCode(m22);
        result = 31 * result + Double.hashCode(m23);
        return result;
    }

    @Override
    public String toString() {
        return "AffineTransform3d["
                + "m00=" + m00 + ", m01=" + m01
                + ", m02=" + m02 + ", m03=" + m03
                + ", m10=" + m10 + ", m11=" + m11
                + ", m12=" + m12 + ", m13=" + m13
                + ", m20=" + m20 + ", m21=" + m21
                + ", m22=" + m22 + ", m23=" + m23
                + ']';
    }


    /**
     * Computes the inverse and estimates the reciprocal infinity-norm
     * condition number.
     */
    private Affine3d linearInverseOrNull() {
        double scale = maxAbs(
                m00, m01, m02,
                m10, m11, m12,
                m20, m21, m22
        );

        if (scale == 0.0) {
            return null;
        }

        double a00 = m00 / scale;
        double a01 = m01 / scale;
        double a02 = m02 / scale;
        double a10 = m10 / scale;
        double a11 = m11 / scale;
        double a12 = m12 / scale;
        double a20 = m20 / scale;
        double a21 = m21 / scale;
        double a22 = m22 / scale;

        double adj00 = a11 * a22 - a12 * a21;
        double adj01 = a02 * a21 - a01 * a22;
        double adj02 = a01 * a12 - a02 * a11;
        double adj10 = a12 * a20 - a10 * a22;
        double adj11 = a00 * a22 - a02 * a20;
        double adj12 = a02 * a10 - a00 * a12;
        double adj20 = a10 * a21 - a11 * a20;
        double adj21 = a01 * a20 - a00 * a21;
        double adj22 = a00 * a11 - a01 * a10;

        double determinant =
                a00 * adj00 + a01 * adj10 + a02 * adj20;

        double matrixNorm = Math.max(
                Math.abs(a00) + Math.abs(a01) + Math.abs(a02),
                Math.max(
                        Math.abs(a10) + Math.abs(a11) + Math.abs(a12),
                        Math.abs(a20) + Math.abs(a21) + Math.abs(a22)
                )
        );
        double adjugateNorm = Math.max(
                Math.abs(adj00) + Math.abs(adj01) + Math.abs(adj02),
                Math.max(
                        Math.abs(adj10) + Math.abs(adj11) + Math.abs(adj12),
                        Math.abs(adj20) + Math.abs(adj21) + Math.abs(adj22)
                )
        );

        if (determinant == 0.0 || adjugateNorm == 0.0) {
            return null;
        }

        double reciprocalCondition =
                Math.abs(determinant) / (matrixNorm * adjugateNorm);

        if (!Double.isFinite(reciprocalCondition)
                || reciprocalCondition <= MIN_RECIPROCAL_CONDITION) {
            return null;
        }

        double factor = 1.0 / (determinant * scale);

        double i00 = adj00 * factor;
        double i01 = adj01 * factor;
        double i02 = adj02 * factor;
        double i10 = adj10 * factor;
        double i11 = adj11 * factor;
        double i12 = adj12 * factor;
        double i20 = adj20 * factor;
        double i21 = adj21 * factor;
        double i22 = adj22 * factor;

        double i03 = -(i00 * m03 + i01 * m13 + i02 * m23);
        double i13 = -(i10 * m03 + i11 * m13 + i12 * m23);
        double i23 = -(i20 * m03 + i21 * m13 + i22 * m23);


        if (!allFinite(
                i00, i01, i02, i03,
                i10, i11, i12, i13,
                i20, i21, i22, i23
        )) {
            return null;
        }

        return new Affine3d(
                        i00, i01, i02, i03,
                        i10, i11, i12, i13,
                        i20, i21, i22, i23
        );

    }


    private static double maxAbs(double... values) {
        double maximum = 0.0;

        for (double value : values) {
            maximum = Math.max(maximum, Math.abs(value));
        }

        return maximum;
    }

    private static boolean approximatelyEqual(double first, double second) {
        double scale = Math.max(1.0, Math.max(Math.abs(first), Math.abs(second)));

        return Math.abs(first - second) <= DEFAULT_TOLERANCE * scale;
    }




    public static Affine3d I() {
        return new Affine3d(
                1.0, 0.0, 0.0, 0.0,
                0.0, 1.0, 0.0, 0.0,
                0.0, 0.0, 1.0, 0.0
        );
    }

    public static Affine3d translation(double x, double y, double z) {
        return new Affine3d(
                        1.0, 0.0, 0.0, x,
                        0.0, 1.0, 0.0, y,
                        0.0, 0.0, 1.0, z
                );
    }

    public static Affine3d translation(Vector3d translation) {
        Objects.requireNonNull(translation, "Translation must not be null");
        return translation(translation.x(), translation.y(), translation.z());
    }

    public static Affine3d scale(double scale) {
        return scale(scale, scale, scale);
    }

    public static Affine3d scale(
            double x,
            double y,
            double z
    ) {
        return new Affine3d(
                x, 0.0, 0.0, 0.0,
                0.0, y, 0.0, 0.0,
                0.0, 0.0, z, 0.0
        );
    }

    public static Affine3d scale(Vector3d scale) {
        Objects.requireNonNull(scale, "Scale must not be null");
        return scale(scale.x(), scale.y(), scale.z());
    }

    public static Affine3d rotationX(double angle) {
        if (!Double.isFinite(angle)) {
            throw new IllegalArgumentException("Angle must be finite");
        }

        double cosine = Math.cos(angle);
        double sine = Math.sin(angle);

        return new Affine3d(
                1.0, 0.0, 0.0, 0.0,
                0.0, cosine, -sine, 0.0,
                0.0, sine, cosine, 0.0
        );
    }

    public static Affine3d rotationY(double angle) {
        if (!Double.isFinite(angle)) {
            throw new IllegalArgumentException("Angle must be finite");
        }

        double cosine = Math.cos(angle);
        double sine = Math.sin(angle);

        return new Affine3d(
                cosine, 0.0, sine, 0.0,
                0.0, 1.0, 0.0, 0.0,
                -sine, 0.0, cosine, 0.0
        );
    }

    public static Affine3d rotationZ(double angle) {
        if (!Double.isFinite(angle)) {
            throw new IllegalArgumentException("Angle must be finite");
        }

        double cosine = Math.cos(angle);
        double sine = Math.sin(angle);

        return new Affine3d(
                cosine, -sine, 0.0, 0.0,
                sine, cosine, 0.0, 0.0,
                0.0, 0.0, 1.0, 0.0
        );
    }

    










    static boolean isNumericallyStableInversePair(
            Affine3d transform,
            Affine3d inverse
    ) {
        Objects.requireNonNull(transform);
        Objects.requireNonNull(inverse);

        double transformNorm = transform.linearInfinityNorm();

        double inverseNorm = inverse.linearInfinityNorm();

        if (transformNorm == 0.0 || inverseNorm == 0.0) {
            return false;
        }

        double product = transformNorm * inverseNorm;

        if (!Double.isFinite(product)) {
            return false;
        }

        double reciprocalCondition = 1.0 / product;

        return reciprocalCondition > MIN_RECIPROCAL_CONDITION;
    }

    private double linearInfinityNorm() {
        return Math.max(
                Math.abs(m00) + Math.abs(m01) + Math.abs(m02),
                Math.max(
                        Math.abs(m10) + Math.abs(m11) + Math.abs(m12),
                        Math.abs(m20) + Math.abs(m21) + Math.abs(m22)
                )
        );
    }

    private static double normalizeZero(double value) {
        return value == 0.0 ? 0.0 : value;
    }

    private static void requireValidTolerance(double tolerance) {
        if (!Double.isFinite(tolerance) || tolerance < 0.0) {
            throw new IllegalArgumentException(
                    "Tolerance must be finite and non-negative"
            );
        }
    }


    private static void requireFinite(double... values) {
        if (!allFinite(values)) {
            throw new IllegalArgumentException(
                    "Transform entries must be finite"
            );
        }
    }

    private static boolean allFinite(double... values) {
        for (double value : values) {
            if (!Double.isFinite(value)) {
                return false;
            }
        }

        return true;
    }

}