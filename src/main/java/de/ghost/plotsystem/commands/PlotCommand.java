package de.ghost.plotsystem.commands;

import de.ghost.plotsystem.economy.EconomyManager;
import de.ghost.plotsystem.main.Main;
import de.ghost.plotsystem.plot.Plot;
import de.ghost.plotsystem.plot.PlotManager;
import de.ghost.plotsystem.plot.flags.FlagGUI;
import org.bukkit.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.*;

public class PlotCommand implements CommandExecutor {

    private final PlotManager manager;
    private final Main plugin;

    public PlotCommand(PlotManager manager, Main plugin) {
        this.manager = manager;
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player player)) return true;

        Location loc = player.getLocation();
        String id = Plot.getPlotId(loc.getBlockX(), loc.getBlockZ());

        if (!player.getWorld().getName().equals("citybuild")) {
            player.sendMessage(Main.prefix + "§cDu bist nicht in der Plot-Welt.");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(Main.prefix + "§c/p claim | /p unclaim | /p trust <Spieler> | /p untrust <Spieler>");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "claim" -> {

                if (!Plot.isInsidePlot(loc.getBlockX(), loc.getBlockZ())) {
                    player.sendMessage(Main.prefix + "§cDu stehst nicht auf einem Plot");
                    return true;
                }

                if (manager.isClaimed(id)) {
                    player.sendMessage(Main.prefix + "§cDieser Plot ist bereits geclaimt.");
                    return true;
                }

                manager.claim(id, player.getUniqueId());
                manager.trust(id, player.getUniqueId());
                Main.getInstance().getFlagManager().setFlag(id, "pve", false);
                Main.getInstance().getFlagManager().setFlag(id, "build", true);
                setPlotBorder(id, Material.DARK_PRISMARINE_SLAB);
                player.sendMessage(Main.prefix + "§aDu hast den Plot erfolgreich geclaimt.");
            }

            case "delete" -> {
                Location loc1 = player.getLocation();
                if (!player.getWorld().getName().equals("citybuild")) {
                    player.sendMessage(Main.prefix + "§cDu bist nicht in der Plot-Welt.");
                    return true;
                }

                String id1 = Plot.getPlotId(loc1.getBlockX(), loc1.getBlockZ());
                UUID owner = manager.getOwner(id1);

                // Wenn Spieler nicht Besitzer ist UND nicht die Admin-Permission hat, dann Abbruch
                if (owner == null || (!owner.equals(player.getUniqueId()) && !player.hasPermission("plots.admin"))) {
                    player.sendMessage(Main.prefix + "§cDu bist nicht der Besitzer dieses Plots.");
                    return true;
                }

                manager.unclaim(id1);
                manager.untrust(id1, player.getUniqueId());
                setPlotBorder(id1, Material.PRISMARINE_SLAB); // ✅ Heller Rand nach Unclaim
                player.sendMessage(Main.prefix + "Plot wurde erfolgreich unclaimed.");
            }

            case "trust" -> {
                if (args.length < 2) {
                    player.sendMessage(Main.prefix + "§cVerwendung: /p trust <Spieler>");
                    return true;
                }

                UUID owner = manager.getOwner(id);
                if (owner == null || !owner.equals(player.getUniqueId())) {
                    player.sendMessage(Main.prefix + "§cDu bist nicht der Besitzer dieses Plots.");
                    return true;
                }

                Player target = Bukkit.getPlayer(args[1]);
                if (target == null) {
                    player.sendMessage(Main.prefix + "§cSpieler nicht gefunden.");
                    return true;
                }

                if (manager.trust(id, target.getUniqueId())) {
                    player.sendMessage(Main.prefix + "§aSpieler getrusted.");
                } else {
                    player.sendMessage(Main.prefix + "§cSpieler war bereits getrusted.");
                }
            }

            case "untrust" -> {
                if (args.length < 2) {
                    player.sendMessage(Main.prefix + "§cVerwendung: /p untrust <Spieler>");
                    return true;
                }

                UUID owner = manager.getOwner(id);
                if (owner == null || !owner.equals(player.getUniqueId())) {
                    player.sendMessage(Main.prefix + "§cDu bist nicht der Besitzer dieses Plots.");
                    return true;
                }

                Player target = Bukkit.getPlayer(args[1]);
                if (target == null) {
                    player.sendMessage(Main.prefix + "§cSpieler nicht gefunden.");
                    return true;
                }

                if (manager.untrust(id, target.getUniqueId())) {
                    player.sendMessage(Main.prefix + "§aSpieler wurde enttrustet.");
                } else {
                    player.sendMessage(Main.prefix + "§cSpieler war nicht getrusted.");
                }
            }

            case "info" -> {
                player.sendMessage(Main.prefix + "§ePlot-Informationen");
                player.sendMessage("§7Plot-ID: §f" + id);

                if (manager.isClaimed(id)) {
                    UUID ownerUUID = manager.getOwner(id);
                    String ownerName = Bukkit.getOfflinePlayer(ownerUUID).getName();

                    Set<UUID> trustedSet = manager.getTrusted(id);
                    if (trustedSet != null && !trustedSet.isEmpty()) {
                        StringBuilder trustedNames = new StringBuilder();
                        for (UUID uuid : trustedSet) {
                            String name = Bukkit.getOfflinePlayer(uuid).getName();
                            if (name != null) {
                                if (trustedNames.length() > 0) trustedNames.append(", ");
                                trustedNames.append(name);
                            }
                        }
                        player.sendMessage("§7Trusted Spieler: §f" + trustedNames.toString());
                    } else {
                        player.sendMessage("§7Trusted Spieler: §cKeine");
                    }
                } else {
                    player.sendMessage(Main.prefix + "Dieses Plot ist nicht geclaimt");
                }
            }

            case "flags" -> {
                if (!manager.isClaimed(id)) {
                    player.sendMessage(Main.prefix + "Dieses Plot ist nicht geclaimt");
                    return true;
                }

                if (!manager.canManageSingle(player, id)) {
                    player.sendMessage(Main.prefix + "§cDu darfst hier keine Flags ändern!");
                    return true;
                }

                FlagGUI.open(player, new PlotManager(), Main.getInstance().getFlagManager());
                return true;

            }

            case "auto" -> {
                UUID uuid = player.getUniqueId();

                World world = Bukkit.getWorld("citybuild");
                if (world == null) {
                    player.sendMessage(Main.prefix + "§cDie Welt 'citybuild' wurde nicht gefunden.");
                    return true;
                }

                PlotManager manager = Main.getInstance().getPlotManager();

                int maxAttempts = 1000;
                Random random = new Random();

                for (int i = 0; i < maxAttempts; i++) {
                    int x = random.nextInt(200) - 100;
                    int z = random.nextInt(200) - 100;

                    String plotId = x + ";" + z;

                    if (!manager.isClaimed(plotId)) {
                        manager.claim(plotId, uuid);
                        setPlotBorder(plotId, Material.DARK_PRISMARINE_SLAB);

                        int[] corner = Plot.getPlotCorner(plotId);
                        int teleportX = corner[0] + Plot.SIZE / 2;
                        int teleportZ = corner[1] + Plot.SIZE / 2;
                        int teleportY = 65;

                        Location location = new Location(world, teleportX + 0.5, teleportY, teleportZ + 0.5);
                        player.teleport(location);

                        player.sendMessage(Main.prefix + "§aDu hast erfolgreich ein Plot erhalten: §e" + plotId);
                        return true;
                    }
                }

                player.sendMessage(Main.prefix + "§cEs konnte kein freies Plot gefunden werden. Versuche es später erneut.");
                return true;
            }

            case "h" -> {
                int plotNumber = 1;
                if (args.length >= 2) {
                    try {
                        plotNumber = Integer.parseInt(args[1]);
                    } catch (NumberFormatException e) {
                        player.sendMessage(Main.prefix + "Bitte geb eine gültige Zahl an");
                        return true;
                    }
                }

                manager.teleportToPlot(player, plotNumber);

            }

            case "visit" -> {
                if (args.length < 2) {
                    player.sendMessage(Main.prefix + "§cBitte gib einen Spielernamen an.");
                    return true;
                }

                String targetName = args[1];
                Player targetPlayer = Bukkit.getPlayerExact(targetName);

                // Falls der Spieler offline ist, per OfflinePlayer UUID holen
                UUID targetUUID = null;
                if (targetPlayer != null) {
                    targetUUID = targetPlayer.getUniqueId();
                } else {
                    // OfflinePlayer (nur UUID ohne Online-Objekt)
                    OfflinePlayer offline = Bukkit.getOfflinePlayer(targetName);
                    if (offline.hasPlayedBefore()) {
                        targetUUID = offline.getUniqueId();
                    } else {
                        player.sendMessage(Main.prefix + "§cDer Spieler §e" + targetName + " §cwurde nicht gefunden.");
                        return true;
                    }
                }

                PlotManager manager = Main.getInstance().getPlotManager();
                List<String> plots = manager.getPlotsByPlayer(targetUUID);

                if (plots.isEmpty()) {
                    player.sendMessage(Main.prefix + "§cDieser Spieler besitzt keine Plots.");
                    return true;
                }

                int plotNumber = 1; // Default Plot 1
                if (args.length >= 3) {
                    try {
                        plotNumber = Integer.parseInt(args[2]);
                    } catch (NumberFormatException e) {
                        player.sendMessage(Main.prefix + "§cDie Plotnummer muss eine Zahl sein.");
                        return true;
                    }
                }

                if (plotNumber < 1 || plotNumber > plots.size()) {
                    player.sendMessage(Main.prefix + "§cUngültige Plotnummer. Dieser Spieler hat nur " + plots.size() + " Plot(s).");
                    return true;
                }

                String plotId = plots.get(plotNumber - 1);
                int[] corner = Plot.getPlotCorner(plotId);

                World world = Bukkit.getWorld("citybuild");
                if (world == null) {
                    player.sendMessage(Main.prefix + "§cDie Welt 'citybuild' wurde nicht gefunden.");
                    return true;
                }

                int teleportX = corner[0] + Plot.SIZE / 2;
                int teleportZ = corner[1] + Plot.SIZE / 2;
                int teleportY = 65;

                Location location = new Location(world, teleportX + 0.5, teleportY, teleportZ + 0.5);
                player.teleport(location);
                player.sendMessage(Main.prefix + "§aDu wurdest zu Plot §e" + plotId + " §avon Spieler §e" + targetName + " §ateleportiert.");

                return true;
            }


            
            default -> player.sendMessage(Main.prefix + "§cUnbekannter Befehl.");
        }

        return true;
    }

    private void setPlotBorder(String id, Material mat) {
        int[] corner = Plot.getPlotCorner(id);
        World world = Bukkit.getWorld("citybuild");
        if (world == null) return;

        int startX = corner[0];
        int startZ = corner[1];

        for (int x = 0; x < Plot.SIZE; x++) {
            world.getBlockAt(startX + x, 64, startZ).setType(mat);
            world.getBlockAt(startX + x, 64, startZ + Plot.SIZE - 1).setType(mat);
        }

        for (int z = 0; z < Plot.SIZE; z++) {
            world.getBlockAt(startX, 64, startZ + z).setType(mat);
            world.getBlockAt(startX + Plot.SIZE - 1, 64, startZ + z).setType(mat);
        }
    }

}
