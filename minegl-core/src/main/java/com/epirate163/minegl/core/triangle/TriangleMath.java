package com.epirate163.minegl.core.triangle;

import com.epirate163.minegl.core.transform.TransformMath;
import com.epirate163.minegl.core.transform.TransformValidation;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.Objects;

public final class TriangleMath {
    private TriangleMath() {}

    public static boolean isDegenerate(
            Vector3fc vertex1,
            Vector3fc vertex2
    ) {
        TriangleValidation.requireValidTriangle(vertex1, vertex2);

        Vector3f crossProduct = vertex1.cross(vertex2, new Vector3f());

        // TODO: Introduce a suitable tolerance.
        return crossProduct.lengthSquared() == 0.0f;
    }

    public static Vector3f localNormal(
            Vector3fc vertex1,
            Vector3fc vertex2,
            Vector3f destination
    ) {
        TriangleValidation.requireValidTriangle(vertex1, vertex2);
        Objects.requireNonNull(destination, "Destination vector must be null.");

        Vector3f crossProduct = vertex1.cross(vertex2, new Vector3f());

        // TODO: Introduce a suitable tolerance.
        if (crossProduct.lengthSquared() == 0.0f) {
            throw new IllegalArgumentException("Triangle is degenerate.");
        }

        return crossProduct.normalize(destination);
    }

    public static Vector3f worldNormal(
            Matrix4fc worldTransform,
            Vector3fc vertex1,
            Vector3fc vertex2,
            Vector3f destination
    ) {
        TransformValidation.requireValidTransform(worldTransform);
        TriangleValidation.requireValidTriangle(vertex1, vertex2);
        Objects.requireNonNull(destination, "Destination vector must be null.");

        Vector3f localNormal = localNormal(vertex1, vertex2, new Vector3f());

        return TransformMath.transformNormal(worldTransform, localNormal, destination);
    }

    public static float localArea(
            Vector3fc vertex1,
            Vector3fc vertex2
    ) {
        TriangleValidation.requireValidTriangle(vertex1, vertex2);

        Vector3f crossProduct = vertex1.cross(vertex2, new Vector3f());
        return crossProduct.length() * 0.5f;
    }

    public static float worldArea(
            Matrix4fc worldTransform,
            Vector3fc vertex1,
            Vector3fc vertex2
    ) {
        TriangleValidation.requireValidTriangle(vertex1, vertex2);

        Vector3f edge1 = TransformMath.transformDirection(worldTransform, vertex1, new Vector3f());
        Vector3f edge2 = TransformMath.transformDirection(worldTransform, vertex2, new Vector3f());

        Vector3f normal = edge1.cross(edge2, new Vector3f());

        return normal.length() * 0.5f;
    }

    public static Vector3f localCentroid(
            Vector3fc vertex1,
            Vector3fc vertex2,
            Vector3f destination
    ) {
        TriangleValidation.requireValidTriangle(vertex1, vertex2);
        Objects.requireNonNull(destination, "Destination vector must be null.");


        return vertex1.add(vertex2, destination).div(3);
    }

    public static Vector3f worldCentroid(
            Matrix4fc worldTransform,
            Vector3fc vertex1,
            Vector3fc vertex2,
            Vector3f destination
    ) {
        Vector3f localCentroid = localCentroid(vertex1, vertex2, new Vector3f());
        return TransformMath.transformPosition(worldTransform, localCentroid, destination);
    }

    public static TrianglePlacement fromWorldVertices(
            Vector3fc vertex0,
            Vector3fc vertex1,
            Vector3fc vertex2
    ) {
        TriangleValidation.requireValidTriangle(vertex0, vertex1, vertex2);

        Matrix4f localTransform = new Matrix4f().translate(vertex0);
        Vector3f localVertex1 = vertex1.sub(vertex0, new Vector3f());
        Vector3f localVertex2 = vertex2.sub(vertex0, new Vector3f());

        return new TrianglePlacement(localTransform, localVertex1, localVertex2);
    }

    public record TrianglePlacement(
            Matrix4f transform,
            Vector3f vertex1,
            Vector3f vertex2
    ) {
        public TrianglePlacement {
            transform = new Matrix4f(
                    Objects.requireNonNull(
                            transform,
                            "Transform must not be null."
                    )
            );

            vertex1 = new Vector3f(
                    Objects.requireNonNull(
                            vertex1,
                            "Local vertex 1 must not be null."
                    )
            );

            vertex2 = new Vector3f(
                    Objects.requireNonNull(
                            vertex2,
                            "Local vertex 2 must not be null."
                    )
            );
        }

        @Override
        public Matrix4f transform() {
            return new Matrix4f(transform);
        }

        @Override
        public Vector3f vertex1() {
            return new Vector3f(vertex1);
        }

        @Override
        public Vector3f vertex2() {
            return new Vector3f(vertex2);
        }
    }
}
