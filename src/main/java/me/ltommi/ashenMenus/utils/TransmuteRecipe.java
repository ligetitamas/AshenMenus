package me.ltommi.ashenMenus.utils;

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

    public boolean isMatch(Inventory inv) {

        for (Map.Entry<Integer, ItemStack> entry : inputs.entrySet()) {

            int slot = entry.getKey();
            ItemStack required = entry.getValue();
            ItemStack actual = inv.getItem(slot);

            if (!required.isSimilar(actual)) {
                return false;
            }
        }

        return true;
    }
    public void consumeIngredients(Inventory inv){
        for (Map.Entry<Integer, ItemStack> entry : inputs.entrySet()) {

            int slot = entry.getKey();
            ItemStack slotItem = inv.getItem(slot);
            slotItem.setAmount(slotItem.getAmount()-1);
        }
    }

    public ItemStack getResult() {
        return result.clone();
    }

}