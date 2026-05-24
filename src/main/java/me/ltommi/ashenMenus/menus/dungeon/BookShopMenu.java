package me.ltommi.ashenMenus.menus.dungeon;

import dev.triumphteam.gui.builder.item.ItemBuilder;
import dev.triumphteam.gui.guis.Gui;
import dev.triumphteam.gui.guis.GuiItem;
import me.ltommi.ashenMenus.menus.MenuUtils;
import me.ltommi.ashenMenus.utils.DatabaseManager;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import su.nightexpress.excellentenchants.api.enchantment.CustomEnchantment;
import su.nightexpress.excellentenchants.enchantment.EnchantRegistry;

import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;


public class BookShopMenu {

    private final ItemStack currency_item;

    private final Player player;
    private final DatabaseManager dbManager;
    private final CustomEnchantment weeklyEnchant;

    public BookShopMenu(Player player, DatabaseManager dbManager, CustomEnchantment weeklyEnchant){
        this.player = player;
        this.dbManager = dbManager;
        this.weeklyEnchant = weeklyEnchant;
        this.currency_item = MenuUtils.getCustomItem("ashen_magic:uncommon_stone");
    }

    private Gui createMenu(){

        Gui gui = Gui.gui()
                .title(Component.text(":offset_-8::dungeon_book_shop_gui:"))
                .rows(4)
                .create();

        MenuUtils.lockMenu(gui);

        ItemStack book = getCustomEnchantBook(weeklyEnchant,2);
        GuiItem dirtButton = ItemBuilder.from(book).asGuiItem(event -> {
            if(MenuUtils.isPureLeftClick(event)) sellItem(20, book, (Player)event.getWhoClicked());
        });

        gui.setItem(1,dirtButton);

        return gui;
    }

    public void openMenu(){
        Gui gui = createMenu();
        gui.open(player);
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
        bookMeta.addEnchant(enchantment, level, true);

        book.setItemMeta(bookMeta);

        return book;
    }

}
