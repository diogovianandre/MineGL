package com.epirate163.minegl.api.composite;

import com.epirate163.minegl.api.color.RgbColor;
import com.epirate163.minegl.api.lighting.LightingSettings;
import com.epirate163.minegl.api.primitive.Parallelogram;
import com.epirate163.minegl.api.primitive.Primitive;
import com.epirate163.minegl.api.transform.Affine3d;
import com.epirate163.minegl.api.transform.AffineTransform3d;
import com.epirate163.minegl.api.transform.InvertibleAffine3d;

import java.util.Objects;

public class Parallelepiped extends Holder {

    private final Parallelogram[] parallelograms;

    public Parallelepiped() {
        parallelograms = new Parallelogram[]{
                new Parallelogram(),
                new Parallelogram(),
                new Parallelogram(),
                new Parallelogram(),
                new Parallelogram(),
                new Parallelogram()
        };
        setColor(RgbColor.WHITE);
        setOpacity(1.0);
        setTransform(InvertibleAffine3d.I());
    }

    public void setColor(RgbColor color) {
        Objects.requireNonNull(color, "Color must not be null");
        for (Parallelogram parallelogram : parallelograms) {
            parallelogram.setColor(color);
        }
    }

    public void setOpacity(double opacity) {
        if (!Double.isFinite(opacity) || opacity < 0 || opacity > 1) {
            throw new IllegalArgumentException("Opacity must be a finite number between 0 and 1.");
        }
    }

    public void setTransform(AffineTransform3d transform) {
        Objects.requireNonNull(transform, "Transform must not be null.");

        // z = 0, outward normal -Z
        Affine3d transform0 = new Affine3d(
                0, 1,  0, 0,
                1, 0,  0, 0,
                0, 0, -1, 0
        );

        // x = 0, outward normal -X
        Affine3d transform1 = new Affine3d(
                0, 0, -1, 0,
                0, 1,  0, 0,
                1, 0,  0, 0
        );

        // y = 0, outward normal -Y
        Affine3d transform2 = new Affine3d(
                1, 0,  0, 0,
                0, 0, -1, 0,
                0, 1,  0, 0
        );

        // z = 1, outward normal +Z
        Affine3d transform3 = new Affine3d(
                1, 0, 0, 0,
                0, 1, 0, 0,
                0, 0, 1, 1
        );

        // x = 1, outward normal +X
        Affine3d transform4 = new Affine3d(
                0, 0, 1, 1,
                1, 0, 0, 0,
                0, 1, 0, 0
        );

        // y = 1, outward normal +Y
        Affine3d transform5 = new Affine3d(
                0, 1, 0, 0,
                0, 0, 1, 1,
                1, 0, 0, 0
        );

        parallelograms[0].setTransform(transform.compose(transform0));
        parallelograms[1].setTransform(transform.compose(transform1));
        parallelograms[2].setTransform(transform.compose(transform2));
        parallelograms[3].setTransform(transform.compose(transform3));
        parallelograms[4].setTransform(transform.compose(transform4));
        parallelograms[5].setTransform(transform.compose(transform5));
    }

    public void setLightingSettings(LightingSettings lightingSettings) {
        for (Parallelogram parallelogram : parallelograms) {
            parallelogram.setLightingSettings(lightingSettings);
        }
    }

    @Override
    public Primitive[] getPrimitives() {
        return parallelograms.clone();
    }
}
