package me.ltommi.ashenMenus.menus.dungeon;

import dev.triumphteam.gui.builder.item.ItemBuilder;
import dev.triumphteam.gui.guis.Gui;
import dev.triumphteam.gui.guis.GuiItem;
import me.ltommi.ashenMenus.menus.MenuUtils;
import me.ltommi.ashenMenus.utils.DatabaseManager;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;


public class BookShopMenu {

    private final ItemStack currency_item;

    private final Player player;
    private final DatabaseManager dbManager;

    public BookShopMenu(Player player, DatabaseManager dbManager){
        this.player = player;
        this.dbManager = dbManager;
        this.currency_item = MenuUtils.getCustomItem("ashen_magic:uncommon_stone");
    }

    private Gui createMenu(){

        Gui gui = Gui.gui()
                .title(Component.text(":offset_-8::dungeon_book_shop_gui:"))
                .rows(4)
                .create();

        MenuUtils.lockMenu(gui);

        ItemStack dirt = new ItemStack(Material.DIRT);
        GuiItem dirtButton = ItemBuilder.from(dirt).asGuiItem(event -> {
            if(MenuUtils.isPureLeftClick(event)) sellItem(20, dirt, (Player)event.getWhoClicked());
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
        }
    }

}
