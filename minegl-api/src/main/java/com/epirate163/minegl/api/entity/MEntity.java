package com.epirate163.minegl.api.entity;

import com.epirate163.minegl.api.node.MNode;

public interface MEntity extends MNode {
    MEntityType getType();
}
