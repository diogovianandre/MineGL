package com.epirate163.minegl.core.triangle;

import com.epirate163.minegl.core.transform.MatrixMath;
import com.epirate163.minegl.core.transform.TransformValidation;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.Objects;

public final class TriangleMath {
    private TriangleMath() {}

    public static Vector3f localNormal(
            Vector3fc vertex1,
            Vector3fc vertex2,
            Vector3f destination
    ) {
        TriangleValidation.requireValidVertex(vertex1, "Vertex 1");
        TriangleValidation.requireValidVertex(vertex2, "Vertex 2");
        Objects.requireNonNull(destination, "Destination vector must be null.");

        Vector3fc normal = vertex1.cross(vertex2, new Vector3f());

        // TODO: Replace exact comparison with a suitable tolerance.
        if (normal.lengthSquared() == 0.0f) {
            throw new IllegalArgumentException("Triangle is degenerate.");
        }

        return normal.normalize(destination);
    }

    public static Vector3f worldNormal(
            Matrix4fc worldTransform,
            Vector3fc vertex1,
            Vector3fc vertex2,
            Vector3f destination
    ) {
        TransformValidation.requireAffine(worldTransform);
        TriangleValidation.requireValidVertex(vertex1, "Vertex 1");
        TriangleValidation.requireValidVertex(vertex2, "Vertex 2");
        Objects.requireNonNull(destination, "Destination vector must be null.");

        Vector3f localNormal = new Vector3f();
        localNormal(vertex1, vertex2, localNormal);
        return MatrixMath.transformNormal(worldTransform, localNormal, destination);
    }

    public static float localArea(
            Vector3fc vertex1,
            Vector3fc vertex2
    ) {
        TriangleValidation.requireValidVertex(vertex1, "Vertex 1");
        TriangleValidation.requireValidVertex(vertex2, "Vertex 2");

        Vector3f normal = new Vector3f();
        vertex1.cross(vertex2, normal);

        return normal.length()/2;
    }

    public static float worldArea(
            Matrix4fc worldTransform,
            Vector3fc vertex1,
            Vector3fc vertex2
    ) {
        TriangleValidation.requireValidVertex(vertex1, "Vertex 1");
        TriangleValidation.requireValidVertex(vertex2, "Vertex 2");

        Vector3f worldVertex1 = new Vector3f();
        Vector3f worldVertex2 = new Vector3f();
        MatrixMath.transformDirection(worldTransform, vertex1, worldVertex1);
        MatrixMath.transformDirection(worldTransform, vertex2, worldVertex2);

        Vector3f normal = worldVertex1.cross(worldVertex2, new Vector3f());

        return normal.length()/2;
    }

    public static Vector3f localCentroid(
            Vector3fc vertex1,
            Vector3fc vertex2,
            Vector3f destination
    ) {
        TriangleValidation.requireValidVertex(vertex1, "Vertex 1");
        TriangleValidation.requireValidVertex(vertex2, "Vertex 2");
        Objects.requireNonNull(destination, "Destination vector must be null.");

        vertex1.add(vertex2, destination);
        return destination.div(3);
    }

    public static Vector3f worldCentroid(
            Matrix4fc worldTransform,
            Vector3fc vertex1,
            Vector3fc vertex2,
            Vector3f destination
    ) {
        Vector3f localCentroid = localCentroid(vertex1, vertex2, new Vector3f());

        return MatrixMath.transformPosition(worldTransform, localCentroid, destination);
    }

    public static TrianglePlacement fromWorldVertices(
            Vector3fc vertex0,
            Vector3fc vertex1,
            Vector3fc vertex2
    ) {
        TriangleValidation.requireValidVertex(vertex0, "Vertex 0");
        TriangleValidation.requireValidVertex(vertex1, "Vertex 1");
        TriangleValidation.requireValidVertex(vertex2, "Vertex 2");

        Matrix4f localTransform = new Matrix4f().translate(vertex0);
        Vector3f localVertex1 = vertex1.sub(vertex0, new Vector3f());
        Vector3f localVertex2 = vertex2.sub(vertex0, new Vector3f());

        return new TrianglePlacement(localTransform, localVertex1, localVertex2);
    }

    public record TrianglePlacement(
            Matrix4f transform,
            Vector3f localVertex1,
            Vector3f localVertex2
    ) {
    }
}
