package me.ltommi.ashenMenus.menus.magic;

import dev.lone.itemsadder.api.CustomStack;
import dev.triumphteam.gui.builder.item.ItemBuilder;
import dev.triumphteam.gui.guis.Gui;
import dev.triumphteam.gui.guis.GuiItem;
import me.ltommi.ashenMenus.utils.DatabaseManager;
import me.ltommi.ashenMenus.utils.TransmuteRecipe;
import me.ltommi.ashenMenus.menus.MenuUtils;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

public class GemTransmuteMenu {
    private static final int[] ALL_SLOTS = {1,2,3,10,11,12,19,20,21,25};
    private static final int[] INPUT_SLOTS = {1,2,3,10,11,12,19,20,21};
    private static final int RESULT_SLOT = 25;

    private final AtomicBoolean isInProgress = new AtomicBoolean(false);

    private final Player player;
    private DatabaseManager dbManager;
    private final Map<String, TransmuteRecipe> recipes;
    public GemTransmuteMenu(Player player, DatabaseManager dbManager) {
        this.player = player;
        this.dbManager = dbManager;
        this.recipes = generateRecipes();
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

        String key = generateKey(getMenuPattern(clickedInv));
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

        isInProgress.set(true);
    }

    private boolean canInsertResult(Inventory clickedInv, ItemStack resultItem){

        ItemStack RESULT_SLOTItem = clickedInv.getItem(RESULT_SLOT);

        if (MenuUtils.isEmpty(RESULT_SLOTItem)) return true;

        if (!RESULT_SLOTItem.isSimilar(resultItem)) return false;

        return RESULT_SLOTItem.getAmount() < RESULT_SLOTItem.getMaxStackSize();
    }
    

    private String generateKey(Map<Integer, ItemStack> pattern){
        StringBuilder key = new StringBuilder();

        for(ItemStack item : pattern.values()){
            CustomStack stack = CustomStack.byItemStack(item);

            if(stack != null){
                key.append(stack.getNamespacedID());
            }
            else if(MenuUtils.isEmpty(item)){
                key.append("minecraft:").append("air");
            }
            else{
                key.append("minecraft:").append(item.getType().toString().toLowerCase());
            }
            key.append(';');
        }

        return key.toString();
    }

    private Map<Integer, ItemStack> getMenuPattern(Inventory inv){
        Map<Integer, ItemStack> pattern = new LinkedHashMap<>();

        for(int slot : INPUT_SLOTS){
            pattern.put(slot, inv.getItem(slot));
        }

        return pattern;
    }

    private Map<String, TransmuteRecipe> generateRecipes(){
        Map<String,TransmuteRecipe> recipes = new HashMap<>();

        ItemStack uncommonStone = MenuUtils.getCustomItem("ashen_magic:uncommon_stone");
        ItemStack rareStone = MenuUtils.getCustomItem("ashen_magic:rare_stone");
        ItemStack epicStone = MenuUtils.getCustomItem("ashen_magic:epic_stone");
        ItemStack legendaryStone = MenuUtils.getCustomItem("ashen_magic:legendary_stone");
        ItemStack mythicStone = MenuUtils.getCustomItem("ashen_magic:mythic_stone");
        ItemStack scroll = MenuUtils.getCustomItem("ashen_magic:scroll");

        //rare stone pattern
        Map<Integer, ItemStack> pattern = new LinkedHashMap<>();
        pattern.put(1, uncommonStone);
        pattern.put(2, uncommonStone);
        pattern.put(3, uncommonStone);
        pattern.put(10, uncommonStone);
        pattern.put(11, uncommonStone);
        pattern.put(12, uncommonStone);
        pattern.put(19, uncommonStone);
        pattern.put(20, uncommonStone);
        pattern.put(21, uncommonStone);

        recipes.put(generateKey(pattern),new TransmuteRecipe(pattern, rareStone));

        //epic stone pattern
        pattern = new LinkedHashMap<>();
        pattern.put(1, rareStone);
        pattern.put(2, rareStone);
        pattern.put(3, rareStone);
        pattern.put(10, rareStone);
        pattern.put(11, rareStone);
        pattern.put(12, rareStone);
        pattern.put(19, rareStone);
        pattern.put(20, rareStone);
        pattern.put(21, rareStone);

        recipes.put(generateKey(pattern),new TransmuteRecipe(pattern, epicStone));

        //legendary stone pattern
        pattern = new LinkedHashMap<>();
        pattern.put(1, epicStone);
        pattern.put(2, epicStone);
        pattern.put(3, epicStone);
        pattern.put(10, epicStone);
        pattern.put(11, epicStone);
        pattern.put(12, epicStone);
        pattern.put(19, epicStone);
        pattern.put(20, epicStone);
        pattern.put(21, epicStone);

        recipes.put(generateKey(pattern),new TransmuteRecipe(pattern, legendaryStone));

        //mythic stone pattern
        pattern = new LinkedHashMap<>();
        pattern.put(1, legendaryStone);
        pattern.put(2, legendaryStone);
        pattern.put(3, legendaryStone);
        pattern.put(10, legendaryStone);
        pattern.put(11, legendaryStone);
        pattern.put(12, legendaryStone);
        pattern.put(19, legendaryStone);
        pattern.put(20, legendaryStone);
        pattern.put(21, legendaryStone);

        recipes.put(generateKey(pattern),new TransmuteRecipe(pattern, mythicStone));

        //scroll pattern
        pattern = new LinkedHashMap<>();
        pattern.put(1, new ItemStack(Material.PAPER));
        pattern.put(2, new ItemStack(Material.DIAMOND));
        pattern.put(3, new ItemStack(Material.PAPER));
        pattern.put(10, new ItemStack(Material.PAPER));
        pattern.put(11, new ItemStack(Material.BLAZE_ROD));
        pattern.put(12, new ItemStack(Material.PAPER));
        pattern.put(19, new ItemStack(Material.PAPER));
        pattern.put(20, new ItemStack(Material.DIAMOND));
        pattern.put(21, new ItemStack(Material.PAPER));

        recipes.put(generateKey(pattern),new TransmuteRecipe(pattern, scroll));

        return recipes;
    }

}
