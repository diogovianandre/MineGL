package com.epirate163.minegl.paper.rendering;

import com.epirate163.minegl.api.color.RgbColor;
import com.epirate163.minegl.api.primitive.Parallelogram;
import com.epirate163.minegl.api.transform.InvertibleAffine3d;
import com.epirate163.minegl.api.transform.Vector3d;
import net.kyori.adventure.text.Component;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.TextDisplay;

public class PaperParallelogram extends PaperPrimitive<TextDisplay, Parallelogram> {

    public PaperParallelogram(World world, Parallelogram parallelogram, Vector3d origin) {
        super(spawnDisplay(world, origin));
        update(parallelogram);
    }

    private static TextDisplay spawnDisplay(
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
                TextDisplay.class,
                display -> {
                    display.text(Component.text(" "));
                    display.setDefaultBackground(false);
                    display.setPersistent(false);
                }
        );
    }

    @Override
    public void update(Parallelogram parallelogram) {
        requireAlive();

        display.setTransformationMatrix(
                RenderingUtils.toMatrix4f(
                        parallelogram.getTransform()
                                .compose(RenderingUtils.offCenterSquareTransform()
                                )
                        )
                );

        RgbColor color = parallelogram.getTrueColor();
        int alpha = Math.round((float) parallelogram.getOpacity() * 255.0f);

        display.setBackgroundColor(
                Color.fromARGB(alpha, color.red(), color.green(), color.blue())
        );
    }
}
