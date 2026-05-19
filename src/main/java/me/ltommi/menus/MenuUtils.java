package me.ltommi.menus;

import me.ltommi.ashenMenus.utils.TextFormatter;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.Material;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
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
    public static boolean isPureLeftClick(InventoryClickEvent event) {
        if (event.getClick() == ClickType.LEFT || event.getClick() != ClickType.DOUBLE_CLICK){
            return true;
        }
        return false;
    }
    public static boolean isEmpty(ItemStack item) {
        return item == null || item.getType().isAir();
    }
}
