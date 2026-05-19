package me.ltommi.menus.magic;

import dev.lone.itemsadder.api.CustomStack;
import dev.triumphteam.gui.builder.item.ItemBuilder;
import dev.triumphteam.gui.guis.Gui;
import dev.triumphteam.gui.guis.GuiItem;
import me.ltommi.ashenMenus.utils.TransmuteRecipe;
import me.ltommi.menus.MenuUtils;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;


public class GemTransmuteMenu {
    private static final int[] INPUT_SLOTS = {1,2,3,10,11,12,19,20,21};
    private static final int RESULT_SLOT = 25;
    private final Player player;
    private final ArrayList<TransmuteRecipe> recipes;
    public GemTransmuteMenu(Player player) {
        this.player = player;
        this.recipes = generateRecipes();
    }

    public Gui createMenu() {
        Gui gui = Gui.gui()
                .title(Component.text(":offset_-8::magic_gem_transmute_gui:"))
                .rows(5)
                .create();

        lockSlots(gui);

        //GENERATE BUTTONS



        //transmute button
        ItemStack transmuteItem = MenuUtils.CreateMenuItem("&#7289daDiscord",10024);
        GuiItem transmuteButton = ItemBuilder.from(transmuteItem).asGuiItem(event -> {
            if(MenuUtils.isPureLeftClick(event)){
                event.setCancelled(true);

                transmute(event.getClickedInventory());
            }
        });

        gui.setItem(7,transmuteButton);

        return gui;
    }

    public void openMenu(){
        Gui gui = createMenu();
        gui.open(player);
    }

    private void lockSlots(Gui gui) {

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
                if(contains(INPUT_SLOTS, finalI) || RESULT_SLOT == finalI){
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

                if (!contains(INPUT_SLOTS,slot)) {
                    event.setCancelled(true);
                    return;
                }
            }
        });
    }

    private void transmute(Inventory clickedInv){

        for(TransmuteRecipe recipe : recipes){
            if(recipe.isMatch(clickedInv)){
                ItemStack resultItem = recipe.getResult();
                if(canInsertResult(clickedInv,resultItem)){
                    recipe.consumeIngredients(clickedInv);

                    if(resultItem.isSimilar(clickedInv.getItem(RESULT_SLOT))){
                        clickedInv.getItem(RESULT_SLOT).setAmount( clickedInv.getItem(RESULT_SLOT).getAmount()+1);
                    }
                    else{
                        clickedInv.setItem(RESULT_SLOT, resultItem);
                    }
                    return;
                }
            }
        }
    }
    private boolean canInsertResult(Inventory clickedInv, ItemStack resultItem){

        ItemStack RESULT_SLOTItem = clickedInv.getItem(RESULT_SLOT);

        if (MenuUtils.isEmpty(RESULT_SLOTItem)) return true;

        if (!RESULT_SLOTItem.isSimilar(resultItem)) return false;

        return RESULT_SLOTItem.getAmount() < RESULT_SLOTItem.getMaxStackSize();
    }

    private boolean contains(int[] array, int value) {
        for (int i : array) {
            if (i == value) {
                return true;
            }
        }
        return false;
    }
    private ItemStack getCustomItem(String itemId){
        CustomStack stack = CustomStack.getInstance(itemId);

        if(stack != null)
        {
            return stack.getItemStack();
        }
        else
        {
            throw new Error("Couldn't load custom item");
        }
    }
    private ArrayList<TransmuteRecipe> generateRecipes(){
        ArrayList<TransmuteRecipe> recipes = new ArrayList<>();

        ItemStack uncommonStone = getCustomItem("ashen_magic:uncommon_stone");
        ItemStack rareStone = getCustomItem("ashen_magic:rare_stone");
        ItemStack epicStone = getCustomItem("ashen_magic:epic_stone");
        ItemStack legendaryStone = getCustomItem("ashen_magic:legendary_stone");
        ItemStack mythicStone = getCustomItem("ashen_magic:mythic_stone");

        //rare stone pattern
        Map<Integer, ItemStack> pattern = new HashMap<>();
        pattern.put(1, uncommonStone);
        pattern.put(2, uncommonStone);
        pattern.put(3, uncommonStone);
        pattern.put(10, uncommonStone);
        pattern.put(11, uncommonStone);
        pattern.put(12, uncommonStone);
        pattern.put(19, uncommonStone);
        pattern.put(20, uncommonStone);
        pattern.put(21, uncommonStone);

        recipes.add(new TransmuteRecipe(pattern, rareStone));


        //epic stone pattern
        pattern = new HashMap<>();
        pattern.put(1, rareStone);
        pattern.put(2, rareStone);
        pattern.put(3, rareStone);
        pattern.put(10, rareStone);
        pattern.put(11, rareStone);
        pattern.put(12, rareStone);
        pattern.put(19, rareStone);
        pattern.put(20, rareStone);
        pattern.put(21, rareStone);

        recipes.add(new TransmuteRecipe(pattern, epicStone));


        //legendary stone pattern
        pattern = new HashMap<>();
        pattern.put(1, epicStone);
        pattern.put(2, epicStone);
        pattern.put(3, epicStone);
        pattern.put(10, epicStone);
        pattern.put(11, epicStone);
        pattern.put(12, epicStone);
        pattern.put(19, epicStone);
        pattern.put(20, epicStone);
        pattern.put(21, epicStone);

        recipes.add(new TransmuteRecipe(pattern, legendaryStone));


        //mythic stone pattern
        pattern = new HashMap<>();
        pattern.put(1, legendaryStone);
        pattern.put(2, legendaryStone);
        pattern.put(3, legendaryStone);
        pattern.put(10, legendaryStone);
        pattern.put(11, legendaryStone);
        pattern.put(12, legendaryStone);
        pattern.put(19, legendaryStone);
        pattern.put(20, legendaryStone);
        pattern.put(21, legendaryStone);

        recipes.add(new TransmuteRecipe(pattern, mythicStone));

        return recipes;
    }

}
