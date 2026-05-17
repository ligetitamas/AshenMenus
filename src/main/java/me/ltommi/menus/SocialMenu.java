package me.ltommi.menus;

import dev.triumphteam.gui.builder.item.ItemBuilder;
import dev.triumphteam.gui.guis.Gui;
import dev.triumphteam.gui.guis.GuiItem;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import me.ltommi.menus.MenuUtils;

public class SocialMenu {
    private final Player player;
    public SocialMenu(Player player) {
        this.player = player;
    }

    public Gui CreateMenu(){
        Gui gui = Gui.gui()
                .title(Component.text(":offset_-8::social_gui:"))
                .rows(3)
                .create();

        //GENERATE BUTTONS


        //discord button
        ItemStack discordItem = MenuUtils.CreateMenuItem("&#7289daDiscord",10024);
        GuiItem discordButton = ItemBuilder.from(discordItem).asGuiItem(event -> {
            event.setCancelled(true);

            if(event.isLeftClick()){
                Component discordLink = Component.text()
                        .content("[Discord Link]")
                        .color(TextColor.fromHexString("#5555FF"))
                        .decorate(TextDecoration.ITALIC)
                        .clickEvent(ClickEvent.openUrl("discord.ashenlands.hu"))
                        .hoverEvent(HoverEvent.showText(Component.text("Kattints a megnyitáshoz!")))
                        .build();

                Audience audience = (Audience)player;
                audience.sendMessage(discordLink);

                gui.close(player);
            }
        });
        gui.setItem(11, discordButton);


        //tiktok button
        ItemStack tiktokItem = MenuUtils.CreateMenuItem("&#fe2858Tik&#2af0eaTok",10025);
        GuiItem tiktokButton = ItemBuilder.from(tiktokItem).asGuiItem(event -> {
            event.setCancelled(true);

            if(event.isLeftClick()){
                Component tiktokLink = Component.text()
                        .content("[Tiktok Link]")
                        .color(TextColor.fromHexString("#fe2858"))
                        .decorate(TextDecoration.ITALIC)
                        .clickEvent(ClickEvent.openUrl("tiktok.ashenlands.hu"))
                        .hoverEvent(HoverEvent.showText(Component.text("Kattints a megnyitáshoz!")))
                        .build();

                Audience audience = (Audience)player;
                audience.sendMessage(tiktokLink);

                gui.close(player);
            }
        });
        gui.setItem(12, tiktokButton);


        //instagram button
        ItemStack instagramItem = MenuUtils.CreateMenuItem("&#fe2858Tik&#2af0eaTok",10026);
        GuiItem instagramButton = ItemBuilder.from(instagramItem).asGuiItem(event -> {
            event.setCancelled(true);

            if(event.isLeftClick()){
                Component instagramLink = Component.text()
                        .content("[Instagram Link]")
                        .color(TextColor.fromHexString("#c1558b"))
                        .decorate(TextDecoration.ITALIC)
                        .clickEvent(ClickEvent.openUrl("insta.ashenlands.hu"))
                        .hoverEvent(HoverEvent.showText(Component.text("Kattints a megnyitáshoz!")))
                        .build();

                Audience audience = (Audience)player;
                audience.sendMessage(instagramLink);

                gui.close(player);
            }
        });
        gui.setItem(14, instagramButton);


        //youtube button
        ItemStack youtubeItem = MenuUtils.CreateMenuItem("&#cc181eYou&#f1f1f1Tube",10027);
        GuiItem youtubeButton = ItemBuilder.from(youtubeItem).asGuiItem(event -> {
            event.setCancelled(true);

            if(event.isLeftClick()){
                Component youtubeLink = Component.text()
                        .content("[Youtube Link]")
                        .color(TextColor.fromHexString("#cc181e"))
                        .decorate(TextDecoration.ITALIC)
                        .clickEvent(ClickEvent.openUrl("youtube.ashenlands.hu"))
                        .hoverEvent(HoverEvent.showText(Component.text("Kattints a megnyitáshoz!")))
                        .build();

                Audience audience = (Audience)player;
                audience.sendMessage(youtubeLink);

                gui.close(player);
            }
        });
        gui.setItem(15, youtubeButton);
        return gui;
    }

    public void OpenMenu(){
        Gui gui = CreateMenu();
        gui.open(player);
    }

}
