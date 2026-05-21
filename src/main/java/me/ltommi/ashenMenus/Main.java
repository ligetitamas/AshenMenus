package me.ltommi.ashenMenus;

import me.ltommi.ashenMenus.commands.OpenMenuCommand;
import me.ltommi.ashenMenus.utils.DatabaseManager;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public final class Main extends JavaPlugin {

    private DatabaseManager dbManager;

    @Override
    public void onEnable() {

        dbManager = new DatabaseManager();
        dbManager.connect();

        this.getCommand("openmenu").setExecutor(new OpenMenuCommand(dbManager));

        Bukkit.getLogger().info("Plugin enabled");
    }

    @Override
    public void onDisable() {

        dbManager.disconnect();

        Bukkit.getLogger().info("Plugin disabled");
    }
}
