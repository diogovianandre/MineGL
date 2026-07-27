package com.epirate163.minegl.api.lighting;

import com.epirate163.minegl.api.transform.Vector3d;

import java.util.Objects;

public final class Lighting {

    private Lighting() {}

    public static double brightness(
            Vector3d normal,
            LightingSettings lighting
    ) {
        Objects.requireNonNull(normal, "Normal must not be null.");
        Objects.requireNonNull(lighting, "Lighting must not be null.");

        if (normal.isZero()) {
            throw new IllegalArgumentException("Normal must not be zero.");
        }

        Vector3d unitNormal = normal.normalize();

        double diffuseFactor = Math.max(0.0, -unitNormal.dot(lighting.direction()));

        return lighting.ambientIntensity() + lighting.diffuseIntensity() * diffuseFactor;
    }
}
