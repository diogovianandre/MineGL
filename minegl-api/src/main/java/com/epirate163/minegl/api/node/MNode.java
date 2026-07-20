package com.epirate163.minegl.api.node;

import com.epirate163.minegl.api.group.MGroup;
import com.epirate163.minegl.api.group.ReparentMode;
import com.epirate163.minegl.api.world.RenderWorldId;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionfc;
import org.joml.Vector3fc;

import java.util.Optional;
import java.util.UUID;

public interface MNode {
    UUID getUniqueId();
    RenderWorldId getWorldId();

    Optional<MGroup> getParent();
    boolean isRoot();

    Matrix4f getLocalTransform(Matrix4f destination);
    Matrix4f getWorldTransform(Matrix4f destination);

    void setLocalTransform(Matrix4fc transform);
    void transformLocal(Matrix4fc operation);
    void transformInParentSpace(Matrix4fc operation);

    void translateLocal(Vector3fc displacement);
    void translateInParentSpace(Vector3fc displacement);
    void rotateLocal(Quaternionfc rotation);
    void rotateInParentSpace(Quaternionfc rotation);
    void scaleLocal(Vector3fc factors);

    boolean isVisible();
    void setVisible(boolean visible);
    boolean isEffectivelyVisible();

    void reparent(MGroup newParent, ReparentMode mode);
    void detach(ReparentMode mode);

    boolean isValid();
    void destroy();
}
