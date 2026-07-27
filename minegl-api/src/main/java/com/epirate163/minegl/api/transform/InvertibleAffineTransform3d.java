package com.epirate163.minegl.api.transform;

public interface InvertibleAffineTransform3d {
    Affine3d affine();

    Affine3d inverseAffine();

    InvertibleAffineTransform3d inverse();

    Vector3d applyToNormal(Vector3d normal);
}
