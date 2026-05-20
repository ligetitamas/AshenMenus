package me.ltommi.ashenMenus.utils;

import me.ltommi.ashenMenus.menus.MenuUtils;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

public class TransmuteRecipe {

    private final Map<Integer, ItemStack> inputs;
    private final ItemStack result;

    public TransmuteRecipe(Map<Integer, ItemStack> inputs, ItemStack result) {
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

    public ItemStack getResult() {
        return result.clone();
    }

}