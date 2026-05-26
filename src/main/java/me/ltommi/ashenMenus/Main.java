package me.ltommi.ashenMenus;

import me.ltommi.ashenMenus.commands.OpenMenuCommand;
import me.ltommi.ashenMenus.menus.magic.MagicUtils;
import me.ltommi.ashenMenus.utils.*;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;

public final class Main extends JavaPlugin {

    private DatabaseManager dbManager;
    private WeeklyShopManager enchantManager;

    private Map<String, UpgradeRecipe> bookUpgradeRecipes;
    private Map<String, TransmuteRecipe> transmuteRecipes;

    @Override
    public void onEnable() {

        //db connect
        dbManager = new DatabaseManager();
        dbManager.connect();

        //generate dungeon shop items
        enchantManager = new WeeklyShopManager();
        enchantManager.loadWeeklyList();

        //load recipes
        bookUpgradeRecipes = MagicUtils.generateBookUpgradeRecipes();
        transmuteRecipes = MagicUtils.generateTransmuteRecipes();

        this.getCommand("openmenu").setExecutor(new OpenMenuCommand(dbManager, bookUpgradeRecipes, transmuteRecipes, enchantManager.getWeeklyEnchants()));

        Bukkit.getLogger().info("Plugin enabled");
    }

    @Override
    public void onDisable() {

        dbManager.disconnect();

        Bukkit.getLogger().info("Plugin disabled");
    }
}
