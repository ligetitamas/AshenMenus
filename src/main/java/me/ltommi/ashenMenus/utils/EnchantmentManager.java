package me.ltommi.ashenMenus.utils;

import net.kyori.adventure.text.event.ClickEvent;
import org.bukkit.Bukkit;
import su.nightexpress.excellentenchants.api.enchantment.CustomEnchantment;
import su.nightexpress.excellentenchants.enchantment.EnchantRegistry;

import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public class EnchantmentManager {
    private CustomEnchantment weeklyEnchant;

    public void pickWeightedEnchant() {

        Set<CustomEnchantment> customs = EnchantRegistry.getRegistered();
        int totalWeight = 0;

        for (CustomEnchantment enchant : customs) {
            totalWeight += enchant.getDefinition().getWeight();
        }

        int random = ThreadLocalRandom.current().nextInt(totalWeight);
        Bukkit.getLogger().info(String.valueOf(random));
        Bukkit.getLogger().info(String.valueOf(totalWeight));

        int current = 0;

        for (CustomEnchantment enchant : customs) {

            current += enchant.getDefinition().getWeight();

            if (random < current) {
                weeklyEnchant = enchant;
            }
        }
        CustomEnchantment[] array = {};
        array = customs.toArray(array);

        random = ThreadLocalRandom.current().nextInt(0, array.length-1);

        weeklyEnchant = array[random]; // fallback
    }

    public CustomEnchantment getWeeklyEnchant() {
        return weeklyEnchant;
    }
}
