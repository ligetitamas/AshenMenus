package me.ltommi.ashenMenus;

import me.ltommi.ashenMenus.commands.OpenMenuCommand;
import me.ltommi.ashenMenus.menus.magic.MagicUtils;
import me.ltommi.ashenMenus.utils.DatabaseManager;
import me.ltommi.ashenMenus.utils.EnchantmentManager;
import me.ltommi.ashenMenus.utils.TransmuteRecipe;
import me.ltommi.ashenMenus.utils.UpgradeRecipe;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;

public final class Main extends JavaPlugin {

    private DatabaseManager dbManager;
    private EnchantmentManager enchantManager;

    private Map<String, UpgradeRecipe> bookUpgradeRecipes;
    private Map<String, TransmuteRecipe> transmuteRecipes;

    @Override
    public void onEnable() {

        //db connect
        dbManager = new DatabaseManager();
        dbManager.connect();

        //generate dungeon shop items
        enchantManager = new EnchantmentManager();
        enchantManager.pickWeightedEnchant();

        //load recipes
        bookUpgradeRecipes = MagicUtils.generateBookUpgradeRecipes();
        transmuteRecipes = MagicUtils.generateTransmuteRecipes();

        this.getCommand("openmenu").setExecutor(new OpenMenuCommand(dbManager, bookUpgradeRecipes, transmuteRecipes, enchantManager.getWeeklyEnchant()));

        Bukkit.getLogger().info("Plugin enabled");
    }

    @Override
    public void onDisable() {

        dbManager.disconnect();

        Bukkit.getLogger().info("Plugin disabled");
    }
}
