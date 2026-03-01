package net.bitbylogic.ctf.game.model;

import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class Flag {

    private @Nullable Location baseLocation;
    private @Nullable Location droppedLocation;

    public Flag(@Nullable Location baseLocation) {
        this.baseLocation = baseLocation;
    }

    public @Nullable Location getBaseLocation() {
        return baseLocation;
    }

    public void setBaseLocation(@NotNull Location baseLocation) {
        this.baseLocation = baseLocation;
    }

    public @Nullable Location getDroppedLocation() {
        return droppedLocation;
    }

    public void setDroppedLocation(@Nullable Location droppedLocation) {
        this.droppedLocation = droppedLocation;
    }

    public boolean isConfigured() {
        return baseLocation != null;
    }

    public @Nullable Location getCurrentLocation() {
        return droppedLocation != null ? droppedLocation : baseLocation;
    }

}
