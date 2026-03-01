package net.bitbylogic.ctf;

import net.bitbylogic.ctf.command.CTFCommand;
import net.bitbylogic.ctf.game.GameManager;
import net.bitbylogic.ctf.game.GameTeam;
import net.bitbylogic.ctf.game.listener.GameListener;
import net.bitbylogic.ctf.util.LocationUtil;
import net.bitbylogic.ctf.util.MessageUtil;
import org.bukkit.Location;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.Optional;

public final class SimpleCTF extends JavaPlugin {

    private final File messagesFile = new File(getDataFolder(), "messages.yml");

    private YamlConfiguration messagesConfiguration;

    private GameManager gameManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadMessages();

        MessageUtil.init(this);

        this.gameManager = new GameManager(this);

        PluginCommand pluginCommand = getCommand("ctf");

        if (pluginCommand != null) {
            CTFCommand command = new CTFCommand(gameManager);

            pluginCommand.setExecutor(command);
            pluginCommand.setTabCompleter(command);
        }

        getServer().getPluginManager().registerEvents(new GameListener(gameManager), this);
    }

    @Override
    public void onDisable() {
        gameManager.cleanup();
    }

    private void loadMessages() {
        saveResource("messages.yml", false);
        messagesConfiguration = YamlConfiguration.loadConfiguration(messagesFile);
    }

    public YamlConfiguration getMessagesConfiguration() {
        return messagesConfiguration;
    }

    public int getScoreToWin() {
        return getConfig().getInt("Settings.Score-To-Win", 3);
    }

    public int getCaptureDistance() {
        return getConfig().getInt("Settings.Capture-Distance", 3);
    }

    public long getGameDuration() {
        return getConfig().getLong("Settings.Game-Duration", 10) * 60000;
    }

    public long getEndingDuration() {
        return getConfig().getLong("Settings.Ending-Duration", 10) * 1000;
    }

    public String getScoreBarTitle() {
        return getConfig().getString("Settings.Score-Bar-Title", "<red><red_score> <dark_gray>| <blue><blue_score>");
    }

    public Optional<Location> getFlagLocation(@NotNull GameTeam team) {
        if(!getConfig().isSet("Flag-Locations." + team.name())) {
            return Optional.empty();
        }

        return LocationUtil.stringToLocation(getConfig().getString("Flag-Locations." + team.name(), ""));
    }

    public void setFlagBaseLocation(@NotNull GameTeam team, @NotNull Location location) {
        getConfig().set("Flag-Locations." + team.name(), LocationUtil.locationToString(location));
        saveConfig();

        gameManager.getFlags().get(team).setBaseLocation(location);
    }

}
