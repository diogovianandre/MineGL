package com.epirate163.minegl.api.primitive;

import com.epirate163.minegl.api.color.RgbColor;
import com.epirate163.minegl.api.lighting.Lighting;
import com.epirate163.minegl.api.lighting.LightingSettings;
import com.epirate163.minegl.api.transform.Affine3d;
import com.epirate163.minegl.api.transform.AffineTransform3d;
import com.epirate163.minegl.api.transform.InvertibleAffine3d;
import com.epirate163.minegl.api.transform.Vector3d;

import java.util.Objects;

public class Parallelogram extends Primitive {
    private RgbColor color = RgbColor.WHITE;
    private AffineTransform3d transform = InvertibleAffine3d.I();
    private LightingSettings lightingSettings = null;
    private Vector3d cachedUnnormalizedNormal;
    private boolean hasComputedNormal = false;
    private double opacity = 1.0;


    public RgbColor getColor() {
        return color;
    }

    public RgbColor getTrueColor() {

        // TODO: substitute by a better method
        if (lightingSettings == null) {
            return color;
        }

        if (!hasComputedNormal) {
            computeNormal();
        }
        if (cachedUnnormalizedNormal.isZero()) {
            return color;
        }
        return color.multiply(Lighting.brightness(cachedUnnormalizedNormal, lightingSettings));
    }

    public void setColor(RgbColor color) {
        Objects.requireNonNull(color, "Color must not be null");
        this.color = color;
    }

    public AffineTransform3d getTransform() {
        return transform;
    }


    public void setTransform(AffineTransform3d transform) {
        Objects.requireNonNull(transform, "Transform must not be null.");
        hasComputedNormal = false;
        this.transform = transform;
    }

    public void setVertices(Vector3d p0, Vector3d p1, Vector3d p2) {
        Vector3d v1 = p1.subtract(p0);
        Vector3d v2 = p2.subtract(p0);
        Vector3d normal = v1.cross(v2);
        transform = new Affine3d(
                v1.x(), v2.x(), normal.x(), p0.x(),
                v1.y(), v2.y(), normal.y(), p0.y(),
                v1.z(), v2.z(), normal.z(), p0.z()
        );
        hasComputedNormal = true;
        cachedUnnormalizedNormal = normal;
    }

    public LightingSettings getLightingSettings() {
        return lightingSettings;
    }

    public void setLightingSettings(LightingSettings settings) {
        this.lightingSettings = settings;
    }

    private void computeNormal() {
        Objects.requireNonNull(transform, "Transform must not be null when computing normal.");
        Vector3d v1 = new Vector3d(transform.m00(), transform.m10(), transform.m20());
        Vector3d v2 = new Vector3d(transform.m01(), transform.m11(), transform.m21());
        cachedUnnormalizedNormal = v1.cross(v2);
        hasComputedNormal = true;
    }

    public double getOpacity() {
        return opacity;
    }

    public void setOpacity(double opacity) {
        if (!Double.isFinite(opacity) || opacity < 0.0 || opacity > 1.0) {
            throw new IllegalArgumentException("Opacity must be a finite number between 0 and 1");
        }
        this.opacity = opacity;
    }
}
