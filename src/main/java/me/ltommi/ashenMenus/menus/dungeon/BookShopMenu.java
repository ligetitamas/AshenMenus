package me.ltommi.ashenMenus.menus.dungeon;

import dev.lone.itemsadder.api.FontImages.FontImageWrapper;
import dev.triumphteam.gui.builder.item.ItemBuilder;
import dev.triumphteam.gui.guis.Gui;
import dev.triumphteam.gui.guis.GuiItem;
import me.ltommi.ashenMenus.menus.MenuUtils;
import me.ltommi.ashenMenus.utils.DatabaseManager;
import me.ltommi.ashenMenus.utils.TextFormatter;
import me.ltommi.ashenMenus.utils.WeeklyShopManager;
import me.ltommi.ashenMenus.utils.WeeklyShopManager.EnchantEntry;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;
import su.nightexpress.excellentenchants.api.enchantment.CustomEnchantment;
import su.nightexpress.excellentenchants.enchantment.EnchantRegistry;

import java.util.ArrayList;


public class BookShopMenu {

    private static final int PRICE = 64;
    private final ItemStack currency_item;

    private final Player player;
    private final DatabaseManager dbManager;
    private final ArrayList<WeeklyShopManager.EnchantEntry> weeklyEnchants;

    public BookShopMenu(Player player, DatabaseManager dbManager, ArrayList<WeeklyShopManager.EnchantEntry> weeklyEnchants){
        this.player = player;
        this.dbManager = dbManager;
        this.weeklyEnchants = weeklyEnchants;
        this.currency_item = MenuUtils.getCustomItem("ashen_dungeon:soul_fragment");
    }

    private Gui createMenu(){

        Gui gui = Gui.gui()
                .title(Component.text(":offset_-8::bookshop_gui:"))
                .rows(3)
                .create();

        MenuUtils.lockMenu(gui);

        int startSlot = 10;

        for(int i = 0; i< weeklyEnchants.size(); i++){
            EnchantEntry enchantEntry = weeklyEnchants.get(i);
            CustomEnchantment enchant = EnchantRegistry.getById(enchantEntry.name());
            ItemStack book = generateShopItem(enchantEntry);

            GuiItem bookButton = ItemBuilder.from(book).asGuiItem(event -> {

                if(MenuUtils.isPureLeftClick(event)){
                    sellItem(generatePrice(enchant.getDefinition().getWeight(), enchantEntry.level()), getCustomEnchantBook(enchant,enchantEntry.level()), (Player)event.getWhoClicked());
                }
            });

            gui.setItem(startSlot+i,bookButton);
        }

        return gui;
    }

    public void openMenu(){
        Gui gui = createMenu();
        gui.open(player);
    }

    private ItemStack generateShopItem(EnchantEntry enchantEntry){
        CustomEnchantment enchant = EnchantRegistry.getById(enchantEntry.name());

        ItemStack book = getCustomEnchantBook(enchant, enchantEntry.level());
        ItemMeta bookMeta = book.getItemMeta();

        ArrayList<String> lore = new ArrayList<>();
        lore.add(TextFormatter.Format("&fÁr: "+"&#05aca6"+String.valueOf(generatePrice(enchant.getDefinition().getWeight(),enchantEntry.level()))+"&f"+new FontImageWrapper("ashen_gui:soul_fragment").getString()));
        bookMeta.setLore(lore);
        book.setItemMeta(bookMeta);

        return book;
    }
    private int generatePrice(int weight, int enchantLevel) {

        double raw = (double) PRICE / weight;

        int rounded = (int) (Math.round(raw / 8.0) * 8);

        return rounded * enchantLevel;
    }

    private void sellItem(int price, ItemStack item, Player player){
        if(MenuUtils.hasEnoughItem(currency_item, price, player)){
            MenuUtils.removeItems(currency_item, price, player);
            MenuUtils.transferItem(item, player);

            dbManager.insertShopLog(player.getName(), MenuUtils.generateResultKey(item));
        }
    }

    private ItemStack getCustomEnchantBook(CustomEnchantment custom, int level){

        Enchantment enchantment = custom.getBukkitEnchantment();

        ItemStack book = new ItemStack(Material.ENCHANTED_BOOK);
        EnchantmentStorageMeta bookMeta = (EnchantmentStorageMeta)book.getItemMeta();
        bookMeta.addStoredEnchant(enchantment, level, true);

        book.setItemMeta(bookMeta);

        return book;
    }

}
