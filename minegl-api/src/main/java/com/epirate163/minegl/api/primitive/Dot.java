package com.epirate163.minegl.api.primitive;

import com.epirate163.minegl.api.color.RgbColor;
import com.epirate163.minegl.api.transform.Vector3d;

import java.util.Objects;

public class Dot extends Primitive {
    public final static double MINIMUM_DOT_SIZE = 0.01;

    private RgbColor color = RgbColor.WHITE;
    private double size = 1.0d;
    private Vector3d position = Vector3d.ZERO;

    public Dot() {}

    public RgbColor getColor() {
        return color;
    }

    public void setColor(RgbColor color) {
        Objects.requireNonNull(color, "Color must not be null");
        this.color = color;
    }

    public double getSize() {
        return size;
    }

    public void setSize(double size) {
        if (size <= MINIMUM_DOT_SIZE) {
            throw new IllegalArgumentException("Size must be greater than the minimum dot size.");
        }
        this.size = size;
    }

    public Vector3d getPosition() {
        return position;
    }

    public void setPosition(Vector3d position) {
        Objects.requireNonNull(position, "Position must not be null");
        this.position = position;
    }
}
