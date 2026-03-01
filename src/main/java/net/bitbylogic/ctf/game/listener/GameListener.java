package net.bitbylogic.ctf.game.listener;

import net.bitbylogic.ctf.game.GameManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.*;

public class GameListener implements Listener {

    private final GameManager gameManager;

    public GameListener(GameManager gameManager) {
        this.gameManager = gameManager;
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        if (gameManager.getPlayer(event.getPlayer().getUniqueId()).isEmpty()) {
            return;
        }

        event.setKeepInventory(true);
        event.getDrops().clear();

        gameManager.handleDeath(event.getEntity());
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        if (gameManager.getPlayer(event.getPlayer().getUniqueId()).isEmpty()) {
            return;
        }

        event.setRespawnLocation(gameManager.handleRespawnLocation(event.getPlayer()));
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        if (gameManager.getPlayer(event.getPlayer().getUniqueId()).isEmpty()) {
            return;
        }

        event.setCancelled(true);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (gameManager.getPlayer(event.getWhoClicked().getUniqueId()).isEmpty() || event.getSlotType() != InventoryType.SlotType.ARMOR) {
            return;
        }

        event.setCancelled(true);
    }

    @EventHandler
    public void onItemDrop(PlayerDropItemEvent event) {
        gameManager.getPlayer(event.getPlayer().getUniqueId()).ifPresent(gamePlayer -> event.setCancelled(true));
    }

    @EventHandler
    public void onLeave(PlayerQuitEvent event) {
        gameManager.handleLeave(event.getPlayer());
    }

    @EventHandler
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        if(!(event.getDamager() instanceof Player damagerPlayer) || !(event.getEntity() instanceof Player victimPlayer)) {
            return;
        }

        event.setCancelled(gameManager.shouldCancelDamage(damagerPlayer, victimPlayer));
    }

    @EventHandler
    public void onFlagDamage(BlockDamageEvent event) {
        if (gameManager.getPlayer(event.getPlayer().getUniqueId()).isEmpty()) {
            return;
        }

        event.setCancelled(true);

        gameManager.handleFlagInteraction(event.getPlayer(), event.getBlock().getLocation());
    }

    @EventHandler
    public void onFlagClick(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getClickedBlock() == null) {
            return;
        }

        gameManager.handleFlagInteraction(event.getPlayer(), event.getClickedBlock().getLocation());
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        if (!event.hasChangedBlock()) {
            return;
        }

        gameManager.handleMovement(event.getPlayer());
    }

}
