package com.epirate163.minegl.core.transform;

import org.joml.*;

import java.util.Objects;

public final class MatrixMath {

    private MatrixMath() {
    }

    public static Matrix4f child(
            Matrix4fc parent,
            Matrix4fc local,
            Matrix4f destination
    ) {
        Objects.requireNonNull(parent, "Parent world matrix must not be null.");
        Objects.requireNonNull(local, "Local matrix must not be null.");
        Objects.requireNonNull(destination, "Destination matrix must not be null.");

        return parent.mul(local, destination);
    }

    public static Matrix4f local(
            Matrix4fc parent,
            Matrix4fc child,
            Matrix4f destination
    ) {
        Objects.requireNonNull(destination, "Destination matrix must not be null.");

        TransformValidation.requireInvertibleAffine(parent);

        Matrix4f parentInverse = new Matrix4f();
        parent.invertAffine(parentInverse);

        return parentInverse.mul(child, destination);
    }

    public static Vector3f transformPosition(
            Matrix4fc matrix,
            Vector3fc position,
            Vector3f destination
    ) {
        Objects.requireNonNull(matrix, "Matrix must not be null.");
        Objects.requireNonNull(position, "Position must not be null.");
        Objects.requireNonNull(destination, "Destination vector must not be null.");

        return position.mulPosition(matrix, destination);
    }

    public static Vector3f transformDirection(
            Matrix4fc matrix,
            Vector3fc direction,
            Vector3f destination
    ) {
        Objects.requireNonNull(matrix, "Matrix must not be null.");
        Objects.requireNonNull(direction, "Direction must not be null.");
        Objects.requireNonNull(destination, "Destination vector must not be null.");

        return direction.mulDirection(matrix, destination);
    }

    public static Vector3f transformNormal(
            Matrix4fc matrix,
            Vector3fc normal,
            Vector3f destination
    ) {
        Objects.requireNonNull(matrix, "Matrix must not be null.");
        Objects.requireNonNull(normal, "Normal must not be null.");
        Objects.requireNonNull(destination, "Destination vector must not be null.");

        Matrix3f normalMatrix = new Matrix3f();

        matrix.normal(normalMatrix);

        return normal.mul(normalMatrix, destination).normalize();
    }
}