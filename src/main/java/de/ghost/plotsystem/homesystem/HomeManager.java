package de.ghost.plotsystem.homesystem;

import de.ghost.plotsystem.main.Main;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

public class HomeManager {

    private final File file;
    private final FileConfiguration config;
    private final Main plugin;

    public HomeManager(Main plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "homes.yml");
        this.config = YamlConfiguration.loadConfiguration(file);
    }

    public void setHome(Player p, String name) {
        Location loc = p.getLocation();
        String path = getPath(p, name);
        config.set(path + ".world", loc.getWorld().getName());
        config.set(path + ".x", loc.getX());
        config.set(path + ".y", loc.getY());
        config.set(path + ".z", loc.getZ());
        config.set(path + ".yaw", loc.getYaw());
        config.set(path + ".pitch", loc.getPitch());
        save();
    }

    public Location getHome(Player p, String name) {
        String path = getPath(p, name);
        if (!config.contains(path)) return null;

        String world = config.getString(path + ".world");
        double x = config.getDouble(path + ".x");
        double y = config.getDouble(path + ".y");
        double z = config.getDouble(path + ".z");
        float yaw = (float) config.getDouble(path + ".yaw");
        float pitch = (float) config.getDouble(path + ".pitch");

        return new Location(Bukkit.getWorld(world), x, y, z, yaw, pitch);

    }

    public void deleteHome(Player p, String name) {
        config.set(getPath(p, name), null);
        save();
    }

    public Set<String> getHomeNames(Player p) {
        String path = "homes." + p.getUniqueId();
        if (!config.contains(path)) return new HashSet<>();
        return config.getConfigurationSection(path).getKeys(false);
    }

    public int getHomeLimit(Player p) {
        int limit = 2;
        for (int i = 100; i >= 0; i--) {
            if (p.hasPermission("home.limit." + i)) {
                limit = i;
                break;
            }
        }
        return limit;
    }

    private String getPath(Player p, String name) {
        return "homes." + p.getUniqueId() + "." + name.toLowerCase();
    }

    private void save() {
        try {
            config.save(file);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
