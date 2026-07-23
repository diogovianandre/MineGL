package com.epirate163.minegl.core.node;

import com.epirate163.minegl.api.entity.MEntity;
import com.epirate163.minegl.api.node.MNode;
import com.epirate163.minegl.api.world.RenderWorldId;

import java.util.*;

public final class NodeRegistry {
    private final Map<UUID, AbstractMNode> nodes = new LinkedHashMap<>();

    public void register(AbstractMNode node) {
        Objects.requireNonNull(node, "Node must not be null.");

        if (nodes.containsKey(node.getUniqueId())) {
            throw new IllegalArgumentException("Node is already registered.");
        }

        nodes.put(node.getUniqueId(), node);
    }
    public void unregister(AbstractMNode node) {
        Objects.requireNonNull(node, "Node must not be null.");

        if (!nodes.containsKey(node.getUniqueId())) {
            throw new IllegalArgumentException("Node is not registered.");
        }

        nodes.remove(node.getUniqueId());
    }

    public Optional<MNode> find(UUID uniqueId) {
        Objects.requireNonNull(uniqueId, "UUID cannot be null.");

        AbstractMNode node = nodes.get(uniqueId);

        if (node == null || !node.isValid()) {
            return Optional.empty();
        }

        return Optional.of(node);
    }

    public Optional<MEntity> findEntity(UUID uniqueId) {
        Objects.requireNonNull(uniqueId, "UUID cannot be null.");

        MNode node = nodes.get(uniqueId);

        if (!(node instanceof MEntity) || !node.isValid()) { //already accounts for null in !(node instanceof MEntity)
            return Optional.empty();
        }

        return Optional.of((MEntity) node);
    }

    public List<MNode> snapshot() {
        return new ArrayList<>(nodes.values());
    }

    public List<MEntity> entitySnapshot() {
        return nodes.values()
                .stream()
                .filter((node) -> node instanceof MEntity
                        && node.isValid())
                .map((node) -> (MEntity) node)
                .toList();
    }
    public List<MEntity> entitySnapshot(RenderWorldId worldId) {
        Objects.requireNonNull(worldId, "UUID cannot be null.");

        return nodes.values()
                .stream()
                .filter((node) -> node instanceof MEntity
                        && node.getWorldId().equals(worldId)
                        && node.isValid())
                .map((node) -> (MEntity) node)
                .toList();
    }

    public void clear() {
        nodes.clear();
    }
}
