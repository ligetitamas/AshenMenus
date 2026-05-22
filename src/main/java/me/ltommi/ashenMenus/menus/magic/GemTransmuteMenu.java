package me.ltommi.ashenMenus.menus.magic;

import dev.triumphteam.gui.builder.item.ItemBuilder;
import dev.triumphteam.gui.guis.Gui;
import dev.triumphteam.gui.guis.GuiItem;
import me.ltommi.ashenMenus.utils.DatabaseManager;
import me.ltommi.ashenMenus.utils.TransmuteRecipe;
import me.ltommi.ashenMenus.menus.MenuUtils;
import net.kyori.adventure.text.Component;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

public class GemTransmuteMenu {
    private static final int[] ALL_SLOTS = {1,2,3,10,11,12,19,20,21,25};
    private static final int[] INPUT_SLOTS = {1,2,3,10,11,12,19,20,21};
    private static final int RESULT_SLOT = 25;

    private final AtomicBoolean isInProgress = new AtomicBoolean(false);

    private final Player player;
    private final DatabaseManager dbManager;
    private final Map<String, TransmuteRecipe> recipes;
    public GemTransmuteMenu(Player player, DatabaseManager dbManager, Map<String, TransmuteRecipe> recipes) {
        this.player = player;
        this.dbManager = dbManager;
        this.recipes = recipes;
    }

    private Gui createMenu() {
        Gui gui = Gui.gui()
                .title(Component.text(":offset_-8::magic_gem_transmute_gui:"))
                .rows(5)
                .create();

        MenuUtils.lockSlots(gui, ALL_SLOTS, isInProgress);

        //transmute button
        ItemStack transmuteItem = MenuUtils.createMenuItem("&#7289daDiscord",10024);
        GuiItem transmuteButton = ItemBuilder.from(transmuteItem).asGuiItem(event -> {
            if (isInProgress.get()){
                event.setCancelled(true);
                return;
            }

            if(MenuUtils.isPureLeftClick(event)){

                event.setCancelled(true);

                transmute(event.getClickedInventory());
            }
        });

        gui.setItem(7,transmuteButton);

        gui.setCloseGuiAction(event -> {
            MenuUtils.returnItems((Player)event.getPlayer(),event.getInventory(),ALL_SLOTS);
        });

        return gui;
    }

    public void openMenu(){
        Gui gui = createMenu();
        gui.open(player);
    }

    private void transmute(Inventory clickedInv){
        isInProgress.set(true);

        String key = MagicUtils.generateKey(getMenuPattern(clickedInv));
        TransmuteRecipe recipe = recipes.get(key);

        if(recipe == null){
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS,1,1);
        }
        else{
            ItemStack resultItem = recipe.getResult();
            if(canInsertResult(clickedInv,resultItem)){

                recipe.consumeIngredients(clickedInv);

                if(resultItem.isSimilar(clickedInv.getItem(RESULT_SLOT))){
                    clickedInv.getItem(RESULT_SLOT).setAmount( clickedInv.getItem(RESULT_SLOT).getAmount()+1);
                }
                else{
                    clickedInv.setItem(RESULT_SLOT, resultItem);
                }
                player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP,1,1);

                MenuUtils.logAction(dbManager, player, MenuUtils.generateResultKey(resultItem));
            }
            else{
                player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS,1,1);
            }

        }
        isInProgress.set(false);
    }

    private boolean canInsertResult(Inventory clickedInv, ItemStack resultItem){

        ItemStack RESULT_SLOTItem = clickedInv.getItem(RESULT_SLOT);

        if (MenuUtils.isEmpty(RESULT_SLOTItem)) return true;

        if (!RESULT_SLOTItem.isSimilar(resultItem)) return false;

        return RESULT_SLOTItem.getAmount() < RESULT_SLOTItem.getMaxStackSize();
    }

    private Map<Integer, ItemStack> getMenuPattern(Inventory inv){
        Map<Integer, ItemStack> pattern = new LinkedHashMap<>();

        for(int slot : INPUT_SLOTS){
            pattern.put(slot, inv.getItem(slot));
        }

        return pattern;
    }
}
