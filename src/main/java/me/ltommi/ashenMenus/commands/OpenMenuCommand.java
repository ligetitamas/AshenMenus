package me.ltommi.ashenMenus.commands;

import me.ltommi.ashenMenus.menus.SocialMenu;
import me.ltommi.ashenMenus.menus.magic.BookUpgradeMenu;
import me.ltommi.ashenMenus.menus.magic.GemTransmuteMenu;
import me.ltommi.ashenMenus.utils.DatabaseManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import javax.xml.crypto.Data;

public class OpenMenuCommand implements CommandExecutor {

    private DatabaseManager dbManager;

    public OpenMenuCommand(DatabaseManager dbManager){
        this.dbManager = dbManager;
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
                new GemTransmuteMenu(player, dbManager).openMenu();
                return true;
            }
            if(args[0].equals("upgrade")) {
                new BookUpgradeMenu(player, dbManager).openMenu();
                return true;
            }
        }


        return true;
    }
}
