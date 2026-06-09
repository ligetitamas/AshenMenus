package me.ltommi.ashenMenus.menus.magic;

import dev.triumphteam.gui.guis.Gui;
import me.ltommi.ashenMenus.menus.MenuUtils;
import me.ltommi.ashenMenus.utils.DatabaseManager;
import me.ltommi.ashenMenus.utils.UpgradeRecipe;
import net.kyori.adventure.text.Component;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

public class BookUpgradeMenu {

    private static final int [] ALL_SLOTS = {2,9,13,20,24,26,27,31,38};
    private static final int[] GEM_SLOTS = {2,9,13,27,31,38};
    private static final int BOOK_SLOT = 20;
    private static final int SCROLL_SLOT = 24;
    private static final int RESULT_SLOT = 26;
    private static final int BUTTON_SLOT = 25;
    private static final int ANIM_DELAY = 10;
    private static final int REQUIRED_XP = 30;

    private final AtomicBoolean isInProgress = new AtomicBoolean(false);

    private final Map<String, UpgradeRecipe> recipes;

    private final Player player;
    private final DatabaseManager dbManager;

    public BookUpgradeMenu(Player player, DatabaseManager dbManager, Map<String, UpgradeRecipe> recipes){
        this.player = player;
        this.dbManager = dbManager;
        this.recipes = recipes;
    }

    private Gui createMenu(){

        Gui gui = Gui.gui()
                .title(Component.text(":offset_-8::magic_book_upgrade_gui:"))
                .rows(6)
                .create();

        MenuUtils.lockSlots(gui, ALL_SLOTS, isInProgress);

        //upgrade button
        gui.addSlotAction(BUTTON_SLOT, event -> {
            if(isInProgress.get()){
                event.setCancelled(true);
                return;
            }
            if(MenuUtils.isPureLeftClick(event)){
                event.setCancelled(true);

                upgrade(event.getClickedInventory(), gui);
            }
        });

        gui.setCloseGuiAction(event -> {
            MenuUtils.returnItems((Player)event.getPlayer(),event.getInventory(),ALL_SLOTS);
        });
        return gui;
    }

    public void openMenu(){
        Gui gui = createMenu();
        gui.open(player);
        renderXpBar(gui, player);
    }

    private void upgrade(Inventory clickedInv, Gui gui){
        isInProgress.set(true);

        String key = MagicUtils.generateKey(getMenuPattern(clickedInv));
        UpgradeRecipe recipe = recipes.get(key);

        if(recipe == null || !isEnoughScrolls(clickedInv) || !MenuUtils.isEmpty(clickedInv.getItem(RESULT_SLOT)) || !isEnoughXp(player)){
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS,1,1);
        }
        else{
            ItemStack resultItem = recipe.getResult();
            removeLevels(player, REQUIRED_XP);
            consumeScrolls(clickedInv);

            Plugin plugin = Bukkit.getPluginManager().getPlugin("AshenMenus");

            recipe.consumeIngredientsGradually(plugin, gui, player, ANIM_DELAY, () ->{
                renderXpBar(gui, player);

                gui.getInventory().setItem(RESULT_SLOT,resultItem);
                player.playSound(player.getLocation(), Sound.BLOCK_ENCHANTMENT_TABLE_USE,1,1);

                //LOG TO DATABASE
                MenuUtils.logAction(dbManager, player, MenuUtils.generateResultKey(resultItem));
            });
        }
        isInProgress.set(false);
    }

    public void renderXpBar(Gui gui, Player player){

        ItemStack left = MenuUtils.getCustomItem("ashen_gui:xpbar_left");
        setXpBarText(left, isEnoughXp(player));

        ItemStack middle = MenuUtils.getCustomItem("ashen_gui:xpbar_middle");
        setXpBarText(middle, isEnoughXp(player));

        ItemStack right = MenuUtils.getCustomItem("ashen_gui:xpbar_right");
        setXpBarText(right, isEnoughXp(player));

        ArrayList<ItemStack> xpbar = new ArrayList<>();
        xpbar.add(left);
        xpbar.add(middle);
        xpbar.add(middle);
        xpbar.add(middle);
        xpbar.add(right);

        Inventory inv = gui.getInventory();

        int bucket = getLevelBucket(player); // 0–5

        for (int i = 47; i < 52; i++) {
            inv.setItem(i, new ItemStack(Material.AIR));
        }

        for (int i = 0; i < bucket; i++) {

            int slot = 47 + i;

            inv.setItem(slot, xpbar.get(i));
        }
    }

    private void setXpBarText(ItemStack item, boolean isEnoughXp){
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.of("#9dcf4c")+String.valueOf(player.getLevel())+" szint");
        if(!isEnoughXp){
            List lore = new ArrayList();
            lore.add(ChatColor.RED+"Nincs elég xp-d!");
            meta.setLore(lore);;
        }
        item.setItemMeta(meta);
    }

    private int getLevelBucket(Player player) {

        int level = player.getLevel();

        if (level >= 30) return 5;

        double progress = level / 30.0;

        return (int) Math.round(progress * 5);
    }

    private boolean isEnoughXp(Player player){
        if(player.getLevel()>=REQUIRED_XP){
            return true;
        }
        return false;
    }

    private void removeLevels(Player player, int levels) {

        int currentLevel = player.getLevel();
        int targetLevel = Math.max(0, currentLevel - levels);

        player.setLevel(targetLevel);
        player.setExp(0);
    }

    private boolean isEnoughScrolls(Inventory clickedInv){
        ItemStack scroll = MenuUtils.getCustomItem("ashen_magic:scroll");

        if(MenuUtils.isEmpty(clickedInv.getItem(SCROLL_SLOT)) || !clickedInv.getItem(SCROLL_SLOT).isSimilar(scroll) || clickedInv.getItem(SCROLL_SLOT).getAmount() < 6) {
            return false;
        }
        return true;
    }
    private void consumeScrolls(Inventory clickedInv){
        ItemStack scroll = clickedInv.getItem(SCROLL_SLOT);
        scroll.setAmount(scroll.getAmount()-6);
    }

    private Map<Integer, ItemStack> getMenuPattern(Inventory inv){
        Map<Integer, ItemStack> pattern = new LinkedHashMap<>();

        for(int slot : GEM_SLOTS){
            pattern.put(slot, inv.getItem(slot));
        }
        pattern.put(BOOK_SLOT, inv.getItem(BOOK_SLOT));

        return pattern;
    }
}
