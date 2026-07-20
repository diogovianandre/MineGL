package com.epirate163.minegl.api.group;

import com.epirate163.minegl.api.world.RenderWorldId;
import org.joml.Matrix4fc;

public interface GroupFactory {
    MGroup create(RenderWorldId worldId);
    MGroup create(RenderWorldId worldId, Matrix4fc localTransform);

    MGroup createChild(MGroup parent);
    MGroup createChild(MGroup parent, Matrix4fc localTransform);
}
