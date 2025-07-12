package de.ghost.plotsystem.util;

import org.bukkit.Bukkit;
import org.bukkit.ServerTickManager;
import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class VanishManager {

    private final Set<UUID> vanishedPlayers = new HashSet<>();

    public boolean isVanished(Player player) {
        return vanishedPlayers.contains(player.getUniqueId());
    }

    public void vanish(Player target) {
        vanishedPlayers.add(target.getUniqueId());
        updateVisibility(target);
    }

    public void unvanish(Player target) {
        vanishedPlayers.remove(target.getUniqueId());
        updateVisibility(target);
    }

    public void toggleVanish(Player target) {
        if (isVanished(target)) {
            unvanish(target);
        } else {
            vanish(target);
        }
    }

    public void updateVisibility(Player target) {
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (isVanished(target)) {
                if (p.hasPermission("vanish.see")) {
                    p.showPlayer(target);
                } else {
                    p.hidePlayer(target);
                }
            } else {
                p.showPlayer(target);
            }
        }
    }

    // Call this on player join to update visibility
    public void onPlayerJoin(Player joining) {
        for (UUID vanishedUUID : vanishedPlayers) {
            Player vanished = Bukkit.getPlayer(vanishedUUID);
            if (vanished != null && !joining.hasPermission("vanish.see")) {
                joining.hidePlayer(vanished);
            }
        }
    }


}
