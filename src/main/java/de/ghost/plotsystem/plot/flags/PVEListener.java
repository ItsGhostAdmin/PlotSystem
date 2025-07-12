package de.ghost.plotsystem.plot.flags;

import de.ghost.plotsystem.main.Main;
import de.ghost.plotsystem.plot.Plot;
import de.ghost.plotsystem.plot.PlotManager;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class PVEListener implements Listener {

    private final PlotManager plotManager;
    private final PlotFlagManager flagManager;

    public PVEListener(PlotManager plotManager, PlotFlagManager flagManager) {
        this.plotManager = plotManager;
        this.flagManager = flagManager;
    }

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player)) return;

        // Admin bypass
        if (player.hasPermission("plots.admin")) return;

        Location loc = event.getEntity().getLocation();
        String plotId = Plot.getPlotId(loc.getBlockX(), loc.getBlockZ());

        if (!plotManager.isClaimed(plotId)) return;

        boolean pveEnabled = flagManager.getFlag(plotId, "pve");

        if (!pveEnabled) {
            event.setCancelled(true);
            player.sendMessage(Main.prefix + "PvE ist auf diesem Plot deaktiviert. Du kannst hier keine Monster angreifen.");
        }
    }
}