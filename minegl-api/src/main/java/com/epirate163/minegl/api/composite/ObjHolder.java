package com.epirate163.minegl.api.composite;

import com.epirate163.minegl.api.color.RgbColor;
import com.epirate163.minegl.api.lighting.LightingSettings;
import com.epirate163.minegl.api.obj.ObjParser;
import com.epirate163.minegl.api.primitive.Primitive;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Objects;

public class ObjHolder extends Holder {

    private final Triangle[] triangles;

    public ObjHolder(String model) {
        try (InputStream input = getClass().getResourceAsStream(
                "/objects/" + model + ".obj"
        )) {
            if (input == null) {
                throw new IllegalArgumentException(
                        "OBJ resource not found: /objects/" + model + ".obj"
                );
            }

            List<Triangle> triangles = ObjParser.parse(input);
            this.triangles = triangles.toArray(new Triangle[0]);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        setColor(RgbColor.WHITE);
        setLightingSettings(null);
    }

    public void setColor(RgbColor color) {
        Objects.requireNonNull(color, "Color must not be null.");
        for (Triangle triangle : triangles) {
            triangle.setColor(color);
        }
    }

    public void setLightingSettings(LightingSettings settings) {
        for (Triangle triangle : triangles) {
            triangle.setLightingSettings(settings);
        }
    }




    @Override
    public Primitive[] getPrimitives() {
        int n = triangles.length;
        Primitive[] primitives = new Primitive[3 * n];
        for (int i = 0; i < n; i++) {
            Primitive[] trianglePrimitives = triangles[i].getPrimitives();
            primitives[3 * i] = trianglePrimitives[0];
            primitives[3 * i + 1] = trianglePrimitives[1];
            primitives[3 * i + 2] = trianglePrimitives[2];
        }
        return primitives.clone();
    }
}
