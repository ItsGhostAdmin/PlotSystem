package de.ghost.plotsystem.listener;

import de.ghost.plotsystem.main.Main;
import de.ghost.plotsystem.plot.Plot;
import de.ghost.plotsystem.plot.PlotManager;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;

public class StreetProtectionListener implements Listener {

    private final PlotManager plotManager;

    public StreetProtectionListener(PlotManager plotManager) {
        this.plotManager = plotManager;
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        if (!isCitybuildWorld(event.getPlayer().getWorld())) return;

        if (event.getPlayer().hasPermission("plots.admin") || event.getPlayer().isOp()) return;

        if (isCitybuildWorld(event.getPlayer().getWorld())) {
            if (isOnStreet(event.getBlock().getX(), event.getBlock().getZ())) {
                event.setCancelled(true);
                event.getPlayer().sendMessage(Main.prefix + "Auf der Straße darfst du keine Blöcke abbauen.");
            }
        }

    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        if (!isCitybuildWorld(event.getPlayer().getWorld())) return;

        if (event.getPlayer().hasPermission("plots.admin") || event.getPlayer().isOp()) return;

        if (isCitybuildWorld(event.getPlayer().getWorld())) {
            if (isOnStreet(event.getBlock().getX(), event.getBlock().getZ())) {
                event.setCancelled(true);
                event.getPlayer().sendMessage(Main.prefix + "§cAuf der Straße darfst du keine Blöcke platzieren.");
            }
        }

    }

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        Entity entity = event.getEntity();
        if (!isCitybuildWorld(entity.getWorld())) return;

        int x = entity.getLocation().getBlockX();
        int z = entity.getLocation().getBlockZ();
        boolean onStreet = isOnStreet(x, z);
        String plotId = Plot.getPlotId(x, z);
        boolean unclaimedPlot = !plotManager.isClaimed(plotId);

        if (onStreet || unclaimedPlot) {
            if (event.getDamager() instanceof Player player) {
                if (player.hasPermission("plots.admin")) {
                    event.setCancelled(false);
                } else {
                    event.setCancelled(true);
                    player.sendMessage(Main.prefix + "Auf der Straße oder auf unclaimed Plots darfst du keine Entities angreifen.");
                }
            } else {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
        if (!isCitybuildWorld(event.getPlayer().getWorld())) return;

        int x = event.getRightClicked().getLocation().getBlockX();
        int z = event.getRightClicked().getLocation().getBlockZ();

        if (isOnStreet(x, z)) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(Main.prefix + "Auf der Straße darfst du keine Entities benutzen.");
        } else if (event.getPlayer().hasPermission("plots.admin")) {
            event.setCancelled(false);
        }
    }

    private boolean isOnStreet(int x, int z) {
        return !Plot.isInsidePlot(x, z);
    }

    private boolean isCitybuildWorld(World world) {
        return world.getName().equalsIgnoreCase("citybuild");
    }
}
