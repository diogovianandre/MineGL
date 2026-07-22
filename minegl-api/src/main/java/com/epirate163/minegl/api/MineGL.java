package com.epirate163.minegl.api;

import com.epirate163.minegl.api.entity.MEntity;
import com.epirate163.minegl.api.group.GroupFactory;
import com.epirate163.minegl.api.lighting.LightingService;
import com.epirate163.minegl.api.node.MNode;
import com.epirate163.minegl.api.triangle.TriangleFactory;

import java.util.Optional;
import java.util.UUID;

public interface MineGL {
    GroupFactory groups();
    TriangleFactory triangles();
    LightingService lighting();

    Optional<MNode> findNode(UUID uniqueId);
    Optional<MEntity> findEntity(UUID uniqueId);

    boolean isRunning();
}