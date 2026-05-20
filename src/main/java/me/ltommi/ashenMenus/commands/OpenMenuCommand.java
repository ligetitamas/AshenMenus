package me.ltommi.ashenMenus.commands;

import me.ltommi.ashenMenus.menus.SocialMenu;
import me.ltommi.ashenMenus.menus.magic.BookUpgradeMenu;
import me.ltommi.ashenMenus.menus.magic.GemTransmuteMenu;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class OpenMenuCommand implements CommandExecutor {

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
                new GemTransmuteMenu(player).openMenu();
                return true;
            }
            if(args[0].equals("upgrade")) {
                new BookUpgradeMenu(player).openMenu();
                return true;
            }
        }


        return true;
    }
}
