package com.epirate163.minegl.api.group;

import com.epirate163.minegl.api.node.MNode;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

public interface MGroup extends MNode {
    List<MNode> getChildren();
    Optional<MNode> getChild(UUID uniqueId);

    int getChildCount();
    boolean isEmpty();

    void addChild(MNode child, ReparentMode mode);
    void detachChild(MNode child, ReparentMode mode);

    Stream<MNode> descendants();
    <T extends MNode> Stream<T> descendantsOfType(Class<T> type);

    void ungroup(ReparentMode mode);
}
