package net.bitbylogic.ctf.game.model;

import net.bitbylogic.ctf.game.GameTeam;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.UUID;

public class GamePlayer {

    private final @NotNull UUID playerId;

    private @Nullable GameTeam team;

    private @Nullable GameTeam carryingFlagOf;

    public GamePlayer(@NotNull UUID playerId) {
        this.playerId = playerId;
    }

    public GamePlayer(@NotNull UUID playerId, @Nullable GameTeam team) {
        this.playerId = playerId;
        this.team = team;
    }

    public @Nullable GameTeam getTeam() {
        return team;
    }

    public @Nullable GameTeam getCarryingFlagOf() {
        return carryingFlagOf;
    }

    public void setCarryingFlagOf(@Nullable GameTeam carryingFlagOf) {
        this.carryingFlagOf = carryingFlagOf;
    }

    public Optional<Player> asBukkitPlayer() {
        return Optional.ofNullable(Bukkit.getPlayer(playerId));
    }

}
