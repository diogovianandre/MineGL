package com.epirate163.minegl.api.scene;

import com.epirate163.minegl.api.composite.Holder;
import com.epirate163.minegl.api.primitive.Primitive;
import com.epirate163.minegl.api.transform.Vector3d;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public abstract class Scene {
    protected Vector3d origin;
    protected Map<UUID, Primitive> registeredPrimitives = new HashMap<>();
    protected Map<UUID, Primitive> needingUpdate = new HashMap<>();
    protected Map<UUID, Primitive> scheduledForRemoval = new HashMap<>();

    public void setOrigin(Vector3d origin) {
        Objects.requireNonNull(origin, "Origin must not be null.");
        this.origin = origin;
    }

    public abstract void addOrReplace(Primitive... primitives);

    public abstract void remove(Primitive... primitives);

    public abstract void addOrReplace(Holder... holders);

    public abstract void remove(Holder... holders);

    public abstract void close();

    public abstract void update();

}
