package com.epirate163.minegl.api.composite;

import com.epirate163.minegl.api.color.RgbColor;
import com.epirate163.minegl.api.lighting.LightingSettings;
import com.epirate163.minegl.api.primitive.Parallelogram;
import com.epirate163.minegl.api.primitive.Primitive;
import com.epirate163.minegl.api.transform.Affine3d;
import com.epirate163.minegl.api.transform.Vector3d;

import java.util.Objects;

/* IF TRIANGLE MODIFIED PLEASE CHECK BASELESS PYRAMID, YOU KNOW */

public class Triangle extends Holder {
    private final Parallelogram[] parallelograms;

    public Triangle() {
        this.parallelograms = new Parallelogram[] {
                new Parallelogram(),
                new Parallelogram(),
                new Parallelogram()
        };
        setColor(RgbColor.WHITE);
        setLightingSettings(null);
        setVertices(Vector3d.ZERO, Vector3d.E_X, Vector3d.E_Y);
    }

    public void setColor(RgbColor color) {
        Objects.requireNonNull(color, "Color must not be null");
        for (Parallelogram parallelogram : parallelograms) {
            parallelogram.setColor(color);
        }
    }

    public void setLightingSettings(LightingSettings settings) {
        for (Parallelogram parallelogram : parallelograms) {
            parallelogram.setLightingSettings(settings);
        }
    }

    public void setVertices(Vector3d p0, Vector3d p1, Vector3d p2) {
        Vector3d v1 = p1.subtract(p0);
        Vector3d v2 = p2.subtract(p0);
        Vector3d normal = v1.cross(v2);
        Affine3d mainTransform = new Affine3d(
                v1.x(), v2.x(), normal.x(), p0.x(),
                v1.y(), v2.y(), normal.y(), p0.y(),
                v1.z(), v2.z(), normal.z(), p0.z()
                );
        Affine3d transform0 = new Affine3d(
                0.5, 0.0, 0.0, 0.0,
                -0.5, 0.5, 0.0, 0.5,
                0.0, 0.0, 1.0, 0.0
        );
        Affine3d transform1 = new Affine3d(
                0.5, 0.0, 0.0, 0.0,
                0.0, 0.5, 0.0, 0.0,
                0.0, 0.0, 1.0, 0.0
        );
        Affine3d transform2 = new Affine3d(
                0.5, -0.5, 0.0, 0.5,
                0.0, 0.5, 0.0, 0.0,
                0.0, 0.0, 1.0, 0.0
        );
        parallelograms[0].setTransform(mainTransform.compose(transform0));
        parallelograms[1].setTransform(mainTransform.compose(transform1));
        parallelograms[2].setTransform(mainTransform.compose(transform2));
    }

    @Override
    public Primitive[] getPrimitives() {
        return parallelograms.clone();
    }

}
