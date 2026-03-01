package net.bitbylogic.ctf.game;

import net.bitbylogic.ctf.util.MessageUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public enum GameTeam {

    RED(Material.RED_BANNER, Color.RED, MessageUtil.deserialize("<red>Red Team")),
    BLUE(Material.BLUE_BANNER, Color.BLUE, MessageUtil.deserialize("<blue>Blue Team"));

    private final @NotNull Material flagMaterial;
    private final @NotNull Color color;
    private final @NotNull Component displayName;

    GameTeam(@NotNull Material flagMaterial, @NotNull Color color, @NotNull Component displayName) {
        this.flagMaterial = flagMaterial;
        this.color = color;
        this.displayName = displayName;
    }

    public @NotNull ItemStack getFlagItem() {
        ItemStack item = new ItemStack(flagMaterial);
        item.editMeta(meta -> meta.displayName(displayName.append(Component.text(" Flag"))));
        return item;
    }

    public @NotNull Material getFlagMaterial() {
        return flagMaterial;
    }

    public @NotNull Color getColor() {
        return color;
    }

    public @NotNull Component getDisplayName() {
        return displayName;
    }

}
