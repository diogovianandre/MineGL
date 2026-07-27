package com.epirate163.minegl.api.transform;

import java.util.Objects;

public final class InvertibleAffine3d implements AffineTransform3d, InvertibleAffineTransform3d {

    private final Affine3d transform;
    private final Affine3d inverse;

    InvertibleAffine3d(
            Affine3d transform,
            Affine3d inverse
    ) {
        this.transform = Objects.requireNonNull(
                transform,
                "Transform must not be null"
        );
        this.inverse = Objects.requireNonNull(
                inverse,
                "Inverse must not be null"
        );
    }

    @Override
    public double m00() {
        return transform.m00();
    }

    @Override
    public double m01() {
        return transform.m01();
    }

    @Override
    public double m02() {
        return transform.m02();
    }

    @Override
    public double m03() {
        return transform.m03();
    }

    @Override
    public double m10() {
        return transform.m10();
    }

    @Override
    public double m11() {
        return transform.m11();
    }

    @Override
    public double m12() {
        return transform.m12();
    }

    @Override
    public double m13() {
        return transform.m13();
    }

    @Override
    public double m20() {
        return transform.m20();
    }

    @Override
    public double m21() {
        return transform.m21();
    }

    @Override
    public double m22() {
        return transform.m22();
    }

    @Override
    public double m23() {
        return transform.m23();
    }

    @Override
    public double m30() {
        return 0;
    }

    @Override
    public double m31() {
        return 0;
    }

    @Override
    public double m32() {
        return 0;
    }

    @Override
    public double m33() {
        return 1;
    }

    @Override
    public double get(int row, int column) {
        return transform.get(row, column);
    }

    @Override
    public Vector3d getTranslationVector() {
        return transform.getTranslationVector();
    }

    @Override
    public InvertibleAffine3d getLinear() {
        return this;
    }

    @Override
    public Vector3d applyToPoint(Vector3d point) {
        return transform.applyToPoint(point);
    }

    @Override
    public Vector3d applyToVector(Vector3d vector) {
        return transform.applyToVector(vector);
    }

    @Override
    public AffineTransform3d compose(AffineTransform3d right) {
        Objects.requireNonNull(right, "Right transformation must not be null.");

        Affine3d composedTransform = transform.compose(right);

        if (!(right instanceof InvertibleAffineTransform3d invertible)) {
            return composedTransform;
        }

        Affine3d composedInverse = invertible.inverseAffine().compose(inverse);

        if (!Affine3d.isNumericallyStableInversePair(
                composedTransform,
                composedInverse
        )) {
            return composedTransform;
        }

        return new InvertibleAffine3d(
                composedTransform,
                composedInverse
        );
    }

    @Override
    public double determinant() {
        return transform.determinant();
    }

    @Override
    public boolean hasNumericalInverse() {
        return true;
    }

    @Override
    public boolean approximatelyEquals(AffineTransform3d other) {
        return transform.approximatelyEquals(other);
    }

    public Affine3d affine() {
        return transform;
    }

    public Affine3d inverseAffine() {
        return inverse;
    }

    public InvertibleAffine3d inverse() {
        return new InvertibleAffine3d(inverse, transform);
    }

    public Vector3d applyToNormal(Vector3d normal) {
        Objects.requireNonNull(normal, "Normal must not be null.");

        double x = normal.x();
        double y = normal.y();
        double z = normal.z();

        return new Vector3d(
                inverse.m00() * x + inverse.m10() * y + inverse.m20() * z,
                inverse.m01() * x + inverse.m11() * y + inverse.m21() * z,
                inverse.m02() * x + inverse.m12() * y + inverse.m22() * z
        );
    }

    public static InvertibleAffine3d I() {
        return new InvertibleAffine3d(Affine3d.I(), Affine3d.I());
    }

    public static InvertibleAffine3d translation(double x, double y, double z) {
        return new InvertibleAffine3d(Affine3d.translation(x, y, z), Affine3d.translation(-x, -y, -z));
    }

    public static InvertibleAffine3d translation(Vector3d translation) {
        Objects.requireNonNull(translation, "Translation must not be null");
        return translation(translation.x(), translation.y(), translation.z());
    }

    public static InvertibleAffine3d scale(double scale) {
        return scale(scale, scale, scale);
    }

    public static InvertibleAffine3d scale(
            double x,
            double y,
            double z
    ) {
        if (!Double.isFinite(x)
                || !Double.isFinite(y)
                || !Double.isFinite(z)) {
            throw new IllegalArgumentException(
                    "Scale factors must be finite."
            );
        }

        double absoluteX = Math.abs(x);
        double absoluteY = Math.abs(y);
        double absoluteZ = Math.abs(z);

        double maximum = Math.max(
                absoluteX,
                Math.max(absoluteY, absoluteZ)
        );

        double minimum = Math.min(
                absoluteX,
                Math.min(absoluteY, absoluteZ)
        );

        if (minimum == 0.0) {
            throw new IllegalArgumentException(
                    "Scale factors must be nonzero."
            );
        }

        double reciprocalCondition = minimum / maximum;

        if (!Double.isFinite(reciprocalCondition)
                || reciprocalCondition <= MIN_RECIPROCAL_CONDITION) {
            throw new IllegalArgumentException(
                    "Scaling has no numerically stable inverse."
            );
        }

        double inverseX = 1.0 / x;
        double inverseY = 1.0 / y;
        double inverseZ = 1.0 / z;

        if (!Double.isFinite(inverseX)
                || !Double.isFinite(inverseY)
                || !Double.isFinite(inverseZ)) {
            throw new IllegalArgumentException(
                    "Inverse scale factors are not finite."
            );
        }

        return new InvertibleAffine3d(
                Affine3d.scale(x, y, z),
                Affine3d.scale(
                        inverseX,
                        inverseY,
                        inverseZ
                )
        );
    }

    public static InvertibleAffine3d scale(Vector3d scale) {
        Objects.requireNonNull(scale, "Scale must not be null");
        return scale(scale.x(), scale.y(), scale.z());
    }

    public static InvertibleAffine3d rotationX(double angle) {
        return new InvertibleAffine3d(Affine3d.rotationX(angle), Affine3d.rotationX(-angle));
    }

    public static InvertibleAffine3d rotationY(double angle) {
        return new InvertibleAffine3d(Affine3d.rotationY(angle), Affine3d.rotationY(-angle));
    }

    public static InvertibleAffine3d rotationZ(double angle) {
        return new InvertibleAffine3d(Affine3d.rotationZ(angle), Affine3d.rotationZ(-angle));
    }




    @Override
    public final boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof AffineTransform3d other)) {
            return false;
        }

        return m00() == other.m00()
                && m01() == other.m01()
                && m02() == other.m02()
                && m03() == other.m03()
                && m10() == other.m10()
                && m11() == other.m11()
                && m12() == other.m12()
                && m13() == other.m13()
                && m20() == other.m20()
                && m21() == other.m21()
                && m22() == other.m22()
                && m23() == other.m23();
    }

    @Override
    public final int hashCode() {
        int result = Double.hashCode(m00());
        result = 31 * result + Double.hashCode(m01());
        result = 31 * result + Double.hashCode(m02());
        result = 31 * result + Double.hashCode(m03());
        result = 31 * result + Double.hashCode(m10());
        result = 31 * result + Double.hashCode(m11());
        result = 31 * result + Double.hashCode(m12());
        result = 31 * result + Double.hashCode(m13());
        result = 31 * result + Double.hashCode(m20());
        result = 31 * result + Double.hashCode(m21());
        result = 31 * result + Double.hashCode(m22());
        result = 31 * result + Double.hashCode(m23());
        return result;
    }

    @Override
    public String toString() {
        return "AffineTransform3d["
                + "m00=" + m00() + ", m01=" + m01()
                + ", m02=" + m02() + ", m03=" + m03()
                + ", m10=" + m10() + ", m11=" + m11()
                + ", m12=" + m12() + ", m13=" + m13()
                + ", m20=" + m20() + ", m21=" + m21()
                + ", m22=" + m22() + ", m23=" + m23()
                + ']';
    }

}