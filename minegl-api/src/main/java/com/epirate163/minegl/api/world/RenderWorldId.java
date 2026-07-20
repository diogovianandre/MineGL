package com.epirate163.minegl.api.world;

import java.util.Objects;
import java.util.UUID;

public record RenderWorldId(UUID value) {
    public RenderWorldId {
        Objects.requireNonNull(value, "UUID cannot be null.");
    }

    public static RenderWorldId of(UUID value) {
        return new RenderWorldId(value);
    }
}
