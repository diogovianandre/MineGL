package com.epirate163.minegl.api.composite;

import com.epirate163.minegl.api.color.RgbColor;
import com.epirate163.minegl.api.lighting.LightingSettings;
import com.epirate163.minegl.api.primitive.Parallelogram;
import com.epirate163.minegl.api.primitive.Primitive;
import com.epirate163.minegl.api.transform.UnitQuaternion;
import com.epirate163.minegl.api.transform.Vector3d;

import java.util.Objects;

public class CaplessPrism extends Holder {
    public final static double MINIMAL_RADIUS = 0.05;

    private final int n;
    private double radius = 1.0;
    private double height = 1.0;
    private Vector3d normal = Vector3d.E_X;
    private Vector3d baseCenter = Vector3d.ZERO;
    private Vector3d startingVector = Vector3d.E_Y;
    private final Parallelogram[] parallelograms;


    public CaplessPrism(int n) {
        if (n < 3 || n > 64) {
            throw new IllegalArgumentException("Pyramid must have between 3 and 64 sides");
        }
        parallelograms = new Parallelogram[n];
        for (int i = 0; i < n; i++) {
            parallelograms[i] = new Parallelogram();
        }
        this.n = n;
        setColor(RgbColor.WHITE);
        setLightingSettings(null);
    }

    public void setHeight(double height) {
        if (!Double.isFinite(height)) {
            throw new IllegalArgumentException("Height must be a finite number.");
        }
        this.height = height;
    }

    public void setRadius(double radius) {
        if (!Double.isFinite(radius) || radius < MINIMAL_RADIUS) {
            throw new IllegalArgumentException("Radius must be a finite number >= minimal radius.");
        }
        this.radius = radius;
    }


    /**
     * Sets the starting vector and normal from the basis to the tip.
     * The input vector will be orthogonalized against the normal with the
     * Gram-Schmidt process, and will serve as a starting point for the base polygon.
     * */
    public void setOrientation(Vector3d normal, Vector3d startingVector) {
        Objects.requireNonNull(normal, "Normal must not be null.");
        Objects.requireNonNull(startingVector, "Starting vector must not be null.");

        if (normal.isZero()) {
            throw new IllegalArgumentException("Normal must not be zero.");
        }

        if (startingVector.isZero()) {
            throw new IllegalArgumentException("Starting vector must not be zero.");
        }

        Vector3d normalizedNormal = normal.normalize();

        Vector3d orthogonalComponent = startingVector.subtract(
                startingVector.projectOnto(normalizedNormal)
        );

        if (orthogonalComponent.isZero()) {
            throw new IllegalArgumentException(
                    "Starting vector must not be parallel to the normal."
            );
        }

        Vector3d normalizedStartingVector = orthogonalComponent.normalize();

        // Commit only after all calculations and validation succeed.
        this.normal = normalizedNormal;
        this.startingVector = normalizedStartingVector;

        updateParallelogramVectors();
    }



    public void setBaseCenter(Vector3d center) {
        Objects.requireNonNull(center, "Input vector must not be null.");
        baseCenter = center;
    }

    private Vector3d[] getBaseVectors() {
        Vector3d[] baseVectors = new Vector3d[n];

        for (int i = 0; i < n; i++) {
            double angle = 2.0 * Math.PI * i / n;
            UnitQuaternion rotation = new UnitQuaternion(angle, normal);

            baseVectors[i] = rotation
                    .applyToVector(startingVector)
                    .normalize()
                    .multiply(radius);
        }

        return baseVectors;
    }

    public void setColor(RgbColor color) {
        Objects.requireNonNull(color, "Color must not be null.");
        for (Parallelogram parallelogram : parallelograms) {
            parallelogram.setColor(color);
        }
    }

    public void setLightingSettings(LightingSettings settings) {
        for (Parallelogram parallelogram : parallelograms) {
            parallelogram.setLightingSettings(settings);
        }
    }

    private void updateParallelogramVectors() {
        Vector3d[] baseVectors = getBaseVectors();
        for (int i = 0; i < n - 1; i++) {
            parallelograms[i].setVertices(baseVectors[i].add(baseCenter),
                    baseVectors[i + 1].add(baseCenter),
                    baseVectors[i].add(baseCenter).add(normal.multiply(height))
            );
        }
        parallelograms[n - 1].setVertices(baseVectors[n - 1].add(baseCenter),
                baseVectors[0].add(baseCenter),
                baseVectors[n - 1].add(baseCenter).add(normal.multiply(height))
        );
    }

    @Override
    public Primitive[] getPrimitives() {
        updateParallelogramVectors();
        return parallelograms.clone();
    }
}
