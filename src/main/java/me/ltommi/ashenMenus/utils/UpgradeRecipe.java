package me.ltommi.ashenMenus.utils;

import me.ltommi.ashenMenus.menus.MenuUtils;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class UpgradeRecipe {
    private final Map<Integer, ItemStack> inputs;
    private final ItemStack result;

    public UpgradeRecipe(Map<Integer, ItemStack> inputs, ItemStack result) {
        this.inputs = inputs;
        this.result = result;
    }

    public void consumeIngredients(Inventory inv){
        for (Map.Entry<Integer, ItemStack> entry : inputs.entrySet()) {

            int slot = entry.getKey();
            ItemStack slotItem = inv.getItem(slot);
            if(!MenuUtils.isEmpty(slotItem)) slotItem.setAmount(slotItem.getAmount()-1);

        }
    }

    public void consumeIngredientsGradually(Plugin plugin, Player player, Inventory inv, int delayTicks, Runnable onFinish) {

        List<Map.Entry<Integer, ItemStack>> patternItems = new ArrayList<>(inputs.entrySet());

        new BukkitRunnable() {

            Iterator<Map.Entry<Integer, ItemStack>> iterator =
                    inputs.entrySet().iterator();

            @Override
            public void run() {

                while (iterator.hasNext()) {

                    Map.Entry<Integer, ItemStack> entry = iterator.next();

                    int slot = entry.getKey();
                    ItemStack item = inv.getItem(slot);

                    if (MenuUtils.isEmpty(item)) {
                        continue;
                    }

                    item.setAmount(item.getAmount() - 1);

                    player.playSound(player.getLocation(),
                            Sound.ENTITY_EXPERIENCE_ORB_PICKUP,
                            0.6f,
                            1.4f);

                    return;
                }

                cancel();
                onFinish.run();
            }
        }.runTaskTimer(plugin, 0L, delayTicks);
    }

    public ItemStack getResult() {
        return result.clone();
    }

}
