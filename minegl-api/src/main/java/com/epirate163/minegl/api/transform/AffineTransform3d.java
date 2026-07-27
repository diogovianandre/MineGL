package com.epirate163.minegl.api.transform;

public interface AffineTransform3d {

    double DEFAULT_TOLERANCE = 1.0e-12;
    double MIN_RECIPROCAL_CONDITION = 1.0e-12;

    double m00();
    double m01();
    double m02();
    double m03();

    double m10();
    double m11();
    double m12();
    double m13();

    double m20();
    double m21();
    double m22();
    double m23();

    double m30();
    double m31();
    double m32();
    double m33();

    double get(int row, int column);

    Vector3d getTranslationVector();
    AffineTransform3d getLinear();

    Vector3d applyToPoint(Vector3d point);
    Vector3d applyToVector(Vector3d vector);

    AffineTransform3d compose(AffineTransform3d right);

    double determinant();

    boolean hasNumericalInverse();

    boolean approximatelyEquals(AffineTransform3d other);


    boolean equals(Object object);

    int hashCode();

    String toString();

}
