package com.epirate163.minegl.paper.rendering;

import com.epirate163.minegl.api.color.RgbColor;
import com.epirate163.minegl.api.primitive.Dot;
import com.epirate163.minegl.api.primitive.Primitive;
import com.epirate163.minegl.api.transform.InvertibleAffine3d;
import com.epirate163.minegl.api.transform.Vector3d;
import net.kyori.adventure.text.Component;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Display;
import org.bukkit.entity.TextDisplay;

public final class PaperDot extends PaperPrimitive<TextDisplay, Dot> {

    public PaperDot(World world, Dot dot, Vector3d origin) {
        super(spawnDisplay(world, origin));
        update(dot);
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
                    display.setBillboard(Display.Billboard.CENTER);
                    display.setDefaultBackground(false);
                    display.setPersistent(false);
                }
        );
    }

    @Override
    public void update(Dot dot) {
        requireAlive();

        display.setTransformationMatrix(
                RenderingUtils.toMatrix4f(
                        RenderingUtils.centeredSquareTransform(
                                dot.getSize()
                        )
                )
                );


        RgbColor color = dot.getColor();
        int alpha = Math.round((float) dot.getOpacity() * 255.0f);

        display.setBackgroundColor(
                Color.fromARGB(alpha, color.red(), color.green(), color.blue())
        );
    }
}
