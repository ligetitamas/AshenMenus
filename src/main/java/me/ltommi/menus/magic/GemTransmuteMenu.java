package me.ltommi.menus.magic;

import dev.triumphteam.gui.builder.item.ItemBuilder;
import dev.triumphteam.gui.guis.Gui;
import dev.triumphteam.gui.guis.GuiItem;
import me.ltommi.ashenMenus.utils.TransmuteRecipe;
import me.ltommi.menus.MenuUtils;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;


public class GemTransmuteMenu {
    private final Player player;
    private final int[] inputSlots = {1,2,3,10,11,12,19,20,21};
    private final int resultSlot = 25;
    private final TransmuteRecipe recipe;
    public GemTransmuteMenu(Player player) {
        this.player = player;
        Map<Integer, ItemStack> pattern = new HashMap<>();
        pattern.put(1, new ItemStack(Material.STONE));
        pattern.put(2, new ItemStack(Material.STONE));
        pattern.put(3, new ItemStack(Material.STONE));
        pattern.put(10, new ItemStack(Material.STONE));
        pattern.put(11, new ItemStack(Material.STONE));
        pattern.put(12, new ItemStack(Material.STONE));
        pattern.put(19, new ItemStack(Material.STONE));
        pattern.put(20, new ItemStack(Material.STONE));
        pattern.put(21, new ItemStack(Material.STONE));

        this.recipe = new TransmuteRecipe(pattern, new ItemStack(Material.DIAMOND));
    }

    public Gui CreateMenu() {
        Gui gui = Gui.gui()
                .title(Component.text(":offset_-8::magic_gem_transmute_gui:"))
                .rows(5)
                .create();

        LockSlots(gui);

        //GENERATE BUTTONS



        //transmute button
        ItemStack transmuteItem = MenuUtils.CreateMenuItem("&#7289daDiscord",10024);
        GuiItem transmuteButton = ItemBuilder.from(transmuteItem).asGuiItem(event -> {
            if(MenuUtils.isPureLeftClick(event)){
                event.setCancelled(true);

                Transmute(event.getClickedInventory());
            }
        });

        gui.setItem(7,transmuteButton);

        return gui;
    }

    public void OpenMenu(){
        Gui gui = CreateMenu();
        gui.open(player);
    }

    private void LockSlots(Gui gui) {

        //shift click
        gui.setDefaultClickAction(event -> {
            if (event.getAction() == InventoryAction.MOVE_TO_OTHER_INVENTORY) {
                event.setCancelled(true);
            }
        });

        //click
        for(int i= 0; i< gui.getRows()*9; i++){
            int finalI = i;
            gui.addSlotAction(i, event -> {
                if(contains(inputSlots, finalI) || resultSlot == finalI){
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

                if (!contains(inputSlots,slot)) {
                    event.setCancelled(true);
                    return;
                }
            }
        });
    }

    private void Transmute(Inventory clickedInv){

        if(recipe.isMatch(clickedInv)){
            ItemStack resultItem = recipe.getResult();
            if(canInsertResult(clickedInv,resultItem)){
                recipe.consumeIngredients(clickedInv);

                if(resultItem.isSimilar(clickedInv.getItem(resultSlot))){
                    clickedInv.getItem(resultSlot).setAmount( clickedInv.getItem(resultSlot).getAmount()+1);
                }
                else{
                    clickedInv.setItem(resultSlot, resultItem);
                }
            }
        }
    }
    private boolean canInsertResult(Inventory clickedInv, ItemStack resultItem){

        ItemStack resultSlotItem = clickedInv.getItem(resultSlot);

        if (MenuUtils.isEmpty(resultSlotItem)) return true;

        if (!resultSlotItem.isSimilar(resultItem)) return false;

        return resultSlotItem.getAmount() < resultSlotItem.getMaxStackSize();
    }

    private boolean contains(int[] array, int value) {
        for (int i : array) {
            if (i == value) {
                return true;
            }
        }
        return false;
    }

}
