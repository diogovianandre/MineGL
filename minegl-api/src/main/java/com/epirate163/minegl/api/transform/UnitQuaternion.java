package com.epirate163.minegl.api.transform;

import java.util.Objects;

public final class UnitQuaternion implements AffineTransform3d, InvertibleAffineTransform3d {

    public static final UnitQuaternion IDENTITY = new UnitQuaternion(1.0, 0.0, 0.0, 0.0);


    private InvertibleAffine3d cachedTransform;
    private final double a;
    private final double b;
    private final double c;
    private final double d;

    private UnitQuaternion(
            double a,
            double b,
            double c,
            double d
    ) {
        requireFinite(a, b, c, d);

        double norm = Math.hypot(
                Math.hypot(a, b),
                Math.hypot(c, d)
        );

        if (norm == 0.0 || !Double.isFinite(norm)) {
            throw new IllegalArgumentException(
                    "Quaternion must have finite nonzero norm."
            );
        }

        this.a = normalizeZero(a / norm);
        this.b = normalizeZero(b / norm);
        this.c = normalizeZero(c / norm);
        this.d = normalizeZero(d / norm);
    }

    public UnitQuaternion(double angle, Vector3d axis) {

        Objects.requireNonNull(axis, "Axis must not be null.");

        if (!Double.isFinite(angle)) {
            throw new IllegalArgumentException("Angle must be finite.");
        }

        Vector3d unitAxis = axis.normalize();
        double halfAngle = angle * 0.5;
        double sine = Math.sin(halfAngle);

        this(
                Math.cos(halfAngle),
                unitAxis.x() * sine,
                unitAxis.y() * sine,
                unitAxis.z() * sine
        );
    }

    @Override
    public Affine3d affine() {
        cacheTransform();
        return cachedTransform.affine();
    }

    @Override
    public Affine3d inverseAffine() {
        cacheTransform();
        return cachedTransform.inverseAffine();
    }

    public UnitQuaternion inverse() {
        UnitQuaternion inverse = new UnitQuaternion(a, -b, -c, -d);
        if (cachedTransform == null) {
            return inverse;
        }
        inverse.cachedTransform = cachedTransform.inverse();
        return inverse;
    }

    private void cacheTransform() {
        if (cachedTransform != null) {
            return;
        }

        double m00 = 1.0 - 2.0 * (c * c + d * d);
        double m01 = 2.0 * (b * c - a * d);
        double m02 = 2.0 * (b * d + a * c);

        double m10 = 2.0 * (b * c + a * d);
        double m11 = 1.0 - 2.0 * (b * b + d * d);
        double m12 = 2.0 * (c * d - a * b);

        double m20 = 2.0 * (b * d - a * c);
        double m21 = 2.0 * (c * d + a * b);
        double m22 = 1.0 - 2.0 * (b * b + c * c);

        Affine3d transform = new Affine3d(
                m00, m01, m02, 0.0,
                m10, m11, m12, 0.0,
                m20, m21, m22, 0.0
        );

        Affine3d inverse = new Affine3d(
                m00, m10, m20, 0.0,
                m01, m11, m21, 0.0,
                m02, m12, m22, 0.0
        );

        cachedTransform = new InvertibleAffine3d(transform, inverse);
    }





    @Override
    public double m00() {
        cacheTransform();
        return cachedTransform.m00();
    }

    @Override
    public double m01() {
        cacheTransform();
        return cachedTransform.m01();
    }

    @Override
    public double m02() {
        cacheTransform();
        return cachedTransform.m02();
    }

    @Override
    public double m03() {
        return 0;
    }

    @Override
    public double m10() {
        cacheTransform();
        return cachedTransform.m10();
    }

    @Override
    public double m11() {
        cacheTransform();
        return cachedTransform.m11();
    }

    @Override
    public double m12() {
        cacheTransform();
        return cachedTransform.m12();
    }

    @Override
    public double m13() {
        return 0;
    }

    @Override
    public double m20() {
        cacheTransform();
        return cachedTransform.m20();
    }

    @Override
    public double m21() {
        cacheTransform();
        return cachedTransform.m21();
    }

    @Override
    public double m22() {
        cacheTransform();
        return cachedTransform.m22();
    }

    @Override
    public double m23() {
        return 0;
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
        cacheTransform();
        return cachedTransform.get(row, column);
    }

    @Override
    public Vector3d getTranslationVector() {
        return Vector3d.ZERO;
    }

    @Override
    public InvertibleAffine3d getLinear() {
        cacheTransform();
        return cachedTransform.getLinear();
    }

    @Override
    public Vector3d applyToVector(Vector3d vector) {
        Objects.requireNonNull(vector, "Vector must not be null.");

        Vector3d quaternionVector = new Vector3d(b, c, d);

        Vector3d firstCross = quaternionVector.cross(vector);

        Vector3d secondCross = quaternionVector.cross(firstCross);

        return vector.add(firstCross.multiply(2.0 * a)).add(secondCross.multiply(2.0));
    }

    @Override
    public Vector3d applyToPoint(Vector3d point) {
        return applyToVector(point);
    }

    @Override
    public Vector3d applyToNormal(Vector3d normal) {
        return applyToVector(normal);
    }


    @Override
    public AffineTransform3d compose(AffineTransform3d right) {
        Objects.requireNonNull(right, "Right transformation must not be null.");
        if (right instanceof UnitQuaternion q) {
            return new UnitQuaternion(
                    a*q.a - b*q.b - c*q.c - d*q.d,
                    a*q.b + b*q.a + c*q.d - d*q.c,
                    a*q.c - b*q.d + c*q.a + d*q.b,
                    a*q.d + b*q.c - c*q.b + d*q.a
            );
        }
        cacheTransform();
        return cachedTransform.compose(right);
    }

    @Override
    public double determinant() {
        return 1;
    }

    @Override
    public boolean hasNumericalInverse() {
        return true;
    }

    private boolean componentsApproximatelyEqual(
            UnitQuaternion other,
            double sign
    ) {
        return Math.abs(a - sign * other.a)
                <= DEFAULT_TOLERANCE
                && Math.abs(b - sign * other.b)
                <= DEFAULT_TOLERANCE
                && Math.abs(c - sign * other.c)
                <= DEFAULT_TOLERANCE
                && Math.abs(d - sign * other.d)
                <= DEFAULT_TOLERANCE;
    }

    @Override
    public boolean approximatelyEquals(
            AffineTransform3d other
    ) {
        Objects.requireNonNull(other, "Other transformation must not be null.");

        if (other instanceof UnitQuaternion quaternion) {
            return componentsApproximatelyEqual(quaternion, 1.0)
                    || componentsApproximatelyEqual(quaternion, -1.0);
        }

        cacheTransform();
        return cachedTransform.approximatelyEquals(other);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof  AffineTransform3d other)) {
            return false;
        }

        if (object instanceof UnitQuaternion q) {
            return a == q.a && b == q.b && c == q.c && d == q.d;
        }

        cacheTransform();
        return cachedTransform.equals(other);
    }

    @Override
    public int hashCode() {
        int result = Double.hashCode(a);
        result = 31 * result + Double.hashCode(b);
        result = 31 * result + Double.hashCode(c);
        result = 31 * result + Double.hashCode(d);
        return result;
    }

    @Override
    public String toString() {
        return "UnitQuaternion[a=" + a + ", b=" + b + ", c=" + c + ", d=" + d + "]";
    }





    private static double normalizeZero(double value) {
        return value == 0.0 ? 0.0 : value;
    }


    private static void requireFinite(double... values) {
        if (!allFinite(values)) {
            throw new IllegalArgumentException("Quaternion components must be finite.");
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
