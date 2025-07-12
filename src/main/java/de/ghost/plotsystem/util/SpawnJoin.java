package de.ghost.plotsystem.util;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class SpawnJoin implements Listener {

    private final SpawnManager spawnManager;

    public SpawnJoin(SpawnManager spawnManager) {
        this.spawnManager = spawnManager;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (spawnManager.getSpawn() != null) {
            player.teleport(spawnManager.getSpawn());
        }
    }
}