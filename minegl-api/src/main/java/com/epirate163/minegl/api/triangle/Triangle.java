package com.epirate163.minegl.api.triangle;

import com.epirate163.minegl.api.color.RgbColor;
import com.epirate163.minegl.api.entity.MEntity;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public interface Triangle extends MEntity {
    Vector3f getLocalVertex(int index, Vector3f destination);
    Vector3f getWorldVertex(int index, Vector3f destination);

    void setLocalVertex1(Vector3fc vertex);
    void setLocalVertex2(Vector3fc vertex);
    void setLocalVertices(Vector3fc vertex1, Vector3fc vertex2);

    void setWorldVertices(
            Vector3fc worldVertex0,
            Vector3fc worldVertex1,
            Vector3fc worldVertex2
    );

    Vector3f getLocalNormal(Vector3f destination);
    Vector3f getWorldNormal(Vector3f destination);

    float getLocalArea();
    float getWorldArea();

    Vector3f getLocalCentroid(Vector3f destination);
    Vector3f getWorldCentroid(Vector3f destination);

    RgbColor getColor();
    void setColor(RgbColor color);

    TriangleShadingMode getShadingMode();
    void setShadingMode(TriangleShadingMode shadingMode);

    boolean isDegenerate();
}
