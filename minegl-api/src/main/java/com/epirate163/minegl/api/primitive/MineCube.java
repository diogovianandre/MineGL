package com.epirate163.minegl.api.primitive;

import com.epirate163.minegl.api.transform.AffineTransform3d;
import com.epirate163.minegl.api.transform.InvertibleAffine3d;
import org.bukkit.Material;
import org.bukkit.block.data.BlockData;

import java.util.Objects;

public class MineCube extends Primitive {
    private BlockData blockData = Material.STONE.createBlockData();
    private AffineTransform3d transform = InvertibleAffine3d.I();

    public MineCube() {}

    public BlockData getBlockData() {
        return blockData;
    }

    public void setBlock(Material material) {
        this.blockData = material.createBlockData();
    }

    public AffineTransform3d getTransform() {
        return transform;
    }

    public void setTransform(AffineTransform3d transform) {
        Objects.requireNonNull(transform, "Transform must not be null.");
        this.transform = transform;
    }
}
