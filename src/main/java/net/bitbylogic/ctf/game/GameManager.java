package net.bitbylogic.ctf.game;

import net.bitbylogic.ctf.SimpleCTF;
import net.bitbylogic.ctf.game.model.Flag;
import net.bitbylogic.ctf.game.model.GamePlayer;
import net.bitbylogic.ctf.util.ItemStackUtil;
import net.bitbylogic.ctf.util.LocationUtil;
import net.bitbylogic.ctf.util.MessageUtil;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class GameManager {

    private final @NotNull Map<UUID, GamePlayer> players = new HashMap<>();

    private final @NotNull Map<GameTeam, Flag> flags = new EnumMap<>(GameTeam.class);
    private final @NotNull Map<GameTeam, Integer> scores = new EnumMap<>(GameTeam.class);

    private final @NotNull SimpleCTF plugin;
    private final @NotNull BossBar bossBar;

    private @NotNull GameState state;
    private GameTimer timer;

    public GameManager(@NotNull SimpleCTF plugin) {
        this.plugin = plugin;
        this.bossBar = BossBar.bossBar(getScoreBarTitle(), 0, BossBar.Color.BLUE, BossBar.Overlay.PROGRESS);

        reset();
    }

    public @NotNull SimpleCTF getPlugin() {
        return plugin;
    }

    public @NotNull Map<UUID, GamePlayer> getPlayers() {
        return players;
    }

    public Optional<GamePlayer> getPlayer(@NotNull UUID playerId) {
        return Optional.ofNullable(players.get(playerId));
    }

    public int getScore(@NotNull GameTeam team) {
        return scores.getOrDefault(team, 0);
    }

    public void setScore(@NotNull GameTeam team, int score) {
        scores.put(team, score);
    }

    public void broadcastActionBar(@NotNull Component component) {
        for (GamePlayer gamePlayer : players.values()) {
            gamePlayer.asBukkitPlayer().ifPresent(player -> player.sendActionBar(component));
        }
    }

    public void broadcastMessage(@NotNull Component component) {
        for (GamePlayer gamePlayer : players.values()) {
            gamePlayer.asBukkitPlayer().ifPresent(player -> player.sendMessage(component));
        }
    }

    public void broadcastSound(@NotNull Sound sound, float volume, float pitch) {
        for (GamePlayer gamePlayer : players.values()) {
            gamePlayer.asBukkitPlayer().ifPresent(player -> player.playSound(player.getLocation(), sound, volume, pitch));
        }
    }

    public Optional<GameTeam> getFlagTeamAtLocation(@NotNull Location location) {
        for (Map.Entry<GameTeam, Flag> entry : flags.entrySet()) {
            Flag flag = entry.getValue();

            if (!flag.isConfigured() || !LocationUtil.isSameBlock(flag.getCurrentLocation(), location)) {
                continue;
            }

            return Optional.of(entry.getKey());
        }

        return Optional.empty();
    }

    public Optional<GamePlayer> getFlagCarrier(@NotNull GameTeam team) {
        return players.values().stream()
                .filter(gamePlayer -> gamePlayer.getCarryingFlagOf() == team)
                .findFirst();
    }

    public void handleFlagInteraction(@NotNull Player player, @NotNull Location location) {
        if (state != GameState.IN_PROGRESS) {
            return;
        }

        GameTeam flagTeam = getFlagTeamAtLocation(location).orElse(null);
        GamePlayer gamePlayer = getPlayer(player.getUniqueId()).orElse(null);

        if (gamePlayer == null || flagTeam == null || gamePlayer.getTeam() == null) {
            return;
        }

        Flag flag = flags.get(flagTeam);

        if (flagTeam == gamePlayer.getTeam() || getFlagCarrier(flagTeam).isPresent()) {
            return;
        }

        flag.getCurrentLocation().getBlock().setType(Material.AIR);
        flag.setDroppedLocation(null);

        setCarryingFlag(gamePlayer, flagTeam);

        broadcastMessage(MessageUtil.get("Flag-Picked-Up",
                Placeholder.unparsed("player", player.getName()),
                Placeholder.component("team", flagTeam.getDisplayName()))
        );

        broadcastSound(Sound.BLOCK_NOTE_BLOCK_BELL, 1f, 1f);
    }

    public void setCarryingFlag(@NotNull GamePlayer gamePlayer, @Nullable GameTeam team) {
        if (gamePlayer.getTeam() == null) {
            return;
        }

        gamePlayer.setCarryingFlagOf(team);

        gamePlayer.asBukkitPlayer().ifPresent(player -> {
            if (team == null) {
                ItemStack helmet = new ItemStack(Material.LEATHER_HELMET);
                ItemStackUtil.applyTeamColor(helmet, gamePlayer.getTeam());

                player.getInventory().setHelmet(helmet);
                return;
            }

            ItemStack flagItem = team.getFlagItem();
            player.getInventory().setHelmet(flagItem);
        });
    }

    public boolean shouldCancelDamage(@NotNull Player damagerPlayer, @NotNull Player victimPlayer) {
        GamePlayer damager = getPlayer(damagerPlayer.getUniqueId()).orElse(null);
        GamePlayer victim = getPlayer(victimPlayer.getUniqueId()).orElse(null);

        if (damager == null || victim == null) {
            return false;
        }

        return damager.getTeam() == victim.getTeam();
    }

    public void handleDeath(@NotNull Player player) {
        GamePlayer gamePlayer = getPlayer(player.getUniqueId()).orElse(null);

        if (gamePlayer == null) {
            return;
        }

        Location playerLocation = player.getLocation().clone();
        Bukkit.getScheduler().runTask(plugin, () -> player.spigot().respawn());

        GameTeam carriedFlagTeam = gamePlayer.getCarryingFlagOf();

        if (carriedFlagTeam == null) {
            return;
        }

        dropFlagAtLocation(player, carriedFlagTeam, playerLocation);
        setCarryingFlag(gamePlayer, null);
    }

    public Location handleRespawnLocation(@NotNull Player player) {
        GamePlayer gamePlayer = getPlayer(player.getUniqueId()).orElse(null);

        if (gamePlayer == null || gamePlayer.getTeam() == null) {
            return player.getWorld().getSpawnLocation();
        }

        if (!flags.get(gamePlayer.getTeam()).isConfigured()) {
            return player.getWorld().getSpawnLocation();
        }

        return flags.get(gamePlayer.getTeam()).getBaseLocation();
    }

    public void handleJoin(@NotNull Player player, @NotNull GameTeam team) {
        GamePlayer gamePlayer = new GamePlayer(player.getUniqueId(), team);

        players.put(player.getUniqueId(), gamePlayer);

        broadcastMessage(MessageUtil.get("Player-Joined",
                Placeholder.unparsed("player", player.getName()),
                Placeholder.component("team", team.getDisplayName()))
        );

        broadcastSound(Sound.UI_BUTTON_CLICK, 0.5f, 1f);

        player.getInventory().clear();
        applyTeamKit(player, team);

        if (state == GameState.IN_PROGRESS) {
            bossBar.addViewer(player);
        }

        if (!flags.get(gamePlayer.getTeam()).isConfigured()) {
            return;
        }

        Flag flag = flags.get(gamePlayer.getTeam());

        if (!flag.isConfigured()) {
            return;
        }

        player.teleport(flag.getBaseLocation());
    }

    public void handleLeave(@NotNull Player player) {
        GamePlayer gamePlayer = getPlayer(player.getUniqueId()).orElse(null);

        if (gamePlayer == null) {
            return;
        }

        GameTeam carriedFlagTeam = gamePlayer.getCarryingFlagOf();

        if (carriedFlagTeam != null) {
            dropFlagAtLocation(player, carriedFlagTeam, player.getLocation());
        }

        gamePlayer.setCarryingFlagOf(null);
        players.remove(player.getUniqueId());

        player.getInventory().clear();
        player.teleport(player.getWorld().getSpawnLocation());
        bossBar.removeViewer(player);

        broadcastMessage(MessageUtil.get("Player-Left",
                Placeholder.unparsed("player", player.getName()))
        );

        if (players.values().stream().anyMatch(otherPlayer -> otherPlayer.getTeam() == gamePlayer.getTeam())) {
            return;
        }

        broadcastMessage(MessageUtil.get("Game-Forfeit", Placeholder.component("team", gamePlayer.getTeam().getDisplayName())));
        broadcastSound(Sound.ENTITY_ENDER_DRAGON_GROWL, 0.5f, 1f);

        state = GameState.ENDING;
        timer.setStateStartTime(System.currentTimeMillis());
    }

    public void handleMovement(@NotNull Player player) {
        if (state != GameState.IN_PROGRESS) {
            return;
        }

        GamePlayer gamePlayer = getPlayer(player.getUniqueId()).orElse(null);

        if (gamePlayer == null || gamePlayer.getTeam() == null) {
            return;
        }

        GameTeam locationTeam = getFlagTeamAtLocation(player.getLocation()).orElse(null);

        if (locationTeam == gamePlayer.getTeam()) {
            Flag locationFlag = flags.get(locationTeam);

            if(locationFlag.getDroppedLocation() != null) {
                broadcastMessage(MessageUtil.get("Flag-Returned",
                        Placeholder.unparsed("player", player.getName()),
                        Placeholder.component("team", locationTeam.getDisplayName()))
                );

                broadcastSound(Sound.BLOCK_NOTE_BLOCK_CHIME, 1f, 2f);

                locationFlag.getDroppedLocation().getBlock().setType(Material.AIR);
                locationFlag.setDroppedLocation(null);

                if (locationFlag.isConfigured()) {
                    locationFlag.getBaseLocation().getBlock().setType(locationTeam.getFlagMaterial());
                }
            }
        }

        if (gamePlayer.getCarryingFlagOf() == null) {
            return;
        }

        GameTeam playerTeam = gamePlayer.getTeam();
        GameTeam team = gamePlayer.getCarryingFlagOf();
        Flag teamFlag = flags.get(playerTeam);

        if (!teamFlag.isConfigured() || player.getLocation().distanceSquared(teamFlag.getBaseLocation()) > (plugin.getCaptureDistance() * plugin.getCaptureDistance())) {
            return;
        }

        setScore(playerTeam, getScore(playerTeam) + 1);
        updateBossBar();

        broadcastMessage(MessageUtil.get("Flag-Captured",
                Placeholder.unparsed("player", player.getName()),
                Placeholder.component("team", team.getDisplayName()))
        );

        broadcastSound(Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1f, 1f);

        if (getScore(playerTeam) >= plugin.getScoreToWin()) {
            broadcastMessage(MessageUtil.get("Game-Won", Placeholder.component("team", playerTeam.getDisplayName())));
            broadcastSound(Sound.UI_TOAST_CHALLENGE_COMPLETE, 0.5f, 1f);

            state = GameState.ENDING;
            timer.setStateStartTime(System.currentTimeMillis());
            return;
        }

        setCarryingFlag(gamePlayer, null);

        Flag flag = flags.get(team);

        flag.setDroppedLocation(null);

        if (!flag.isConfigured()) {
            return;
        }

        flag.getBaseLocation().getBlock().setType(team.getFlagMaterial());
    }

    public void dropFlagAtLocation(@NotNull Player player, @NotNull GameTeam team, @NotNull Location location) {
        flags.get(team).setDroppedLocation(location);

        location.getBlock().setType(team.getFlagMaterial());

        broadcastMessage(MessageUtil.get("Flag-Dropped",
                Placeholder.unparsed("player", player.getName()),
                Placeholder.component("team", team.getDisplayName()))
        );

        broadcastSound(Sound.BLOCK_NOTE_BLOCK_CHIME, 1f, 1f);
    }

    private void applyTeamKit(@NotNull Player player, @NotNull GameTeam team) {
        ItemStack helmet = new ItemStack(Material.LEATHER_HELMET);
        ItemStack chestplate = new ItemStack(Material.LEATHER_CHESTPLATE);
        ItemStack leggings = new ItemStack(Material.LEATHER_LEGGINGS);
        ItemStack boots = new ItemStack(Material.LEATHER_BOOTS);

        ItemStackUtil.applyTeamColor(helmet, team);
        ItemStackUtil.applyTeamColor(chestplate, team);
        ItemStackUtil.applyTeamColor(leggings, team);
        ItemStackUtil.applyTeamColor(boots, team);

        player.getInventory().setArmorContents(new ItemStack[]{boots, leggings, chestplate, helmet});
        player.getInventory().setItem(0, new ItemStack(Material.STONE_SWORD));
    }

    public void updateBossBar() {
        bossBar.name(getScoreBarTitle());
    }

    private Component getScoreBarTitle() {
        return MessageUtil.deserialize(plugin.getScoreBarTitle(),
                Placeholder.unparsed("red_score", String.valueOf(getScore(GameTeam.RED))),
                Placeholder.unparsed("blue_score", String.valueOf(getScore(GameTeam.BLUE)))
        );
    }

    public void startGame() {
        this.state = GameState.IN_PROGRESS;
        timer.setStateStartTime(System.currentTimeMillis());

        updateBossBar();

        players.values().forEach(gamePlayer -> gamePlayer.asBukkitPlayer().ifPresent(player -> {
            bossBar.addViewer(player);
            player.teleport(flags.get(gamePlayer.getTeam()).getBaseLocation());
        }));

        flags.forEach((team, flag) -> {
            if (!flag.isConfigured()) {
                return;
            }

            flag.getBaseLocation().getBlock().setType(team.getFlagMaterial());
        });

        broadcastMessage(MessageUtil.get("Game-Started"));
        broadcastSound(Sound.ENTITY_PLAYER_LEVELUP, 1f, 1f);
    }

    public void reset() {
        if (timer != null) {
            timer.cancel();
        }

        this.state = GameState.LOBBY;

        timer = new GameTimer(this);
        timer.setStateStartTime(System.currentTimeMillis());

        timer.runTaskTimer(plugin, 0, 1);

        updateBossBar();
        cleanup();
    }

    public void cleanup() {
        flags.values().forEach(flag -> {
            if(flag.getDroppedLocation() == null) {
                return;
            }

            flag.getDroppedLocation().getBlock().setType(Material.AIR);
        });

        for (GameTeam team : GameTeam.values()) {
            flags.put(team, new Flag(plugin.getFlagLocation(team).orElse(null)));
            scores.put(team, 0);
        }

        players.values().forEach(gamePlayer -> gamePlayer.asBukkitPlayer().ifPresent(player -> {
            bossBar.removeViewer(player);
            player.getInventory().clear();
            player.teleport(player.getWorld().getSpawnLocation());
        }));

        players.clear();
    }

    public @NotNull GameState getState() {
        return state;
    }

    protected void setState(@NotNull GameState state) {
        this.state = state;
    }

    public @NotNull Map<GameTeam, Flag> getFlags() {
        return flags;
    }

}
