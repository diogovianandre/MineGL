package com.epirate163.minegl.core.transform;

import org.joml.*;

import java.util.Objects;

public final class TransformMath {

    private TransformMath() {}

    public static Matrix4f childTransform(
            Matrix4fc parentTransform,
            Matrix4fc localTransform,
            Matrix4f destination
    ) {
        Objects.requireNonNull(parentTransform, "Parent world matrix must not be null.");
        Objects.requireNonNull(localTransform, "Local matrix must not be null.");
        Objects.requireNonNull(destination, "Destination matrix must not be null.");

        return parentTransform.mul(localTransform, destination);
    }

    public static Matrix4f localTransform(
            Matrix4fc parentTransform,
            Matrix4fc childTransform,
            Matrix4f destination
    ) {
        Objects.requireNonNull(destination, "Destination matrix must not be null.");

        TransformValidation.requireValidTransform(parentTransform);

        Matrix4f parentInverse = new Matrix4f();
        parentTransform.invertAffine(parentInverse);

        return parentInverse.mul(childTransform, destination);
    }

    public static Vector3f transformPosition(
            Matrix4fc transform,
            Vector3fc position,
            Vector3f destination
    ) {
        Objects.requireNonNull(transform, "Matrix must not be null.");
        Objects.requireNonNull(position, "Position must not be null.");
        Objects.requireNonNull(destination, "Destination vector must not be null.");

        return position.mulPosition(transform, destination);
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