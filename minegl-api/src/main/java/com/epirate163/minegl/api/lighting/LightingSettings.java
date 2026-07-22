package com.epirate163.minegl.api.lighting;

import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.Objects;

public record LightingSettings(
        float directionX,
        float directionY,
        float directionZ,
        float ambientIntensity,
        float diffuseIntensity
) {
    //TODO: Introduce tolerances

    public LightingSettings {
        if (!Float.isFinite(directionX)
                || !Float.isFinite(directionY)
                || !Float.isFinite(directionZ)) {
            throw new IllegalArgumentException(
                    "Direction must have finite components."
            );
        }

        float lengthSquared =
                directionX * directionX
                        + directionY * directionY
                        + directionZ * directionZ;

        if (!Float.isFinite(lengthSquared) || lengthSquared == 0.0f) {
            throw new IllegalArgumentException(
                    "Direction must not be zero."
            );
        }

        if (!Float.isFinite(ambientIntensity) || ambientIntensity < 0.0f) {
            throw new IllegalArgumentException(
                    "Ambient intensity must be finite and non-negative."
            );
        }

        if (!Float.isFinite(diffuseIntensity) || diffuseIntensity < 0.0f) {
            throw new IllegalArgumentException(
                    "Diffuse intensity must be finite and non-negative."
            );
        }

        float inverseLength = 1.0f / (float) Math.sqrt(lengthSquared);

        directionX *= inverseLength;
        directionY *= inverseLength;
        directionZ *= inverseLength;
    }

    public LightingSettings(
            Vector3fc direction,
            float ambientIntensity,
            float diffuseIntensity
    ) {
        Objects.requireNonNull(direction, "Direction must not be null.");
        this(
                direction.x(),
                direction.y(),
                direction.z(),
                ambientIntensity,
                diffuseIntensity
        );
    }

    public static LightingSettings defaults() {
        return new LightingSettings(
                0.0f,
                -1.0f,
                0.0f,
                0.2f,
                0.8f
        );
    }

    public Vector3f getDirection(Vector3f destination) {
        Objects.requireNonNull(destination, "Destination vector must not be null.");
        return destination.set(directionX, directionY, directionZ);
    }
}