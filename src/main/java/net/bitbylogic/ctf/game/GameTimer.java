package net.bitbylogic.ctf.game;

import net.bitbylogic.ctf.util.MessageUtil;
import org.bukkit.scheduler.BukkitRunnable;

public class GameTimer extends BukkitRunnable {

    private final GameManager gameManager;

    private long stateStartTime;
    private int elapsed;

    public GameTimer(GameManager gameManager) {
        this.gameManager = gameManager;
        this.stateStartTime = System.currentTimeMillis();
    }

    @Override
    public void run() {
        elapsed++;

        switch (gameManager.getState()) {
            case LOBBY -> {
                if (elapsed % 20 != 0) {
                    return;
                }

                gameManager.broadcastActionBar(MessageUtil.get("Waiting"));
            }
            case IN_PROGRESS -> {
                if (System.currentTimeMillis() - stateStartTime < gameManager.getPlugin().getGameDuration()) {
                    return;
                }

                gameManager.broadcastMessage(MessageUtil.get("Game-Timeout"));

                gameManager.setState(GameState.ENDING);
                stateStartTime = System.currentTimeMillis();
            }
            case ENDING -> {
                if (System.currentTimeMillis() - stateStartTime < gameManager.getPlugin().getEndingDuration()) {
                    return;
                }

                gameManager.reset();
            }
        }
    }

    public void setStateStartTime(long stateStartTime) {
        this.stateStartTime = stateStartTime;
    }

}
