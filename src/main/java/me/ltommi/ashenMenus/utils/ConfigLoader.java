package me.ltommi.ashenMenus.utils;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.io.IOException;

public class ConfigLoader {

    public static YamlConfiguration load(String resourceName) {
        Plugin plugin = Bukkit.getPluginManager().getPlugin("AshenMenus");
        File file = new File(plugin.getDataFolder(), resourceName+".yml");

        if (!file.exists()) {
            file.getParentFile().mkdirs();
            plugin.saveResource(resourceName+".yml", false);
        }

        return YamlConfiguration.loadConfiguration(file);
    }

    public static void save(YamlConfiguration config, String resourceName){
        try {
            File file = new File(Bukkit.getPluginManager().getPlugin("AshenMenus").getDataFolder(), resourceName + ".yml");
            config.save(file);
        } catch (IOException e) {
            Bukkit.getLogger().info(e.toString());
        }
    }
}
