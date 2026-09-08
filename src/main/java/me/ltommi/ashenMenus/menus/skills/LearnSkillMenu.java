package me.ltommi.ashenMenus.menus.skills;

import dev.triumphteam.gui.builder.item.ItemBuilder;
import dev.triumphteam.gui.guis.Gui;
import dev.triumphteam.gui.guis.GuiItem;
import me.ltommi.ashenCore.modules.IAHelper;
import me.ltommi.ashenCore.modules.PAPIParser;
import me.ltommi.ashenCore.modules.TextFormatter;
import me.ltommi.ashenMenus.menus.MenuUtils;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class LearnSkillMenu {
    private final Player player;
    public LearnSkillMenu(Player player) {
        this.player = player;
    }

    public Gui CreateMenu() {
        Gui gui = Gui.gui()
                .title(Component.text(":offset_-8::skill_levelup_gui:"))
                .rows(5)
                .create();

        gui.setDefaultClickAction(event -> {
            event.setCancelled(true);
        });

        gui.setItem(12, CreateLevelUpButton(player, "&bÍjászat &3%auraskills_archery%", Material.BOW, "skills skill addlevel {player} archery 1"));
        gui.setItem(13, CreateLevelUpButton(player, "&bHarc &3%auraskills_fighting%", Material.IRON_SWORD, "skills skill addlevel {player} fighting 1"));
        gui.setItem(14, CreateLevelUpButton(player, "&bVédekezés &3%auraskills_defense%", Material.CHAINMAIL_CHESTPLATE, "skills skill addlevel {player} defense 1"));
        gui.setItem(20, CreateLevelUpButton(player, "&bFöldművelés &3%auraskills_farming%", Material.IRON_HOE, "skills skill addlevel {player} farming 1"));
        gui.setItem(21, CreateLevelUpButton(player, "&bGyűjtögetés &3%auraskills_foraging%", Material.IRON_AXE, "skills skill addlevel {player} foraging 1"));
        gui.setItem(22, CreateLevelUpButton(player, "&bBányászat &3%auraskills_mining%", Material.IRON_PICKAXE, "skills skill addlevel {player} mining 1"));
        gui.setItem(23, CreateLevelUpButton(player, "&bHorgászat &3%auraskills_fishing%", Material.FISHING_ROD, "skills skill addlevel {player} fishing 1"));
        gui.setItem(24, CreateLevelUpButton(player, "&bFöldmunka &3%auraskills_excavation%", Material.IRON_SHOVEL, "skills skill addlevel {player} excavation 1"));
        gui.setItem(30, CreateLevelUpButton(player, "&bFürgeség &3%auraskills_agility%", Material.FEATHER, "skills skill addlevel {player} agility 1"));
        gui.setItem(31, CreateLevelUpButton(player, "&bAlkímia &3%auraskills_alchemy%", Material.POTION, "skills skill addlevel {player} alchemy 1"));
        gui.setItem(32, CreateLevelUpButton(player, "&bVarázslás &3%auraskills_enchanting%", Material.ENCHANTING_TABLE, "skills skill addlevel {player} enchanting 1"));
        return gui;
    }

    public void openMenu(){
        Gui gui = CreateMenu();
        gui.open(player);
    }

    private GuiItem CreateLevelUpButton(Player player, String name, Material material, String command){
        CommandSender console = Bukkit.getServer().getConsoleSender();
        String parsedCommand = command.replace("{player}", player.getName());
        ItemStack scroll = IAHelper.getItem("ashen_misc:scroll_of_mastery");

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName(PAPIParser.parse(player, TextFormatter.Format(name)));

        List<String> lore = new ArrayList<>();
        lore.add(TextFormatter.Format("&aBal klikk a fejlesztéshez"));

        meta.setLore(lore);
        item.setItemMeta(meta);

        GuiItem button = ItemBuilder.from(item).asGuiItem(event -> {

            if(MenuUtils.isPureLeftClick(event)){

                if(player.getInventory().containsAtLeast(scroll, 1)){
                    player.getInventory().removeItem(scroll);
                    Bukkit.dispatchCommand(console,parsedCommand);
                    player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP,1,1);

                    new LearnSkillMenu(player).openMenu();
                }
                else{
                    player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS,1,1);
                }
            }
        });
        return button;
    }
}
