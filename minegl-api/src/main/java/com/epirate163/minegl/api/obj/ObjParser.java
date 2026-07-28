package com.epirate163.minegl.api.obj;

import com.epirate163.minegl.api.composite.Triangle;
import com.epirate163.minegl.api.transform.Vector3d;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class ObjParser {

    private ObjParser() {
    }

    public static List<Triangle> parse(InputStream input) throws IOException {
        Objects.requireNonNull(input, "Input stream must not be null.");

        List<Vector3d> vertices = new ArrayList<>();
        List<Triangle> triangles = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(input, StandardCharsets.UTF_8)
        )) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                line = removeComment(line).trim();

                if (line.isEmpty()) {
                    continue;
                }

                String[] tokens = line.split("\\s+");

                switch (tokens[0]) {
                    case "v" -> vertices.add(
                            parseVertex(tokens, lineNumber)
                    );

                    case "f" -> triangles.add(
                            parseFace(tokens, vertices, lineNumber)
                    );

                    default -> {
                        // Ignore unsupported OBJ declarations.
                    }
                }
            }
        }

        return List.copyOf(triangles);
    }

    private static String removeComment(String line) {
        int commentStart = line.indexOf('#');

        return commentStart >= 0
                ? line.substring(0, commentStart)
                : line;
    }

    private static Vector3d parseVertex(
            String[] tokens,
            int lineNumber
    ) {
        if (tokens.length < 4) {
            throw new IllegalArgumentException(
                    "Invalid vertex at line " + lineNumber +
                            ": expected v x y z."
            );
        }

        try {
            double x = Double.parseDouble(tokens[1]);
            double y = Double.parseDouble(tokens[2]);
            double z = Double.parseDouble(tokens[3]);

            if (!Double.isFinite(x)
                    || !Double.isFinite(y)
                    || !Double.isFinite(z)) {
                throw new IllegalArgumentException(
                        "Non-finite vertex coordinate at line " +
                                lineNumber + "."
                );
            }

            return new Vector3d(x, y, z);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "Invalid vertex coordinate at line " + lineNumber + ".",
                    exception
            );
        }
    }

    private static Triangle parseFace(
            String[] tokens,
            List<Vector3d> vertices,
            int lineNumber
    ) {
        if (tokens.length != 4) {
            throw new IllegalArgumentException(
                    "Invalid face at line " + lineNumber +
                            ": expected a triangulated face."
            );
        }

        int a = parsePositionIndex(
                tokens[1],
                vertices.size(),
                lineNumber
        );

        int b = parsePositionIndex(
                tokens[2],
                vertices.size(),
                lineNumber
        );

        int c = parsePositionIndex(
                tokens[3],
                vertices.size(),
                lineNumber
        );

        Triangle triangle = new Triangle();
        triangle.setVertices(
                vertices.get(a),
                vertices.get(b),
                vertices.get(c)
        );

        return triangle;
    }

    private static int parsePositionIndex(
            String faceVertexToken,
            int vertexCount,
            int lineNumber
    ) {
        int slashIndex = faceVertexToken.indexOf('/');

        String positionPart = slashIndex >= 0
                ? faceVertexToken.substring(0, slashIndex)
                : faceVertexToken;

        if (positionPart.isEmpty()) {
            throw new IllegalArgumentException(
                    "Missing position index at line " + lineNumber + "."
            );
        }

        final int objIndex;

        try {
            objIndex = Integer.parseInt(positionPart);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "Invalid face token at line " + lineNumber +
                            ": " + faceVertexToken,
                    exception
            );
        }

        return resolveObjIndex(objIndex, vertexCount, lineNumber);
    }

    private static int resolveObjIndex(
            int objIndex,
            int vertexCount,
            int lineNumber
    ) {
        if (objIndex == 0) {
            throw new IllegalArgumentException(
                    "OBJ index zero is invalid at line " + lineNumber + "."
            );
        }

        int javaIndex = objIndex > 0
                ? objIndex - 1
                : vertexCount + objIndex;

        if (javaIndex < 0 || javaIndex >= vertexCount) {
            throw new IllegalArgumentException(
                    "Vertex index " + objIndex +
                            " is out of range at line " + lineNumber + "."
            );
        }

        return javaIndex;
    }
}