package me.ltommi.ashenMenus.utils;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import su.nightexpress.excellentenchants.api.enchantment.CustomEnchantment;
import su.nightexpress.excellentenchants.enchantment.EnchantRegistry;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public class WeeklyShopManager {

    public record EnchantEntry(String name, int level) {}

    private ArrayList<EnchantEntry> weeklyEnchants;

    public WeeklyShopManager(){
        this.weeklyEnchants = new ArrayList<>();
    }

    public void loadWeeklyList(){
        YamlConfiguration config = ConfigLoader.load("weekly_books");

        if(isResetTime(config)){
            for (int i = 0; i < 7; i++) {

                CustomEnchantment picked;

                do {
                    picked = pickWeightedEnchant();
                } while (containsEnchant(weeklyEnchants, picked.getId()));

                int rand = ThreadLocalRandom.current().nextInt(1, picked.getDefinition().getMaxLevel()+1);
                weeklyEnchants.add( new EnchantEntry(picked.getId(), rand));
            }

            config.set("enchants", weeklyEnchants.stream()
                    .map(e -> Map.of(
                            "id", e.name(),
                            "level", e.level()
                    ))
                    .toList()
            );
            ConfigLoader.save(config, "weekly_books");
        }
        else{
            List<EnchantEntry> enchants = config.getMapList("enchants").stream()
                    .map(map -> {
                        String id = String.valueOf(map.get("id"));
                        int level = Integer.parseInt(String.valueOf(map.get("level")));

                        return new EnchantEntry(id, level);
                    })
                    .toList();

            for(EnchantEntry enchant : enchants){
                weeklyEnchants.add(enchant);
            }
        }
    }

    private boolean isResetTime(YamlConfiguration config){
        String raw = config.getString("next-reset");

        if (raw == null || raw.isEmpty()) {
            setNextResetTime(config);

            return true;
        }

        LocalDateTime nextReset = LocalDateTime.parse(raw);

        if (LocalDateTime.now().isAfter(nextReset)) {
           setNextResetTime(config);

            return true;
        }

        return false;
    }

    private void setNextResetTime(YamlConfiguration config){
        String nextResetTime = LocalDateTime.now().plusWeeks(1).truncatedTo(ChronoUnit.HOURS).toString();
        Bukkit.getLogger().info("Setting next reset time to: "+nextResetTime);
        config.set("next-reset", nextResetTime);
        ConfigLoader.save(config, "weekly_books");
    }

    private CustomEnchantment pickWeightedEnchant() {

        Set<CustomEnchantment> customs = EnchantRegistry.getRegistered();

        int totalWeight = 0;

        for (CustomEnchantment enchant : customs) {
            totalWeight += enchant.getDefinition().getWeight();
        }

        int random = ThreadLocalRandom.current().nextInt(totalWeight);

        int current = 0;

        for (CustomEnchantment enchant : customs) {

            current += enchant.getDefinition().getWeight();

            if (random < current) {
                return enchant;
            }
        }
        CustomEnchantment[] array = {};
        array = customs.toArray(array);

        random = ThreadLocalRandom.current().nextInt(0, array.length-1);

        return array[random];
    }

    public ArrayList<EnchantEntry> getWeeklyEnchants() {
        return weeklyEnchants;
    }

    private boolean containsEnchant(List<EnchantEntry> list, String name) {
        return list.stream()
                .anyMatch(e -> e.name().equalsIgnoreCase(name));
    }
}
