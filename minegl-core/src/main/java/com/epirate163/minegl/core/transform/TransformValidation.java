package com.epirate163.minegl.core.transform;

import org.joml.Matrix4fc;
import org.joml.Quaternionfc;
import org.joml.Vector3fc;

import java.util.Objects;

public final class TransformValidation {

    private TransformValidation() {}

    public static void requireFinite(Matrix4fc matrix) {
        Objects.requireNonNull(matrix, "Matrix must not be null.");

        if (!matrix.isFinite()) {
            throw new IllegalArgumentException("Matrix must be finite.");
        }
    }

    public static void requireAffine(Matrix4fc matrix) {
        requireFinite(matrix);

        if (!matrix.isAffine()) {
            throw new IllegalArgumentException("Matrix must be affine.");
        }
    }

    public static void requireInvertible(Matrix4fc matrix) {
        float determinant = matrix.determinant();

        // TODO: Introduce tolerances for near-singular matrices.
        if (!Float.isFinite(determinant) || determinant == 0.0f) {
            throw new IllegalArgumentException("Matrix must be invertible.");
        }
    }

    public static void requireValidTransform(Matrix4fc matrix) {
        requireAffine(matrix);

        float determinant = matrix.determinantAffine();

        // TODO: Introduce tolerances for near-singular matrices.
        if (!Float.isFinite(determinant) || determinant == 0.0f) {
            throw new IllegalArgumentException("Matrix must be invertible.");
        }
    }

    public static void requireFinite(Vector3fc vector, String name) {
        Objects.requireNonNull(vector, name + " must not be null.");

        if (!vector.isFinite()) {
            throw new IllegalArgumentException(name + " must be finite.");
        }
    }

    public static void requireFinite(Quaternionfc quaternion, String name) {
        Objects.requireNonNull(quaternion, name + " must not be null.");

        if (!quaternion.isFinite()) {
            throw new IllegalArgumentException(name + " must be finite.");
        }
    }

    public static void requireValidScale(Vector3fc factors) {
        requireFinite(factors, "Scale factors");

        if (factors.x() == 0.0f
                || factors.y() == 0.0f
                || factors.z() == 0.0f) {
            throw new IllegalArgumentException(
                    "Scale factors must be non-zero."
            );
        }
    }
}