package com.epirate163.minegl.api.composite;

import com.epirate163.minegl.api.color.RgbColor;
import com.epirate163.minegl.api.lighting.LightingSettings;
import com.epirate163.minegl.api.primitive.Primitive;
import com.epirate163.minegl.api.transform.Vector3d;

import java.util.Objects;

public class Arrow extends Holder {

    private final int n;

    private double baseRadius = 0.0625;
    private double tipLength = 0.25;
    private double tipRadius = 0.125;

    private Vector3d vector = Vector3d.E_X;
    private Vector3d origin = Vector3d.ZERO;
    private Vector3d revolvingVector = Vector3d.E_Y;


    private Pyramid tip;
    private CaplessPrism body;
    private BaselessPyramid base;

    public Arrow(int n) {
        this.n = n;
        tip = new Pyramid(n);
        body = new CaplessPrism(n);
        base = new BaselessPyramid(n);
    }

    public void setDimensions(
            double baseRadius, double tipLength, double tipRadius
    ) {
        if (!Double.isFinite(baseRadius)) {
            throw new IllegalArgumentException("baseRadius must be finite.");
        }
        if (!Double.isFinite(tipLength)) {
            throw new IllegalArgumentException("tipLength must be finite.");
        }
        if (!Double.isFinite(tipRadius)) {
            throw new IllegalArgumentException("tipRadius must be finite.");
        }
        if (tipLength <= 0 || tipLength >= vector.length()) {
            throw new IllegalArgumentException(
                    "This condition should be true: 0 < tipLength < arrow length"
            );
        }
        if (baseRadius <= 0 || tipRadius <= 0 || baseRadius >= tipRadius) {
            throw new IllegalArgumentException(
                    "This condition should be true: 0 < baseRadius < tipRadius"
            );
        }
        this.baseRadius = baseRadius;
        this.tipLength = tipLength;
        this.tipRadius = tipRadius;
    }

    public void setOrientation(Vector3d vector, Vector3d revolvingVector) {
        Objects.requireNonNull(vector, "Vector must not be null.");
        Objects.requireNonNull(revolvingVector, "Revolving vector must not be null.");
        this.vector = vector;
        this.revolvingVector = revolvingVector;
    }

    public void setOrigin(Vector3d origin) {
        Objects.requireNonNull(origin, "Origin must not be null.");
        this.origin = origin;
    }

    public void setColor(RgbColor color) {
        tip.setColor(color);
        body.setColor(color);
        base.setColor(color);
    }

    public void setLightingSettings(LightingSettings settings) {
        tip.setLightingSettings(settings);
        body.setLightingSettings(settings);
        base.setLightingSettings(settings);
    }


    private void updateComposites() {
        double fullLength = vector.length();

        tip.setRadius(tipRadius);
        body.setRadius(baseRadius);
        base.setRadius(baseRadius);

        tip.setHeight(tipLength);
        body.setHeight(fullLength - tipLength);
        base.setHeight(0);

        tip.setOrientation(vector, revolvingVector);
        body.setOrientation(vector, revolvingVector);
        base.setOrientation(vector.multiply(-1), revolvingVector);

        tip.setBaseCenter(origin.add(vector.multiply(1 - tipLength/fullLength)));
        body.setBaseCenter(origin);
        base.setBaseCenter(origin);
    }

    @Override
    public Primitive[] getPrimitives() {
        updateComposites();
        Primitive[] tipPrimitives = tip.getPrimitives();
        Primitive[] bodyPrimitives = body.getPrimitives();
        Primitive[] basePrimitives = base.getPrimitives();

        Primitive[] primitives = new Primitive[10 * n];

        for (int i = 0; i < 6 * n; i++) {
            primitives[i] = tipPrimitives[i];
        }
        for (int i = 0; i < n; i++) {
            primitives[i + 6 * n] = bodyPrimitives[i];
        }
        for (int i = 0; i < 3 * n; i++) {
            primitives[i + 7 * n] = basePrimitives[i];
        }

        return primitives;
    }
}
