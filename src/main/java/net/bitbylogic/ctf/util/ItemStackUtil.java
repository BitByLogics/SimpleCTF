package net.bitbylogic.ctf.util;

import net.bitbylogic.ctf.game.GameTeam;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.jetbrains.annotations.NotNull;

public class ItemStackUtil {

    public static void applyTeamColor(@NotNull ItemStack itemStack, @NotNull GameTeam team) {
        if (!(itemStack.getItemMeta() instanceof LeatherArmorMeta)) {
            return;
        }

        itemStack.editMeta(itemMeta -> ((LeatherArmorMeta) itemMeta).setColor(team.getColor()));
    }

}
