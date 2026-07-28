package com.epirate163.minegl.paper;

import org.bukkit.plugin.java.JavaPlugin;

import org.bukkit.plugin.java.JavaPlugin;

public final class MineGLPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        getLogger().info("MineGL has been enabled.");
    }

    @Override
    public void onDisable() {
        getLogger().info("MineGL has been disabled.");
    }
}
