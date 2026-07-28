package com.epirate163.minegl.demo.command;

import com.epirate163.minegl.api.color.RgbColor;
import com.epirate163.minegl.api.composite.BaselessPyramid;
import com.epirate163.minegl.api.composite.ObjHolder;
import com.epirate163.minegl.api.lighting.LightingSettings;
import com.epirate163.minegl.api.scene.Scene;
import com.epirate163.minegl.api.transform.*;
import com.epirate163.minegl.demo.MineGLDemoPlugin;
import com.epirate163.minegl.paper.scene.PaperScene;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class TestPrims implements CommandExecutor {

    MineGLDemoPlugin plugin;

    public TestPrims(MineGLDemoPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        if (!(sender instanceof Player player)) {
            return true;
        }

        Scene scene = new PaperScene(player.getWorld());

        Location closestLocation = player.getLocation().toBlockLocation();
        double x = closestLocation.getX();
        double y = closestLocation.getY();
        double z = closestLocation.getZ();

        scene.setOrigin(new Vector3d(x, y, z));

        /*
        BaselessPyramid pyramid1 = new BaselessPyramid(64);
        pyramid1.setOrientation(new Vector3d(1,1,0), new Vector3d(1,-1,0));
        pyramid1.setBaseCenter(new Vector3d(0.5, 1, 0.5));
        pyramid1.setColor(RgbColor.GREEN);
        pyramid1.setHeight(2);
        pyramid1.setRadius(0.5);
        pyramid1.setLightingSettings(LightingSettings.defaults());
        scene.addOrReplace(pyramid1);

        BaselessPyramid pyramid2 = new BaselessPyramid(32);
        pyramid2.setOrientation(new Vector3d(-1,-1,0), new Vector3d(1,-1,0));
        pyramid2.setBaseCenter(new Vector3d(0.5, 1, 0.5));
        pyramid2.setColor(RgbColor.GREEN);
        pyramid2.setHeight(0);
        pyramid2.setRadius(0.5);
        pyramid2.setLightingSettings(LightingSettings.defaults());
        scene.addOrReplace(pyramid2);
        */

        ObjHolder holder = new ObjHolder("low_poly_cat");
        holder.setLightingSettings(LightingSettings.defaults());
        scene.addOrReplace(holder);
        scene.update();

        plugin.addScene(scene);

        return true;
    }


}
