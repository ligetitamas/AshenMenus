package me.ltommi.menus;

import me.ltommi.ashenMenus.utils.TextFormatter;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class MenuUtils {
    public static ItemStack CreateMenuItem(String name, int customModelData){
        ItemStack item = new ItemStack(Material.PAPER);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName(TextFormatter.Format(name));
        meta.setCustomModelData(customModelData);

        item.setItemMeta(meta);

        return item;
    }
}
