package me.ltommi.ashenMenus.menus.magic;

import dev.triumphteam.gui.builder.item.ItemBuilder;
import dev.triumphteam.gui.guis.Gui;
import dev.triumphteam.gui.guis.GuiItem;
import me.ltommi.ashenMenus.menus.MenuUtils;
import me.ltommi.ashenMenus.utils.DatabaseManager;
import me.ltommi.ashenMenus.utils.UpgradeRecipe;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

public class BookUpgradeMenu {

    private static final int [] ALL_SLOTS = {2,9,13,20,24,26,27,31,38};
    private static final int[] GEM_SLOTS = {2,9,13,27,31,38};
    private static final int BOOK_SLOT = 20;
    private static final int SCROLL_SLOT = 24;
    private static final int RESULT_SLOT = 26;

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
        ItemStack upgradeItem = MenuUtils.createMenuItem("&#7289daDiscord",10024);
        GuiItem upgradeButton = ItemBuilder.from(upgradeItem).asGuiItem(event -> {
            if(isInProgress.get()){
                event.setCancelled(true);
                return;
            }
            if(MenuUtils.isPureLeftClick(event)){
                event.setCancelled(true);

                upgrade(event.getClickedInventory());
            }
        });

        gui.setItem(25,upgradeButton);

        gui.setCloseGuiAction(event -> {
            MenuUtils.returnItems((Player)event.getPlayer(),event.getInventory(),ALL_SLOTS);
        });

        return gui;
    }

    public void openMenu(){
        Gui gui = createMenu();
        gui.open(player);
    }

    private void upgrade(Inventory clickedInv){
        isInProgress.set(true);

        String key = MagicUtils.generateKey(getMenuPattern(clickedInv));
        UpgradeRecipe recipe = recipes.get(key);

        if(recipe == null || !isEnoughScrolls(clickedInv) || !MenuUtils.isEmpty(clickedInv.getItem(RESULT_SLOT))){
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS,1,1);
            isInProgress.set(true);
        }
        else{
            ItemStack resultItem = recipe.getResult();
            consumeScrolls(clickedInv);
            recipe.consumeIngredientsGradually(Bukkit.getPluginManager().getPlugin("AshenMenus"),player,clickedInv,5, () ->{
                clickedInv.setItem(RESULT_SLOT,resultItem);
                player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP,1,1);
                MenuUtils.logAction(dbManager, player, MenuUtils.generateResultKey(resultItem));
                isInProgress.set(false);
            });
        }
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
