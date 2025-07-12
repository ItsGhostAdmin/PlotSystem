package de.ghost.plotsystem.plot.flags;

import de.ghost.plotsystem.main.Main;
import de.ghost.plotsystem.plot.Plot;
import de.ghost.plotsystem.plot.PlotManager;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class PvPListener implements Listener {

    private final PlotManager plotManager;
    private final PlotFlagManager plotFlagManager;

    public PvPListener(PlotManager plotManager, PlotFlagManager plotFlagManager) {
        this.plotManager = plotManager;
        this.plotFlagManager = plotFlagManager;
    }

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent e) {
        if (!(e.getDamager() instanceof Player p)) return;

        if (p.hasPermission("plots.admin")) return;

        Location loc = e.getEntity().getLocation();
        String plotId = Plot.getPlotId(loc.getBlockX(), loc.getBlockZ());

        if (!plotManager.isClaimed(plotId)) return;
        boolean pvpEnabled = plotFlagManager.getFlag(plotId, "pvp");

        if (!pvpEnabled) {
            e.setCancelled(true);
            p.sendMessage(Main.prefix + "PvP ist auf diesem Plot deaktiviert.");
        }

    }

}
