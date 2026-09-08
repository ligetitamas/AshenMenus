package me.ltommi.ashenMenus.menus.magic;

import dev.lone.itemsadder.api.CustomStack;
import me.ltommi.ashenCore.AshenCore;
import me.ltommi.ashenCore.modules.ExcellentCratesHelper;
import me.ltommi.ashenMenus.menus.MenuUtils;
import me.ltommi.ashenMenus.utils.TransmuteRecipe;
import me.ltommi.ashenMenus.utils.UpgradeRecipe;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class MagicUtils {

    private static final int[] TRANSMUTE_RECIPE_SLOTS = {
            10, 11, 12,
            19, 20, 21,
            28, 29, 30
    };

    private static void createTierOneRecipe(Map<String, UpgradeRecipe> recipes, ItemStack gem, Enchantment enchantment, int level){
        Map<Integer, ItemStack> pattern = new LinkedHashMap<>();

        pattern.put(2, gem);
        pattern.put(9, new ItemStack(Material.AIR));
        pattern.put(13, new ItemStack(Material.AIR));
        pattern.put(27, new ItemStack(Material.AIR));
        pattern.put(31, new ItemStack(Material.AIR));
        pattern.put(38, gem);

        pattern.put(20, MenuUtils.createEnchantedBook(enchantment,level-1));

        ItemStack resultBook = MenuUtils.createEnchantedBook(enchantment,level);

        recipes.put(generateKey(pattern),new UpgradeRecipe(pattern, resultBook));
    }

    private static void createTierTwoRecipe(Map<String, UpgradeRecipe> recipes, ItemStack gem, Enchantment enchantment, int level){
        Map<Integer, ItemStack> pattern = new LinkedHashMap<>();

        pattern.put(2,new ItemStack(Material.AIR));
        pattern.put(9, gem);
        pattern.put(13, gem);
        pattern.put(27, gem);
        pattern.put(31, gem);
        pattern.put(38, new ItemStack(Material.AIR));

        pattern.put(20, MenuUtils.createEnchantedBook(enchantment,level-1));

        ItemStack resultBook = MenuUtils.createEnchantedBook(enchantment,level);

        recipes.put(generateKey(pattern),new UpgradeRecipe(pattern, resultBook));
    }

    private static void createTierThreeRecipe(Map<String, UpgradeRecipe> recipes, ItemStack gem, Enchantment enchantment, int level){
        Map<Integer, ItemStack> pattern = new LinkedHashMap<>();

        pattern.put(2,gem);
        pattern.put(9, gem);
        pattern.put(13, gem);
        pattern.put(27, gem);
        pattern.put(31, gem);
        pattern.put(38, gem);

        pattern.put(20, MenuUtils.createEnchantedBook(enchantment,level-1));

        ItemStack resultBook = MenuUtils.createEnchantedBook(enchantment,level);

        recipes.put(generateKey(pattern),new UpgradeRecipe(pattern, resultBook));
    }

    public static String generateKey(Map<Integer, ItemStack> pattern){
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

    public static Map<String, UpgradeRecipe> generateBookUpgradeRecipes(){
        Map<String, UpgradeRecipe> recipes = new HashMap<>();

        ItemStack uncommonStone = MenuUtils.getCustomItem("ashen_magic:uncommon_stone");
        ItemStack rareStone = MenuUtils.getCustomItem("ashen_magic:rare_stone");
        ItemStack epicStone = MenuUtils.getCustomItem("ashen_magic:epic_stone");
        ItemStack legendaryStone = MenuUtils.getCustomItem("ashen_magic:legendary_stone");
        ItemStack mythicStone = MenuUtils.getCustomItem("ashen_magic:mythic_stone");

        //SLOTS: 2,9,13,27,31,38 BOOK: 20

        createTierOneRecipe(recipes, mythicStone, Enchantment.SHARPNESS, 6);
        createTierTwoRecipe(recipes, mythicStone, Enchantment.SHARPNESS, 7);

        createTierOneRecipe(recipes, epicStone, Enchantment.SMITE, 6);
        createTierTwoRecipe(recipes, epicStone, Enchantment.SMITE, 7);

        createTierOneRecipe(recipes, rareStone, Enchantment.BANE_OF_ARTHROPODS, 6);
        createTierTwoRecipe(recipes, rareStone, Enchantment.BANE_OF_ARTHROPODS, 7);
        createTierThreeRecipe(recipes, rareStone, Enchantment.BANE_OF_ARTHROPODS, 8);

        createTierTwoRecipe(recipes, legendaryStone, Enchantment.LOOTING, 4);
        createTierThreeRecipe(recipes, legendaryStone, Enchantment.LOOTING, 5);

        createTierOneRecipe(recipes, epicStone, Enchantment.SWEEPING_EDGE, 4);
        createTierTwoRecipe(recipes, epicStone, Enchantment.SWEEPING_EDGE, 5);

        createTierTwoRecipe(recipes, mythicStone, Enchantment.POWER, 6);
        createTierThreeRecipe(recipes, mythicStone, Enchantment.POWER, 7);

        createTierOneRecipe(recipes, epicStone, Enchantment.PUNCH, 3);
        createTierTwoRecipe(recipes, epicStone, Enchantment.PUNCH, 4);
        createTierThreeRecipe(recipes, epicStone, Enchantment.PUNCH, 5);

        createTierOneRecipe(recipes, mythicStone, Enchantment.PROTECTION, 5);
        createTierTwoRecipe(recipes, mythicStone, Enchantment.PROTECTION, 6);
        createTierThreeRecipe(recipes, mythicStone, Enchantment.PROTECTION, 7);

        createTierOneRecipe(recipes, epicStone, Enchantment.FIRE_PROTECTION, 5);
        createTierTwoRecipe(recipes, epicStone, Enchantment.FIRE_PROTECTION, 6);
        createTierThreeRecipe(recipes, epicStone, Enchantment.FIRE_PROTECTION, 7);

        createTierOneRecipe(recipes, uncommonStone, Enchantment.BLAST_PROTECTION, 5);
        createTierTwoRecipe(recipes, uncommonStone, Enchantment.BLAST_PROTECTION, 6);
        createTierThreeRecipe(recipes, uncommonStone, Enchantment.BLAST_PROTECTION, 7);

        createTierOneRecipe(recipes, rareStone, Enchantment.PROJECTILE_PROTECTION, 5);
        createTierTwoRecipe(recipes, rareStone, Enchantment.PROJECTILE_PROTECTION, 6);
        createTierThreeRecipe(recipes, rareStone, Enchantment.PROJECTILE_PROTECTION, 7);

        createTierTwoRecipe(recipes, legendaryStone, Enchantment.THORNS, 4);
        createTierThreeRecipe(recipes, legendaryStone, Enchantment.THORNS, 5);

        createTierOneRecipe(recipes, epicStone, Enchantment.RESPIRATION, 4);
        createTierTwoRecipe(recipes, epicStone, Enchantment.RESPIRATION, 5);

        createTierOneRecipe(recipes, legendaryStone, Enchantment.FEATHER_FALLING, 5);
        createTierTwoRecipe(recipes, legendaryStone, Enchantment.FEATHER_FALLING, 6);
        createTierThreeRecipe(recipes, legendaryStone, Enchantment.FEATHER_FALLING, 7);

        createTierOneRecipe(recipes, mythicStone, Enchantment.EFFICIENCY, 6);
        createTierTwoRecipe(recipes, mythicStone, Enchantment.EFFICIENCY, 7);
        createTierThreeRecipe(recipes, mythicStone, Enchantment.EFFICIENCY, 8);

        createTierTwoRecipe(recipes, legendaryStone, Enchantment.FORTUNE, 4);
        createTierThreeRecipe(recipes, legendaryStone, Enchantment.FORTUNE, 5);

        createTierTwoRecipe(recipes, legendaryStone, Enchantment.LUCK_OF_THE_SEA, 4);
        createTierThreeRecipe(recipes, legendaryStone, Enchantment.LUCK_OF_THE_SEA, 5);

        createTierOneRecipe(recipes, epicStone, Enchantment.LURE, 4);
        createTierTwoRecipe(recipes, epicStone, Enchantment.LURE, 5);

        createTierOneRecipe(recipes, rareStone, Enchantment.DEPTH_STRIDER, 4);
        createTierTwoRecipe(recipes, rareStone, Enchantment.DEPTH_STRIDER, 5);

        createTierTwoRecipe(recipes, legendaryStone, Enchantment.UNBREAKING, 4);
        createTierThreeRecipe(recipes, legendaryStone, Enchantment.UNBREAKING, 5);

        return recipes;
    }

    public static Map<String, TransmuteRecipe> generateTransmuteRecipes(){
        Map<String,TransmuteRecipe> recipes = new HashMap<>();

        ItemStack uncommonStone = MenuUtils.getCustomItem("ashen_magic:uncommon_stone");
        ItemStack rareStone = MenuUtils.getCustomItem("ashen_magic:rare_stone");
        ItemStack epicStone = MenuUtils.getCustomItem("ashen_magic:epic_stone");
        ItemStack legendaryStone = MenuUtils.getCustomItem("ashen_magic:legendary_stone");
        ItemStack mythicStone = MenuUtils.getCustomItem("ashen_magic:mythic_stone");
        ItemStack scroll = MenuUtils.getCustomItem("ashen_magic:scroll");
        ItemStack keyFragment = MenuUtils.getCustomItem("ashen_dungeon:key_fragment");
        ItemStack dungeonKey = ExcellentCratesHelper.getKey("dungeon_key");

        //rare stone pattern
        Map<Integer, ItemStack> pattern = new LinkedHashMap<>();
        pattern.put(TRANSMUTE_RECIPE_SLOTS[0], uncommonStone);
        pattern.put(TRANSMUTE_RECIPE_SLOTS[1], uncommonStone);
        pattern.put(TRANSMUTE_RECIPE_SLOTS[2], uncommonStone);
        pattern.put(TRANSMUTE_RECIPE_SLOTS[3], uncommonStone);
        pattern.put(TRANSMUTE_RECIPE_SLOTS[4], uncommonStone);
        pattern.put(TRANSMUTE_RECIPE_SLOTS[5], uncommonStone);
        pattern.put(TRANSMUTE_RECIPE_SLOTS[6], uncommonStone);
        pattern.put(TRANSMUTE_RECIPE_SLOTS[7], uncommonStone);
        pattern.put(TRANSMUTE_RECIPE_SLOTS[8], uncommonStone);
       

        recipes.put(generateKey(pattern),new TransmuteRecipe(pattern, rareStone));

        //epic stone pattern
        pattern = new LinkedHashMap<>();
        pattern.put(TRANSMUTE_RECIPE_SLOTS[0], rareStone);
        pattern.put(TRANSMUTE_RECIPE_SLOTS[1], rareStone);
        pattern.put(TRANSMUTE_RECIPE_SLOTS[2], rareStone);
        pattern.put(TRANSMUTE_RECIPE_SLOTS[3], rareStone);
        pattern.put(TRANSMUTE_RECIPE_SLOTS[4], rareStone);
        pattern.put(TRANSMUTE_RECIPE_SLOTS[5], rareStone);
        pattern.put(TRANSMUTE_RECIPE_SLOTS[6], rareStone);
        pattern.put(TRANSMUTE_RECIPE_SLOTS[7], rareStone);
        pattern.put(TRANSMUTE_RECIPE_SLOTS[8], rareStone);

        recipes.put(generateKey(pattern),new TransmuteRecipe(pattern, epicStone));

        //legendary stone pattern
        pattern = new LinkedHashMap<>();
        pattern.put(TRANSMUTE_RECIPE_SLOTS[0], epicStone);
        pattern.put(TRANSMUTE_RECIPE_SLOTS[1], epicStone);
        pattern.put(TRANSMUTE_RECIPE_SLOTS[2], epicStone);
        pattern.put(TRANSMUTE_RECIPE_SLOTS[3], epicStone);
        pattern.put(TRANSMUTE_RECIPE_SLOTS[4], epicStone);
        pattern.put(TRANSMUTE_RECIPE_SLOTS[5], epicStone);
        pattern.put(TRANSMUTE_RECIPE_SLOTS[6], epicStone);
        pattern.put(TRANSMUTE_RECIPE_SLOTS[7], epicStone);
        pattern.put(TRANSMUTE_RECIPE_SLOTS[8], epicStone);

        recipes.put(generateKey(pattern),new TransmuteRecipe(pattern, legendaryStone));

        //mythic stone pattern
        pattern = new LinkedHashMap<>();
        pattern.put(TRANSMUTE_RECIPE_SLOTS[0], legendaryStone);
        pattern.put(TRANSMUTE_RECIPE_SLOTS[1], legendaryStone);
        pattern.put(TRANSMUTE_RECIPE_SLOTS[2], legendaryStone);
        pattern.put(TRANSMUTE_RECIPE_SLOTS[3], legendaryStone);
        pattern.put(TRANSMUTE_RECIPE_SLOTS[4], legendaryStone);
        pattern.put(TRANSMUTE_RECIPE_SLOTS[5], legendaryStone);
        pattern.put(TRANSMUTE_RECIPE_SLOTS[6], legendaryStone);
        pattern.put(TRANSMUTE_RECIPE_SLOTS[7], legendaryStone);
        pattern.put(TRANSMUTE_RECIPE_SLOTS[8], legendaryStone);

        recipes.put(generateKey(pattern),new TransmuteRecipe(pattern, mythicStone));

        //scroll pattern
        pattern = new LinkedHashMap<>();
        pattern.put(TRANSMUTE_RECIPE_SLOTS[0], new ItemStack(Material.PAPER));
        pattern.put(TRANSMUTE_RECIPE_SLOTS[1], new ItemStack(Material.DIAMOND));
        pattern.put(TRANSMUTE_RECIPE_SLOTS[2], new ItemStack(Material.PAPER));
        pattern.put(TRANSMUTE_RECIPE_SLOTS[3], new ItemStack(Material.PAPER));
        pattern.put(TRANSMUTE_RECIPE_SLOTS[4], new ItemStack(Material.BLAZE_ROD));
        pattern.put(TRANSMUTE_RECIPE_SLOTS[5], new ItemStack(Material.PAPER));
        pattern.put(TRANSMUTE_RECIPE_SLOTS[6], new ItemStack(Material.PAPER));
        pattern.put(TRANSMUTE_RECIPE_SLOTS[7], new ItemStack(Material.DIAMOND));
        pattern.put(TRANSMUTE_RECIPE_SLOTS[8], new ItemStack(Material.PAPER));

        recipes.put(generateKey(pattern),new TransmuteRecipe(pattern, scroll));

        //dungeon crate key pattern
        pattern = new LinkedHashMap<>();
        pattern.put(TRANSMUTE_RECIPE_SLOTS[0], keyFragment);
        pattern.put(TRANSMUTE_RECIPE_SLOTS[1], keyFragment);
        pattern.put(TRANSMUTE_RECIPE_SLOTS[2], new ItemStack(Material.AIR));
        pattern.put(TRANSMUTE_RECIPE_SLOTS[3], keyFragment);
        pattern.put(TRANSMUTE_RECIPE_SLOTS[4], keyFragment);
        pattern.put(TRANSMUTE_RECIPE_SLOTS[5], new ItemStack(Material.AIR));
        pattern.put(TRANSMUTE_RECIPE_SLOTS[6], keyFragment);
        pattern.put(TRANSMUTE_RECIPE_SLOTS[7], new ItemStack(Material.AIR));
        pattern.put(TRANSMUTE_RECIPE_SLOTS[8], new ItemStack(Material.AIR));

        recipes.put(generateKey(pattern),new TransmuteRecipe(pattern, dungeonKey));

        return recipes;
    }
}
