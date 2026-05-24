package me.ltommi.ashenMenus.commands;

import me.ltommi.ashenMenus.menus.SocialMenu;
import me.ltommi.ashenMenus.menus.dungeon.BookShopMenu;
import me.ltommi.ashenMenus.menus.magic.BookUpgradeMenu;
import me.ltommi.ashenMenus.menus.magic.GemTransmuteMenu;
import me.ltommi.ashenMenus.utils.DatabaseManager;
import me.ltommi.ashenMenus.utils.TransmuteRecipe;
import me.ltommi.ashenMenus.utils.UpgradeRecipe;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import su.nightexpress.excellentenchants.api.enchantment.CustomEnchantment;

import javax.xml.crypto.Data;
import java.util.Map;

public class OpenMenuCommand implements CommandExecutor {

    private final DatabaseManager dbManager;
    private final Map<String, UpgradeRecipe> bookUpgradeRecipes;
    private final Map<String, TransmuteRecipe> transmuteRecipes;
    private final CustomEnchantment weeklyEnchant;

    public OpenMenuCommand(DatabaseManager dbManager, Map<String, UpgradeRecipe> bookUpgradeRecipes, Map<String, TransmuteRecipe> transmuteRecipes, CustomEnchantment weeklyEnchant){
        this.dbManager = dbManager;
        this.bookUpgradeRecipes = bookUpgradeRecipes;
        this.transmuteRecipes = transmuteRecipes;
        this.weeklyEnchant = weeklyEnchant;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if(!(sender instanceof Player)){
            sender.sendMessage("Command only can be run ingame");
            return true;
        }
        Player player = (Player)sender;

        if(args.length == 1){
            if(args[0].equals("social")) {
                new SocialMenu(player).OpenMenu();
                return true;
            }
            if(args[0].equals("transmute")) {
                new GemTransmuteMenu(player, dbManager, transmuteRecipes).openMenu();
                return true;
            }
            if(args[0].equals("upgrade")) {
                new BookUpgradeMenu(player, dbManager, bookUpgradeRecipes).openMenu();
                return true;
            }
            if(args[0].equals("bookshop")) {
                new BookShopMenu(player, dbManager, weeklyEnchant).openMenu();
                return true;
            }
        }

        return true;
    }
}
