package de.ghost.plotsystem.listener;

import de.ghost.plotsystem.main.Main;
import de.ghost.plotsystem.plot.Plot;
import de.ghost.plotsystem.plot.PlotManager;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;

import javax.swing.*;
import java.util.UUID;

public class PlotProtectionListener implements Listener {

    private final PlotManager manager;

    public PlotProtectionListener(PlotManager manager) {
        this.manager = manager;
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        if (!player.getWorld().getName().equalsIgnoreCase("citybuild")) return;

        if (canBuild(player, event.getBlock().getX(), event.getBlock().getZ())) return;

        event.setCancelled(true);
        player.sendMessage("§cDu darfst hier nichts bauen.");
    }

    @EventHandler
    public void onBlockBreak1(BlockBreakEvent e) {
        Player p = e.getPlayer();
        Location loc = e.getBlock().getLocation();
        String plotId = Plot.getPlotId(loc.getBlockX(), loc.getBlockZ());
        if (!manager.isClaimed(plotId)) {
            if (manager.canBuildAt(p, loc)) {
                if (!p.hasPermission("plots.admin")) {
                    p.sendMessage(Main.prefix + "Du darfst in diesem Plot nicht abbauen!");
                    e.setCancelled(true);
                }
            }
        } else if (manager.isBorderBlock(loc)) {
            if (!p.hasPermission("plots.admin")) {
                p.sendMessage(Main.prefix + "Du darfst den Rand nicht abbauen!");
                e.setCancelled(true);
            }
        }
    }

    private boolean canBuild(Player player, int x, int z) {
        if (player.isOp() || player.hasPermission("plots.admin")) return true;

        String plotId = Plot.getPlotId(x, z);
        UUID owner = manager.getOwner(plotId);

        if (owner == null) return false; // ungeclaimt = niemand darf bauen
        if (owner.equals(player.getUniqueId())) return true; // Besitzer
        return manager.isTrusted(plotId, player.getUniqueId()); // Getrustet?
    }
}
