package me.ltommi.ashenMenus.utils;

import dev.triumphteam.gui.guis.Gui;
import me.ltommi.ashenMenus.menus.MenuUtils;
import net.kyori.adventure.text.Component;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class UpgradeRecipe {
    private final Map<Integer, ItemStack> inputs;
    private final ItemStack result;

    public UpgradeRecipe(Map<Integer, ItemStack> inputs, ItemStack result) {
        this.inputs = inputs;
        this.result = result;
    }

    public void consumeIngredientsGradually(Plugin plugin, Gui gui, Player player, int delayTicks, Runnable onFinish) {

        List<Integer> slotOrder = List.of(2, 13, 31, 38, 27, 9, 20);

        new BukkitRunnable() {

            private int index = 0;
            private final Iterator<Integer> iterator = slotOrder.iterator();
            private Gui guiasd = gui;

            @Override
            public void run() {

                while (iterator.hasNext()) {

                    int slot = iterator.next();
                    index++;

                    if (!inputs.containsKey(slot)) {
                        continue;
                    }

                    ItemStack item = gui.getInventory().getItem(slot);

                    if (MenuUtils.isEmpty(item)) {
                        continue;
                    }

                    item.setAmount(item.getAmount() - 1);

                    double r = ThreadLocalRandom.current().nextDouble(0.8,1.2);

                    if(index == 7){
                        player.playSound(player.getLocation(), Sound.ENTITY_ITEM_PICKUP, 0.4f, (float)r);
                        saveGui(player, guiasd.getInventory());
                        gui.updateTitle(Component.text(":offset_-8::magic_book_upgrade_gui6:"));
                        restoreGui(player, guiasd.getInventory());
                    }
                    else{
                        player.playSound(player.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_RESONATE, 0.4f, (float)r);
                        saveGui(player, guiasd.getInventory());
                        gui.updateTitle(Component.text(":offset_-8::magic_book_upgrade_gui"+index+":"));
                        restoreGui(player, guiasd.getInventory());
                    }
                    return;
                }

                cancel();
                saveGui(player, guiasd.getInventory());
                gui.updateTitle(Component.text(":offset_-8::magic_book_upgrade_gui:"));
                restoreGui(player, guiasd.getInventory());
                onFinish.run();
            }

        }.runTaskTimer(plugin, 0L, delayTicks);
    }

    private final Map<UUID, ItemStack[]> guiCache = new HashMap<>();

    public void saveGui(Player player, Inventory inv) {
        guiCache.put(player.getUniqueId(), inv.getContents());
    }

    public void restoreGui(Player player, Inventory inv) {

        ItemStack[] contents = guiCache.get(player.getUniqueId());

        if (contents == null) return;

        inv.setContents(contents);
    }

    public ItemStack getResult() {
        return result.clone();
    }

}
