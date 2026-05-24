package me.ltommi.ashenMenus.menus;

import dev.lone.itemsadder.api.CustomStack;
import dev.triumphteam.gui.guis.Gui;
import me.ltommi.ashenMenus.utils.DatabaseManager;
import me.ltommi.ashenMenus.utils.TextFormatter;
import org.bukkit.Bukkit;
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
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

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

            transferItem(item, player);

            inv.setItem(slot, null);
        }
    }
    public static void transferItem(ItemStack item, Player player){

            if (!isEmpty(item)){
                HashMap<Integer, ItemStack> leftover = player.getInventory().addItem(item.clone());

                for (ItemStack drop : leftover.values()) {
                    player.getWorld().dropItemNaturally(player.getLocation(), drop);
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

    public static void lockSlots(Gui gui, int[] slots, AtomicBoolean isInProgress) {

        //shift click
        gui.setDefaultClickAction(event -> {
            if(isInProgress.get()){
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

                    if(isInProgress.get()){
                        event.setCancelled(true);
                        return;
                    }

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

                if (!contains(slots,slot) || isInProgress.get()) {
                    event.setCancelled(true);
                    return;
                }
            }
        });
    }

    public static void lockMenu(Gui gui){
        gui.setDefaultClickAction(event ->{
            if (event.getClickedInventory().equals(event.getView().getTopInventory())) {
                event.setCancelled(true);
            }
        });

        gui.setDragAction(event -> {
            int topSize = event.getView().getTopInventory().getSize();

            for (int slot : event.getRawSlots()) {
                if (slot < topSize) {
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
    public static void logAction(DatabaseManager dbManager, Player player, String itemName){
        Bukkit.getScheduler().runTaskAsynchronously(Bukkit.getPluginManager().getPlugin("AshenMenus"), () -> {
            dbManager.insertCraftLog(player.getName(), itemName);
        });
    }
    public static String generateResultKey(ItemStack item) {

        if (MenuUtils.isEmpty(item)) {
            return "minecraft:air";
        }

        CustomStack stack = CustomStack.byItemStack(item);
        if (stack != null) {
            return stack.getNamespacedID();
        }

        if (item.getType() == Material.ENCHANTED_BOOK) {

            EnchantmentStorageMeta meta =
                    (EnchantmentStorageMeta) item.getItemMeta();

            Map<Enchantment, Integer> enchants =
                    meta.getStoredEnchants();

            if (enchants.size() != 1) {
                return "enchant_book:invalid";
            }

            Map.Entry<Enchantment, Integer> enchant =
                    enchants.entrySet().iterator().next();

            return "enchant_book:" +
                    enchant.getKey().getKey().getKey() +
                    ":" +
                    enchant.getValue();
        }

        return "minecraft:" + item.getType().toString().toLowerCase();
    }

    public static boolean hasEnoughItem(ItemStack matchItem,int matchAmount, Player player){

        Inventory playerInv = player.getInventory();

        for(ItemStack item : playerInv.getContents()){
            int amount = 0;
            if(item != null && item.isSimilar(matchItem)){
                amount+= item.getAmount();

                if(amount>= matchAmount){
                    return true;
                }
            }
        }
        return false;
    }
    public static void removeItems(ItemStack item,int amount, Player player) {

        Inventory playerInv = player.getInventory();

        for(ItemStack invItem : playerInv.getContents()) {

            if (invItem != null && invItem.isSimilar(item)){
                int itemAmount = invItem.getAmount();

                if(itemAmount >= amount){
                    invItem.setAmount(itemAmount-amount);
                    return;
                }
                else{
                    invItem.setAmount(0);
                    amount -= itemAmount;

                    if(amount <= 0) return;
                }
            }
        }
    }
}
