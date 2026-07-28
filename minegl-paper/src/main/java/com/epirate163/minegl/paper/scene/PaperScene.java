package com.epirate163.minegl.paper.scene;

import com.epirate163.minegl.api.composite.Holder;
import com.epirate163.minegl.api.primitive.Dot;
import com.epirate163.minegl.api.primitive.MineCube;
import com.epirate163.minegl.api.primitive.Parallelogram;
import com.epirate163.minegl.api.primitive.Primitive;
import com.epirate163.minegl.api.scene.Scene;
import com.epirate163.minegl.api.transform.Vector3d;
import com.epirate163.minegl.paper.rendering.PaperDot;
import com.epirate163.minegl.paper.rendering.PaperMineCube;
import com.epirate163.minegl.paper.rendering.PaperParallelogram;
import com.epirate163.minegl.paper.rendering.PaperPrimitive;
import org.bukkit.World;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Paper-backed MineGL scene.
 *
 * <p>The maps inherited from {@link Scene} contain the logical scene state.
 * {@code registeredPaperPrimitives} contains the corresponding live Paper
 * renderers/entities.</p>
 *
 * <p>For a given UUID, the latest operation wins:</p>
 * <ul>
 *     <li>{@code addOrReplace} cancels a pending removal;</li>
 *     <li>{@code remove} cancels a pending update.</li>
 * </ul>
 */
public final class PaperScene extends Scene {

    private final World world;

    private final Map<UUID, PaperPrimitive<?, ?>> registeredPaperPrimitives =
            new HashMap<>();

    private boolean closed;

    public PaperScene(World world) {
        this.world = Objects.requireNonNull(world, "World must not be null.");
    }

    /**
     * Changes the scene origin by teleporting every currently rendered entity.
     * New primitives subsequently spawn at this same origin.
     *
     * <p>The logical origin is changed only after every teleport succeeds. If a
     * teleport throws, the exception is propagated and the scene keeps its old
     * logical origin. Some entities may already have moved before the failure,
     * because entity teleportation is not transactional.</p>
     */
    @Override
    public void setOrigin(Vector3d newOrigin) {
        requireOpen();
        Objects.requireNonNull(newOrigin, "Origin must not be null.");

        if (newOrigin.equals(origin)) {
            return;
        }

        RuntimeException failure = null;

        for (PaperPrimitive<?, ?> paperPrimitive : registeredPaperPrimitives.values()) {
            try {
                paperPrimitive.teleport(world, newOrigin);
            } catch (RuntimeException exception) {
                failure = accumulate(failure, exception);
            }
        }

        if (failure != null) {
            throw failure;
        }

        origin = newOrigin;
    }

    @Override
    public void addOrReplace(Primitive... primitives) {
        requireOpen();
        Objects.requireNonNull(primitives, "Primitives must not be null.");

        for (Primitive primitive : primitives) {
            Objects.requireNonNull(primitive, "Primitive entries must not be null.");

            UUID uuid = requireUuid(primitive);

            // Latest operation wins: adding cancels a queued removal.
            scheduledForRemoval.remove(uuid);

            // The newest object becomes the authoritative logical primitive.
            registeredPrimitives.put(uuid, primitive);
            needingUpdate.put(uuid, primitive);
        }
    }

    @Override
    public void remove(Primitive... primitives) {
        requireOpen();
        Objects.requireNonNull(primitives, "Primitives must not be null.");

        for (Primitive primitive : primitives) {
            Objects.requireNonNull(primitive, "Primitive entries must not be null.");

            UUID uuid = requireUuid(primitive);

            // Latest operation wins: removal cancels a queued update.
            registeredPrimitives.remove(uuid);
            needingUpdate.remove(uuid);
            scheduledForRemoval.put(uuid, primitive);
        }
    }

    @Override
    public void addOrReplace(Holder... holders) {
        requireOpen();
        Objects.requireNonNull(holders, "Holders must not be null.");

        for (Holder holder : holders) {
            Objects.requireNonNull(holder, "Holder entries must not be null.");
            addOrReplace(
                    Objects.requireNonNull(
                            holder.getPrimitives(),
                            "Holder primitives must not be null."
                    )
            );
        }
    }

    @Override
    public void remove(Holder... holders) {
        requireOpen();
        Objects.requireNonNull(holders, "Holders must not be null.");

        for (Holder holder : holders) {
            Objects.requireNonNull(holder, "Holder entries must not be null.");
            remove(
                    Objects.requireNonNull(
                            holder.getPrimitives(),
                            "Holder primitives must not be null."
                    )
            );
        }
    }

    @Override
    public void update() {
        requireOpen();

        // Remove first so a UUID scheduled for deletion is never updated.
        processRemovals();
        processUpdates();
    }

    @Override
    public void close() {
        if (closed) {
            return;
        }

        RuntimeException failure = null;

        for (PaperPrimitive<?, ?> paperPrimitive : registeredPaperPrimitives.values()) {
            try {
                paperPrimitive.remove();
            } catch (RuntimeException exception) {
                failure = accumulate(failure, exception);
            }
        }

        registeredPaperPrimitives.clear();
        registeredPrimitives.clear();
        needingUpdate.clear();
        scheduledForRemoval.clear();
        closed = true;

        if (failure != null) {
            throw failure;
        }
    }

    private void processRemovals() {
        RuntimeException failure = null;

        for (UUID uuid : new ArrayList<>(scheduledForRemoval.keySet())) {
            PaperPrimitive<?, ?> paperPrimitive =
                    registeredPaperPrimitives.get(uuid);

            try {
                if (paperPrimitive != null) {
                    paperPrimitive.remove();
                }

                registeredPaperPrimitives.remove(uuid);
                scheduledForRemoval.remove(uuid);
            } catch (RuntimeException exception) {
                /*
                 * Keep the entries so a later update can retry instead of
                 * losing the reference to a possibly still-live entity.
                 */
                failure = accumulate(failure, exception);
            }
        }

        if (failure != null) {
            throw failure;
        }
    }

    private void processUpdates() {
        RuntimeException failure = null;

        for (Map.Entry<UUID, Primitive> entry : new ArrayList<>(needingUpdate.entrySet())) {
            UUID uuid = entry.getKey();
            Primitive primitive = entry.getValue();

            /*
             * The queued value may have become stale if the same UUID was
             * replaced again while it was waiting for update.
             */
            if (registeredPrimitives.get(uuid) != primitive) {
                needingUpdate.remove(uuid, primitive);
                continue;
            }

            try {
                PaperPrimitive<?, ?> paperPrimitive = registeredPaperPrimitives.get(uuid);

                if (paperPrimitive == null) {
                    registeredPaperPrimitives.put(uuid, createPaperPrimitive(primitive));
                }
                else if (!updateIfCompatible(paperPrimitive, primitive)) {
                    // The UUID now represents another primitive subtype.
                    paperPrimitive.remove();
                    registeredPaperPrimitives.remove(uuid, paperPrimitive);

                    registeredPaperPrimitives.put(uuid, createPaperPrimitive(primitive));
                }
                needingUpdate.remove(uuid, primitive);

            } catch (RuntimeException exception) {
                // Keep the pending update so the next update() can retry it.
                failure = accumulate(failure, exception);
            }
        }

        if (failure != null) {
            throw failure;
        }
    }

    /**
     * Calls the strongly typed update method only when renderer and primitive
     * subtypes match.
     */
    private static boolean updateIfCompatible(
            PaperPrimitive<?, ?> paperPrimitive,
            Primitive primitive
    ) {
        if (paperPrimitive instanceof PaperDot paperDot
                && primitive instanceof Dot dot) {
            paperDot.update(dot);
            return true;
        }

        if (paperPrimitive instanceof PaperMineCube paperMineCube
                && primitive instanceof MineCube mineCube) {
            paperMineCube.update(mineCube);
            return true;
        }

        if (paperPrimitive instanceof PaperParallelogram paperParallelogram
                && primitive instanceof Parallelogram parallelogram) {
            paperParallelogram.update(parallelogram);
            return true;
        }

        return false;
    }

    private PaperPrimitive<?, ?> createPaperPrimitive(Primitive primitive) {
        return switch (primitive) {
            case Dot dot -> new PaperDot(world, dot, origin);
            case MineCube mineCube -> new PaperMineCube(world, mineCube, origin);
            case Parallelogram parallelogram -> new PaperParallelogram(world, parallelogram, origin);
            default -> throw new IllegalArgumentException(
                    "Unsupported primitive type: "
                            + primitive.getClass().getName()
            );
        };
    }

    private static UUID requireUuid(Primitive primitive) {
        return Objects.requireNonNull(
                primitive.getUuid(),
                "Primitive UUID must not be null."
        );
    }

    private static RuntimeException accumulate(
            RuntimeException current,
            RuntimeException next
    ) {
        if (current == null) {
            return next;
        }

        current.addSuppressed(next);
        return current;
    }

    private void requireOpen() {
        if (closed) {
            throw new IllegalStateException("Scene is already closed.");
        }
    }
}