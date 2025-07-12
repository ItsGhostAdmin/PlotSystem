package de.ghost.plotsystem.listener;

import org.bukkit.World;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;

public class CreatureSpawn implements Listener {

    @EventHandler
    public void onCreatureSpawn(CreatureSpawnEvent e) {
        World world = e.getEntity().getWorld();

        if (world.getName().equalsIgnoreCase("citybuild")) {
            // Nur erlauben, wenn der Spawn durch einen Spawner passiert
            if (e.getSpawnReason() != CreatureSpawnEvent.SpawnReason.SPAWNER) {
                e.setCancelled(true);
            }
        }
    }
}
