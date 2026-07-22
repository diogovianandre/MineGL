package com.epirate163.minegl.core.triangle;

import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.Objects;

public final class TriangleValidation {

    private TriangleValidation() {
    }

    public static void requireValidVertex(Vector3fc vertex, String name) {
        Objects.requireNonNull(name, "Name must not be null.");
        Objects.requireNonNull(vertex, name + " must not be null.");

        if (!vertex.isFinite()) {
            throw new IllegalArgumentException(
                    name + " must contain only finite coordinates."
            );
        }
    }

    public static void requireValidTriangle(
            Vector3fc vertex0,
            Vector3fc vertex1,
            Vector3fc vertex2
    ) {
        requireValidVertex(vertex0, "Vertex 0");
        requireValidVertex(vertex1, "Vertex 1");
        requireValidVertex(vertex2, "Vertex 2");
    }

    public static boolean isDegenerate(
            Vector3fc vertex1,
            Vector3fc vertex2
    ) {
        requireValidVertex(vertex1, "Vertex 1");
        requireValidVertex(vertex2, "Vertex 2");

        // TODO: Replace exact comparison with a suitable tolerance.
        return vertex1.cross(vertex2, new Vector3f())
                .lengthSquared() == 0.0f;
    }

    public static void requireRenderable(
            Vector3fc vertex1,
            Vector3fc vertex2
    ) {
        if (isDegenerate(vertex1, vertex2)) {
            throw new IllegalArgumentException(
                    "A degenerate triangle cannot be rendered."
            );
        }
    }

    public static void requireValidVertexIndex(int index) {
        if (index < 0 || index > 2) {
            throw new IndexOutOfBoundsException(
                    "Vertex index must be 0, 1, or 2."
            );
        }
    }
}