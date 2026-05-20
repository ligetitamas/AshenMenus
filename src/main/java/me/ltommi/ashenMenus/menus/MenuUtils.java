package me.ltommi.ashenMenus.menus;

import dev.lone.itemsadder.api.CustomStack;
import dev.triumphteam.gui.guis.Gui;
import me.ltommi.ashenMenus.utils.TextFormatter;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.HashMap;

public class MenuUtils {
    public static ItemStack createMenuItem(String name, int customModelData){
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

    public static void returnItems(Player player, Inventory inv, int[] inputSlots) {

        for (int slot : inputSlots) {

            ItemStack item = inv.getItem(slot);

            if (!MenuUtils.isEmpty(item)){
                HashMap<Integer, ItemStack> leftover = player.getInventory().addItem(item.clone());

                for (ItemStack drop : leftover.values()) {
                    player.getWorld().dropItemNaturally(player.getLocation(), drop);
                }

                inv.setItem(slot, null);
            }
        }
    }
    public static boolean contains(int[] array, int value) {
        for (int i : array) {
            if (i == value) {
                return true;
            }
        }
        return false;
    }

    public static void lockSlots(Gui gui, int[] slots, boolean isInProgress) {

        //shift click
        gui.setDefaultClickAction(event -> {
            if(isInProgress){
                event.setCancelled(true);
                return;
            }

            if (event.getAction() == InventoryAction.MOVE_TO_OTHER_INVENTORY) {
                event.setCancelled(true);
            }
        });

        //click
        for(int i= 0; i< gui.getRows()*9; i++){
            int finalI = i;
            gui.addSlotAction(i, event -> {
                if(contains(slots, finalI)){
                    event.setCancelled(false);
                }
                else{
                    event.setCancelled(true);
                }

            });
        }

        //drag
        gui.setDragAction(event -> {

            for (int slot : event.getRawSlots()) {

                if (!contains(slots,slot)) {
                    event.setCancelled(true);
                    return;
                }
            }
        });
    }
    public static ItemStack getCustomItem(String itemId) {
        CustomStack stack = CustomStack.getInstance(itemId);

        if (stack != null) {
            return stack.getItemStack();
        } else {
            throw new Error("Couldn't load custom item");
        }
    }
    public static ItemStack createEnchantedBook(Enchantment enchant, int level){
        ItemStack book = new ItemStack(Material.ENCHANTED_BOOK);
        EnchantmentStorageMeta meta = (EnchantmentStorageMeta) book.getItemMeta();
        meta.addStoredEnchant(enchant, level, true);
        book.setItemMeta(meta);

        return book;
    }
}
