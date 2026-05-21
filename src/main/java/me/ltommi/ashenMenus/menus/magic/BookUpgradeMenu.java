package me.ltommi.ashenMenus.menus.magic;

import dev.lone.itemsadder.api.CustomStack;
import dev.triumphteam.gui.builder.item.ItemBuilder;
import dev.triumphteam.gui.guis.Gui;
import dev.triumphteam.gui.guis.GuiItem;
import me.ltommi.ashenMenus.menus.MenuUtils;
import me.ltommi.ashenMenus.utils.DatabaseManager;
import me.ltommi.ashenMenus.utils.UpgradeRecipe;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

public class BookUpgradeMenu {

    private static final int [] ALL_SLOTS = {2,9,13,20,24,26,27,31,38};
    private static final int[] GEM_SLOTS = {2,9,13,27,31,38};
    private static final int BOOK_SLOT = 20;
    private static final int SCROLL_SLOT = 24;
    private static final int RESULT_SLOT = 26;

    private AtomicBoolean isInProgress = new AtomicBoolean(false);

    private final Map<String, UpgradeRecipe> recipes;

    private final Player player;
    private DatabaseManager dbManager;

    public BookUpgradeMenu(Player player, DatabaseManager dbManager){
        this.player = player;
        this.dbManager = dbManager;
        this.recipes = generateRecipes();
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

        String key = generateKey(getMenuPattern(clickedInv));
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
            else if(item.getType()== Material.ENCHANTED_BOOK){
                EnchantmentStorageMeta meta = (EnchantmentStorageMeta) item.getItemMeta();

                Map<Enchantment, Integer> enchants = meta.getStoredEnchants();

                if(enchants.size() != 1){
                    key.append("enchant_book:").append("invalid");
                }
                else{
                    Map.Entry<Enchantment, Integer> enchant = enchants.entrySet().iterator().next();
                    key.append("enchant_book:").append(enchant.getKey().getKey()).append(enchant.getValue());
                }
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

        for(int slot : GEM_SLOTS){
            pattern.put(slot, inv.getItem(slot));
        }
        pattern.put(BOOK_SLOT, inv.getItem(BOOK_SLOT));

        return pattern;
    }

    private Map<String, UpgradeRecipe> generateRecipes(){
        Map<String, UpgradeRecipe> recipes = new HashMap<>();

        ItemStack uncommonStone = MenuUtils.getCustomItem("ashen_magic:uncommon_stone");

        //SLOTS: 2,9,13,27,31,38 BOOK: 20

        //eff 2 recipe
        Map<Integer, ItemStack> pattern = new LinkedHashMap<>();
        pattern.put(2, uncommonStone);
        pattern.put(9, new ItemStack(Material.AIR));
        pattern.put(13, new ItemStack(Material.AIR));
        pattern.put(27, new ItemStack(Material.AIR));
        pattern.put(31, new ItemStack(Material.AIR));
        pattern.put(38, uncommonStone);

        pattern.put(20, MenuUtils.createEnchantedBook(Enchantment.EFFICIENCY,1));

        ItemStack resultBook = MenuUtils.createEnchantedBook(Enchantment.EFFICIENCY,2);

        recipes.put(generateKey(pattern),new UpgradeRecipe(pattern, resultBook));

        return recipes;
    }
}
