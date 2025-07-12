package de.ghost.plotsystem.plot;

import de.ghost.plotsystem.economy.EconomyManager;
import de.ghost.plotsystem.main.Main;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class PlotManager {

    private final File file;
    private final FileConfiguration config;
    private final HashMap<String, UUID> plots = new HashMap<>();
    private final HashMap<String, Set<UUID>> trusted = new HashMap<>();

    public PlotManager() {
        File folder = Main.getInstance().getDataFolder();
        if (!folder.exists()) folder.mkdirs();

        file = new File(folder, "plots.yml");
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        config = YamlConfiguration.loadConfiguration(file);

        for (String plotId : config.getKeys(false)) {
            if (!config.isConfigurationSection(plotId)) continue;

            String ownerStr = config.getString(plotId + ".owner");
            if (ownerStr != null) {
                UUID owner = UUID.fromString(ownerStr);
                plots.put(plotId, owner);
            }

            List<String> trustedList = config.getStringList(plotId + ".trusted");
            Set<UUID> trustedSet = new HashSet<>();
            for (String uuidStr : trustedList) {
                trustedSet.add(UUID.fromString(uuidStr));
            }
            trusted.put(plotId, trustedSet);
        }
    }

    public boolean isClaimed(String plotId) {
        return plots.containsKey(plotId);
    }

    public void claim(String plotId, UUID uuid) {
        plots.put(plotId, uuid);
        trusted.put(plotId, new HashSet<>());
        config.set(plotId + ".owner", uuid.toString());
        config.set(plotId + ".trusted", new ArrayList<>());
        save();
    }

    public void unclaim(String plotId) {
        plots.remove(plotId);
        trusted.remove(plotId);
        config.set(plotId, null);
        save();

        // Blöcke im Plotbereich entfernen & Ground setzen
        int[] corner = Plot.getPlotCorner(plotId);
        int startX = corner[0];
        int startZ = corner[1];
        int endX = startX + Plot.SIZE;
        int endZ = startZ + Plot.SIZE;

        World world = Bukkit.getWorld("citybuild"); // Passe ggf. den Welt-Namen an
        if (world == null) return;

        for (int x = startX; x < endX; x++) {
            for (int z = startZ; z < endZ; z++) {
                for (int y = 0; y <= 320; y++) {
                    if (y == 0) {
                        world.getBlockAt(x, y, z).setType(Material.BEDROCK);
                    } else if (y >= 1 && y <= 62) {
                        world.getBlockAt(x, y, z).setType(Material.STONE);
                    } else if (y == 63) {
                        world.getBlockAt(x, y, z).setType(Material.GRASS_BLOCK);
                    } else {
                        world.getBlockAt(x, y, z).setType(Material.AIR);
                    }
                }
            }
        }
    }

    public UUID getOwner(String plotId) {
        return plots.get(plotId);
    }

    public boolean isTrusted(String plotId, UUID uuid) {
        return trusted.containsKey(plotId) && trusted.get(plotId).contains(uuid);
    }

    public boolean trust(String plotId, UUID uuid) {
        if (!trusted.containsKey(plotId)) return false;
        Set<UUID> set = trusted.get(plotId);
        if (!set.add(uuid)) return false;
        updateTrusted(plotId);
        return true;
    }

    public boolean untrust(String plotId, UUID uuid) {
        if (!trusted.containsKey(plotId)) return false;
        Set<UUID> set = trusted.get(plotId);
        if (!set.remove(uuid)) return false;
        updateTrusted(plotId);
        return true;
    }

    private void updateTrusted(String plotId) {
        Set<UUID> set = trusted.get(plotId);
        List<String> stringList = new ArrayList<>();
        for (UUID uuid : set) stringList.add(uuid.toString());
        config.set(plotId + ".trusted", stringList);
        save();
    }

    public boolean canBuildSingle(Player player, String plotId) {
        if (!isClaimed(plotId)) return false;
        if (player.isOp() || player.hasPermission("plots.admin")) return true;
        UUID uuid = player.getUniqueId();
        return uuid.equals(getOwner(plotId)) || isTrusted(plotId, uuid);
    }

    public boolean canManageSingle(Player player, String plotId) {
        if (!isClaimed(plotId)) return false;
        if (player.isOp() || player.hasPermission("plots.admin")) return true;
        UUID uuid = player.getUniqueId();
        return uuid.equals(getOwner(plotId));
    }

    public void save() {
        try {
            config.save(file);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public Set<UUID> getTrusted(String plotId) {
        return trusted.getOrDefault(plotId, Collections.emptySet());
    }

    public List<String> getPlotsByPlayer(UUID uuid) {
        List<String> playerPlots = new ArrayList<>();

        for (Map.Entry<String, UUID> entry : plots.entrySet()) {
            if (entry.getValue().equals(uuid)) {
                playerPlots.add(entry.getKey());
            }
        }

        return playerPlots;
    }

    public void teleportToPlot(Player player, int plotNumber) {
        UUID playerUUID = player.getUniqueId();
        List<String> playerPlots = getPlotsByPlayer(playerUUID);

        if (playerPlots.isEmpty()) {
            player.sendMessage("§cDu hast keinen Plot.");
            return;
        }

        if (plotNumber < 1 || plotNumber > playerPlots.size()) {
            player.sendMessage("§cUngültige Plotnummer. Du hast nur " + playerPlots.size() + " Plot(s).");
            return;
        }

        String plotId = playerPlots.get(plotNumber - 1);
        int[] corner = Plot.getPlotCorner(plotId);

        // Wir teleportieren z.B. in die Mitte des Plots
        int teleportX = corner[0] + Plot.SIZE / 2;
        int teleportZ = corner[1] + Plot.SIZE / 2;
        int teleportY = 65; // Beispielhöhe, passt ggf. an

        World world = Bukkit.getWorld("citybuild"); // Falls andere Welt, Namen anpassen
        if (world == null) {
            player.sendMessage("§cWelt 'citybuild' wurde nicht gefunden.");
            return;
        }

        Location targetLocation = new Location(world, teleportX + 0.5, teleportY, teleportZ + 0.5);
        player.teleport(targetLocation);
        player.sendMessage("§aDu wurdest zu Plot §e" + plotId + " §ateleportiert.");
    }

    public boolean canBuildAt(Player p, Location loc) {
        if (!loc.getWorld().getName().equals("citybuild")) return true;

        String plotId = Plot.getPlotId(loc.getBlockX(), loc.getBlockZ());
        if (plotId == null) return true;

        if (!isClaimed(plotId)) return true;
        if (canBuildSingle(p, plotId)) return true;
        return false;
    }

    public boolean isBorderBlock(Location loc) {
        if (!loc.getWorld().getName().equals("citybuild")) return false;
        if (loc.getBlockY() != 64) return false;

        String plotId = Plot.getPlotId(loc.getBlockX(), loc.getBlockZ());
        if (plotId == null) return false;

        int[] corner = Plot.getPlotCorner(plotId);
        int startX = corner[0];
        int startZ = corner[1];
        int endX = startX + Plot.SIZE - 1;
        int endZ = startZ + Plot.SIZE - 1;

        int x = loc.getBlockX();
        int z = loc.getBlockZ();

        // Block liegt auf der Border, wenn er auf dem Rand des Plots liegt
        return (x == startX || x == endX || z == startZ || z == endZ);
    }

}
