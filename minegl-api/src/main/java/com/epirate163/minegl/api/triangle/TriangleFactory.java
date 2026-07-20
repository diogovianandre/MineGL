package com.epirate163.minegl.api.triangle;

import com.epirate163.minegl.api.color.RgbColor;
import com.epirate163.minegl.api.group.MGroup;
import com.epirate163.minegl.api.world.RenderWorldId;
import org.joml.Matrix4fc;
import org.joml.Vector3fc;

public interface TriangleFactory {
    Triangle createFromLocalVertices(
            RenderWorldId worldId,
            Matrix4fc localTransform,
            Vector3fc localVertex1,
            Vector3fc localVertex2,
            RgbColor color,
            TriangleShadingMode shadingMode
    );

    Triangle createChildFromLocalVertices(
            MGroup parent,
            Matrix4fc localTransform,
            Vector3fc localVertex1,
            Vector3fc localVertex2,
            RgbColor color,
            TriangleShadingMode shadingMode
    );

    Triangle createFromWorldVertices(
            RenderWorldId worldId,
            Vector3fc worldVertex0,
            Vector3fc worldVertex1,
            Vector3fc worldVertex2,
            RgbColor color,
            TriangleShadingMode shadingMode
    );

    Triangle createChildFromWorldVertices(
            MGroup parent,
            Vector3fc worldVertex0,
            Vector3fc worldVertex1,
            Vector3fc worldVertex2,
            RgbColor color,
            TriangleShadingMode shadingMode
    );

    Triangle copy(Triangle source);
}
