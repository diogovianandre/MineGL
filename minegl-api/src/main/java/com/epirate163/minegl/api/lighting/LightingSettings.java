package com.epirate163.minegl.api.lighting;

import com.epirate163.minegl.api.transform.Vector3d;

import java.util.Objects;

public record LightingSettings(
        Vector3d direction,
        float ambientIntensity,
        float diffuseIntensity
) {

    public LightingSettings {
        Objects.requireNonNull(direction, "Direction must not be null.");
        
        if (direction.isZero()) {
            throw new IllegalArgumentException("Direction must not be zero.");
        }

        if (!Float.isFinite(ambientIntensity) || ambientIntensity < 0.0f) {
            throw new IllegalArgumentException("Ambient intensity must be finite and non-negative.");
        }

        if (!Float.isFinite(diffuseIntensity) || diffuseIntensity < 0.0f) {
            throw new IllegalArgumentException("Diffuse intensity must be finite and non-negative.");
        }

        direction = direction.normalize();
    }

    public static LightingSettings defaults() {
        return new LightingSettings(
                new Vector3d(0,-1,0),
                0.2f,
                0.8f
        );
    }
}