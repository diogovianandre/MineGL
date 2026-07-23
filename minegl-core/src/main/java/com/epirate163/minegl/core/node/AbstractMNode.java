package com.epirate163.minegl.core.node;

import com.epirate163.minegl.api.node.MNode;
import com.epirate163.minegl.api.world.RenderWorldId;
import org.joml.Matrix4fc;

import java.util.UUID;

public abstract class AbstractMNode implements MNode {
    protected AbstractMNode(
            UUID uniqueId,
            RenderWorldId worldId,
            Matrix4fc localTransform,
            NodeRegistry nodeRegistry
    ) {

    }

    /*

    @Override
    public final UUID getUniqueId() {}

    @Override
    public final RenderWorldId getWorldId();

    @Override
    public final Optional<MGroup> getParent();

    @Override
    public final boolean isRoot();

    @Override
    public final Matrix4f getLocalTransform(Matrix4f destination);

    @Override
    public final Matrix4f getWorldTransform(Matrix4f destination);

    @Override
    public final void setLocalTransform(Matrix4fc transform);

    @Override
    public final void transformLocal(Matrix4fc operation);

    @Override
    public final void transformInParentSpace(Matrix4fc operation);

    @Override
    public final void translateLocal(Vector3fc displacement);

    @Override
    public final void translateInParentSpace(Vector3fc displacement);

    @Override
    public final void rotateLocal(Quaternionfc rotation);

    @Override
    public final void rotateInParentSpace(Quaternionfc rotation);

    @Override
    public final void scaleLocal(Vector3fc factors);

    @Override
    public final boolean isVisible();

    @Override
    public final void setVisible(boolean visible);

    @Override
    public final boolean isEffectivelyVisible();

    @Override
    public final void reparent(MGroup newParent, ReparentMode mode);

    @Override
    public final void detach(ReparentMode mode);

    @Override
    public final boolean isValid();

    @Override
    public final void destroy();

    final MGroupImpl parentInternal();
    final void setParentInternal(MGroupImpl parent);
    final void clearParentInternal();

    final void setLocalTransformInternal(Matrix4fc transform);
    final void markWorldTransformDirtyRecursively();
    final void markEffectiveVisibilityDirtyRecursively();

    protected void onWorldTransformInvalidated();
    protected void onEffectiveVisibilityInvalidated();
    protected void onDestroy();

    protected final void requireValid();

    */
}