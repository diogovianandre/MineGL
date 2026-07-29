package com.epirate163.minegl.api.composite;

import com.epirate163.minegl.api.color.RgbColor;
import com.epirate163.minegl.api.lighting.LightingSettings;
import com.epirate163.minegl.api.primitive.Primitive;
import com.epirate163.minegl.api.transform.Vector3d;

import java.util.Objects;

public class Pyramid extends Holder {
    private final int n;
    private BaselessPyramid pyramid;
    private BaselessPyramid base;

    public Pyramid(int n) {
        if (n < 3 || n > 64) {
            throw new IllegalArgumentException("Pyramid must have between 3 and 64 sides");
        }
        this.n = n;
        pyramid = new BaselessPyramid(n);
        base = new BaselessPyramid(n);

        setHeight(1.0);
        base.setHeight(0.0);
        setRadius(1.0);
        setOrientation(Vector3d.E_X, Vector3d.E_Y);
        setBaseCenter(Vector3d.ZERO);
        setColor(RgbColor.WHITE);
        setLightingSettings(null);
    }

    public void setHeight(double height) {
        pyramid.setHeight(height);
    }

    public void setRadius(double radius) {
        pyramid.setRadius(radius);
        base.setRadius(radius);
    }


    /**
     * Sets the starting vector and normal from the basis to the tip.
     * The input vector will be orthogonalized against the normal with the
     * Gram-Schmidt process, and will serve as a starting point for the base polygon.
     * */
    public void setOrientation(Vector3d normal, Vector3d startingVector) {
        pyramid.setOrientation(normal, startingVector);
        base.setOrientation(normal.multiply(-1), startingVector);
    }

    public void setBaseCenter(Vector3d center) {
        pyramid.setBaseCenter(center);
        base.setBaseCenter(center);
    }

    public void setColor(RgbColor color) {
        pyramid.setColor(color);
        base.setColor(color);
    }

    public void setLightingSettings(LightingSettings settings) {
        pyramid.setLightingSettings(settings);
        base.setLightingSettings(settings);
    }

    @Override
    public Primitive[] getPrimitives() {
        Primitive[] primitives = new Primitive[6 * n];
        Primitive[] pyramidPrimitives = pyramid.getPrimitives();
        Primitive[] basePrimitives = base.getPrimitives();

        for (int i = 0; i < 3 * n; i++) {
            primitives[i] = pyramidPrimitives[i];
            primitives[i + 3 * n] = basePrimitives[i];
        }

        return primitives;
    }
}
