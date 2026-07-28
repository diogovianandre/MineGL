package com.epirate163.minegl.paper.rendering;

import com.epirate163.minegl.api.primitive.MineCube;
import com.epirate163.minegl.api.transform.Vector3d;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.BlockDisplay;

public class PaperMineCube extends PaperPrimitive<BlockDisplay, MineCube> {

    public PaperMineCube(World world, MineCube cube, Vector3d origin) {
        super(spawnDisplay(world, origin));
        update(cube);
    }

    private static BlockDisplay spawnDisplay(
            World world,
            Vector3d origin
    ) {
        return world.spawn(
                new Location(
                        world,
                        origin.x(),
                        origin.y(),
                        origin.z()
                ),
                BlockDisplay.class,
                display -> {
                    display.setPersistent(false);
                }
        );
    }

    @Override
    public void update(MineCube cube) {
        requireAlive();

        display.setBlock(cube.getBlockData());
        display.setTransformationMatrix(RenderingUtils.toMatrix4f(cube.getTransform()));
    }
}
