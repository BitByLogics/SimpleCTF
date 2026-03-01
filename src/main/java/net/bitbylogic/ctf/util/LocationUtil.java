package net.bitbylogic.ctf.util;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public class LocationUtil {

    public static boolean isSameBlock(@NotNull Location location, @NotNull Location other) {
        return location.getWorld().equals(other.getWorld())
                && location.getBlockX() == other.getBlockX()
                && location.getBlockY() == other.getBlockY()
                && location.getBlockZ() == other.getBlockZ();
    }

    public static String locationToString(@NotNull Location location) {
        return String.format("%s:%d:%d:%d", location.getWorld().getName(), location.getBlockX(), location.getBlockY(), location.getBlockZ());
    }

    public static Optional<Location> stringToLocation(@NotNull String string) {
        String[] split = string.split(":");

        if (split.length != 4) {
            return Optional.empty();
        }

        return Optional.of(new Location(Bukkit.getWorld(split[0]), Integer.parseInt(split[1]), Integer.parseInt(split[2]), Integer.parseInt(split[3])));
    }

}
