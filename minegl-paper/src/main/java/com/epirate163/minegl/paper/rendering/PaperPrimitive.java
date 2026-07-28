package com.epirate163.minegl.paper.rendering;

import com.epirate163.minegl.api.primitive.Primitive;
import com.epirate163.minegl.api.transform.Vector3d;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;

import java.util.Objects;

public abstract class PaperPrimitive<D extends Entity, P extends Primitive> {

    protected final D display;
    private boolean dead;

    protected PaperPrimitive(D display) {
        this.display = Objects.requireNonNull(display);
    }

    public abstract void update(P primitive);

    public final void remove() {
        if (dead) {
            return;
        }

        display.remove();
        dead = true;
    }

    protected final void requireAlive() {
        if (dead) {
            throw new IllegalStateException("Cannot update a removed display.");
        }
    }

    public final void teleport(World world, Vector3d origin) {
        display.teleport(new Location(
                world,
                origin.x(),
                origin.y(),
                origin.z()
        ));
    }
}