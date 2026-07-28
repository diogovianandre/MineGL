package com.epirate163.minegl.demo.command;

import com.epirate163.minegl.demo.MineGLDemoPlugin;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public class EndTest implements CommandExecutor {
    MineGLDemoPlugin plugin;

    public EndTest(MineGLDemoPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        plugin.clearScenes();
        return true;
    }
}
