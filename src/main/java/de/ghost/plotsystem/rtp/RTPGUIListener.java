package de.ghost.plotsystem.rtp;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.UUID;

public class RTPGUIListener implements Listener {

    private final HashMap<UUID, Long> cooldowns = new HashMap<>();
    private final long COOLDOWN_SECONDS = 60;

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!event.getView().getTitle().equals("§aWähle eine Welt:")) return;
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) return;

        // Cooldown prüfen
        if (!player.hasPermission("plots.admin")) {
            long lastUsed = cooldowns.getOrDefault(player.getUniqueId(), 0L);
            long now = System.currentTimeMillis();
            if (now - lastUsed < COOLDOWN_SECONDS * 1000) {
                long remaining = (COOLDOWN_SECONDS * 1000 - (now - lastUsed)) / 1000;
                player.sendMessage("§cBitte warte " + remaining + " Sekunden bevor du erneut /rtp verwendest.");
                player.closeInventory();
                return;
            } else {
                cooldowns.put(player.getUniqueId(), now);
            }
        }

        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || !clicked.hasItemMeta()) return;

        Material type = clicked.getType();
        World world = switch (type) {
            case GRASS_BLOCK -> Bukkit.getWorld("world");
            case NETHERRACK -> Bukkit.getWorld("world_nether");
            case END_STONE -> Bukkit.getWorld("world_the_end");
            default -> null;
        };

        if (world != null) {
            player.teleport(RTPUtil.getRandomLocation(world));
            player.sendMessage("§aDu wurdest zufällig in §f" + world.getName() + " §ateleportiert.");
            player.closeInventory();
        }
    }
}