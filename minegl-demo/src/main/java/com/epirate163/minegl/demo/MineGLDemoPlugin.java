package com.epirate163.minegl.demo;

import com.epirate163.minegl.api.scene.Scene;
import com.epirate163.minegl.demo.command.EndTest;
import com.epirate163.minegl.demo.command.TestPrims;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class MineGLDemoPlugin extends JavaPlugin {
    List<Scene> scenes = new ArrayList<>();

    @Override
    public void onEnable() {
        getLogger().info("MineGL-Demo has been enabled.");
        Objects.requireNonNull(getCommand("testprims")).setExecutor(new TestPrims(this));
        Objects.requireNonNull(getCommand("endtest")).setExecutor(new EndTest(this));
    }

    @Override
    public void onDisable() {
        getLogger().info("MineGL-Demo has been disabled.");
    }

    public void addScene(Scene scene) {
        scenes.add(scene);
    }

    public void clearScenes() {
        for (Scene scene : scenes) {
            scene.close();
        }
        scenes.clear();
    }
}
