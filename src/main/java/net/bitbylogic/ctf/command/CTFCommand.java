package net.bitbylogic.ctf.command;

import net.bitbylogic.ctf.game.GameManager;
import net.bitbylogic.ctf.game.GameState;
import net.bitbylogic.ctf.game.GameTeam;
import net.bitbylogic.ctf.game.model.Flag;
import net.bitbylogic.ctf.util.MessageUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class CTFCommand implements CommandExecutor, TabCompleter {

    private static final @NotNull List<String> COMMAND_COMPLETION = List.of("join", "leave", "setflag", "start", "stop", "score");

    private final @NotNull GameManager gameManager;

    public CTFCommand(@NotNull GameManager gameManager) {
        this.gameManager = gameManager;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(MessageUtil.deserialize("<red>This command can only be executed by players."));
            return true;
        }

        if (args.length == 0) {
            sendHelp(player);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "join" -> handleJoin(player, args);
            case "leave" -> handleLeave(player);
            case "setflag" -> handleSetFlag(player, args);
            case "start" -> handleStart(player);
            case "stop" -> handleStop(player);
            case "score" -> handleScore(player);
            default -> sendHelp(player);
        }

        return true;
    }

    private void handleJoin(@NotNull Player player, @NotNull String[] args) {
        if (args.length < 2) {
            player.sendMessage(MessageUtil.deserialize("<red>Usage: /ctf join <red|blue>"));
            return;
        }

        GameTeam team;

        try {
            team = GameTeam.valueOf(args[1].toUpperCase());
        } catch (IllegalArgumentException ex) {
            player.sendMessage(MessageUtil.deserialize("<red>Invalid team."));
            return;
        }

        if (gameManager.getPlayer(player.getUniqueId()).isPresent()) {
            player.sendMessage(MessageUtil.deserialize("<red>You are already in the game."));
            return;
        }

        gameManager.handleJoin(player, team);
    }

    private void handleLeave(@NotNull Player player) {
        if (gameManager.getPlayer(player.getUniqueId()).isEmpty()) {
            player.sendMessage(MessageUtil.deserialize("<red>You are not in the game."));
            return;
        }

        gameManager.handleLeave(player);
    }

    private void handleSetFlag(@NotNull Player player, @NotNull String[] args) {
        if (!player.hasPermission("ctf.admin")) {
            player.sendMessage(MessageUtil.deserialize("<red>You do not have permission to use this command."));
            return;
        }

        if (args.length < 2) {
            player.sendMessage(MessageUtil.deserialize("<red>Usage: /ctf setflag <red|blue>"));
            return;
        }

        GameTeam team;

        try {
            team = GameTeam.valueOf(args[1].toUpperCase());
        } catch (IllegalArgumentException ex) {
            player.sendMessage(MessageUtil.deserialize("<red>Invalid team."));
            return;
        }

        gameManager.getPlugin().setFlagBaseLocation(team, player.getLocation());
        player.sendMessage(MessageUtil.deserialize("<green>Flag location set."));
    }

    private void handleStart(@NotNull Player player) {
        if (!player.hasPermission("ctf.admin")) {
            player.sendMessage(MessageUtil.deserialize("<red>You do not have permission to use this command."));
            return;
        }

        if (gameManager.getState() == GameState.IN_PROGRESS) {
            player.sendMessage(MessageUtil.deserialize("<red>Game is already running."));
            return;
        }

        if (gameManager.getPlayers().size() < 2) {
            player.sendMessage(MessageUtil.deserialize("<red>Not enough players to start."));
            return;
        }

        for (Map.Entry<GameTeam, Flag> entry : gameManager.getFlags().entrySet()) {
            GameTeam team = entry.getKey();
            Flag flag = entry.getValue();

            if (flag.isConfigured()) {
                continue;
            }

            player.sendMessage(MessageUtil.deserialize("<red>Cannot start the game, missing flag for team: " + team.name()));
            player.sendMessage(MessageUtil.deserialize("<red>Please set the flag using: /ctf setflag " + team.name()));
            return;
        }

        player.sendMessage(MessageUtil.deserialize("<green>Game starting..."));
        gameManager.startGame();
    }

    private void handleStop(@NotNull Player player) {
        if (!player.hasPermission("ctf.admin")) {
            player.sendMessage(MessageUtil.deserialize("<red>You do not have permission to use this command."));
            return;
        }

        if (gameManager.getState() == GameState.LOBBY) {
            player.sendMessage(MessageUtil.deserialize("<red>Game is not running."));
            return;
        }

        player.sendMessage(MessageUtil.deserialize("<green>Game stopping..."));

        gameManager.broadcastMessage(MessageUtil.get("Game-Stopped"));
        gameManager.reset();
    }

    private void handleScore(@NotNull Player player) {
        player.sendMessage(MessageUtil.deserialize("<yellow><bold>Current Score</bold>"));

        for (GameTeam team : GameTeam.values()) {
            int score = gameManager.getScore(team);

            player.sendMessage(
                    MessageUtil.deserialize("<gray>")
                            .append(team.getDisplayName())
                            .append(MessageUtil.deserialize("<gray>: <white>" + score))
            );
        }
    }

    private void sendHelp(@NotNull Player player) {
        player.sendMessage(MessageUtil.deserialize("<yellow><bold>Capture The Flag</bold> <gray>- Commands"));
        player.sendMessage(Component.empty());

        player.sendMessage(MessageUtil.deserialize("<gold>/ctf join <red|blue> <dark_gray>- Join a team"));
        player.sendMessage(MessageUtil.deserialize("<gold>/ctf leave <dark_gray>- Leave the game"));
        player.sendMessage(MessageUtil.deserialize("<gold>/ctf setflag <red|blue> <dark_gray>- Set a team flag"));
        player.sendMessage(MessageUtil.deserialize("<gold>/ctf start <dark_gray>- Start the game"));
        player.sendMessage(MessageUtil.deserialize("<gold>/ctf stop <dark_gray>- Stop the game"));
        player.sendMessage(MessageUtil.deserialize("<gold>/ctf score <dark_gray>- View current score"));
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String @NotNull [] args) {
        if (args.length == 1) {
            return StringUtil.copyPartialMatches(args[0], COMMAND_COMPLETION, new ArrayList<>());
        }

        if (args.length == 2 && (args[0].equalsIgnoreCase("join") || args[0].equalsIgnoreCase("setflag"))) {
            return StringUtil.copyPartialMatches(args[1], Arrays.stream(GameTeam.values()).map(GameTeam::name).toList(), new ArrayList<>());
        }

        return List.of();
    }

}
