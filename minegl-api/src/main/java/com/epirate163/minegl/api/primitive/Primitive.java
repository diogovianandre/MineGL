package com.epirate163.minegl.api.primitive;

import java.util.UUID;

public abstract class Primitive {
    //private boolean visible;
    private final UUID uuid;

    protected Primitive() {
        //visible = false;
        uuid = UUID.randomUUID();
    }

    /*

    public boolean visible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    */

    public UUID getUuid() {
        return uuid;
    }
}
