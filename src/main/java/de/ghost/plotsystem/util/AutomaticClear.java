package de.ghost.plotsystem.util;

import de.ghost.plotsystem.main.Main;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;

public class AutomaticClear {

    public static void startCleanTasks() {
        // ------------------------------
        // Alle 20 Minuten: Items löschen (alle Welten)
        // ------------------------------
        Bukkit.getScheduler().runTaskTimer(Main.getInstance(), () -> {
            int removed = 0;
            for (World world : Bukkit.getWorlds()) {
                for (Entity entity : world.getEntities()) {
                    if (entity instanceof Item) {
                        entity.remove();
                        removed++;
                    }
                }
            }
            Bukkit.getLogger().info("[Cleaner] " + removed + " Items vom Boden entfernt.");
        }, 0L, 20L * 60 * 20); // 20 Minuten

        // ------------------------------
        // Alle 30 Minuten: Entities ohne Namen löschen (nur Citybuild)
        // ------------------------------
        Bukkit.getScheduler().runTaskTimer(Main.getInstance(), () -> {
            World world = Bukkit.getWorld("citybuild");
            if (world == null) return;

            int removed = 0;
            for (Entity entity : world.getEntities()) {
                if (entity.getCustomName() == null && !(entity instanceof Item)) {
                    entity.remove();
                    removed++;
                }
            }
            Bukkit.getLogger().info("[Cleaner] " + removed + " Entities ohne Namen in Citybuild entfernt.");
        }, 0L, 20L * 60 * 30); // 30 Minuten
    }

}
