package com.epirate163.minegl.paper.rendering;

import com.epirate163.minegl.api.transform.AffineTransform3d;
import com.epirate163.minegl.api.transform.InvertibleAffine3d;
import com.epirate163.minegl.api.transform.Vector3d;
import org.bukkit.util.Vector;
import org.joml.Matrix4f;

import java.util.Objects;

class RenderingUtils {
    private static final double RECTANGLE_WIDTH = 0.125;
    private static final double RECTANGLE_HEIGHT = 0.250;

    public static InvertibleAffine3d centeredSquareTransform(double size) {
        return (InvertibleAffine3d) InvertibleAffine3d
                .translation(-size * 0.1, -size * 0.5, 0)
                .compose(
                        InvertibleAffine3d.scale(size / RECTANGLE_WIDTH , size / RECTANGLE_HEIGHT, size
                        ));
    }

    public static InvertibleAffine3d centeredSquareTransform() {
        return centeredSquareTransform(1);
    }

    public static InvertibleAffine3d offCenterSquareTransform(double size) {
        return (InvertibleAffine3d) InvertibleAffine3d
                .translation(size * 0.4, 0, 0)
                .compose(
                        InvertibleAffine3d.scale(size / RECTANGLE_WIDTH , size / RECTANGLE_HEIGHT, size
                        ));
    }

    public static InvertibleAffine3d offCenterSquareTransform() {
        return offCenterSquareTransform(1);
    }


    public static Matrix4f toMatrix4f(
            AffineTransform3d transform
    ) {
        Objects.requireNonNull(transform, "Transform must not be null.");

        return new Matrix4f(
                (float) transform.m00(),
                (float) transform.m10(),
                (float) transform.m20(),
                (float) transform.m30(),

                (float) transform.m01(),
                (float) transform.m11(),
                (float) transform.m21(),
                (float) transform.m31(),

                (float) transform.m02(),
                (float) transform.m12(),
                (float) transform.m22(),
                (float) transform.m32(),

                (float) transform.m03(),
                (float) transform.m13(),
                (float) transform.m23(),
                (float) transform.m33()
        );
    }

    public static Vector toVector(Vector3d vector) {
        return new Vector(vector.x(), vector.y(), vector.z());
    }
}
