package de.ghost.plotsystem.warp;

import de.ghost.plotsystem.main.Main;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class WarpManager {

    private final Main plugin;
    private final File file;
    private final FileConfiguration config;
    private final Map<String, Location> warps = new HashMap<>();

    public WarpManager(Main plugin) {
        this.plugin = plugin;
        this.file = new File(Main.getInstance().getDataFolder(), "warps.yml");
        this.config = YamlConfiguration.loadConfiguration(file);
        loadWarps();
    }

    private void loadWarps() {
        warps.clear();
        for (String key : config.getKeys(false)) {
            double x = config.getDouble(key + ".x");
            double y = config.getDouble(key + ".y");
            double z = config.getDouble(key + ".z");
            float yaw = (float) config.getDouble(key + ".yaw");
            float pitch = (float) config.getDouble(key + ".pitch");
            String world = config.getString(key + ".world");

            warps.put(key, new Location(Bukkit.getWorld(world), x, y, z, yaw, pitch));
        }
    }

    public void setWarp(String name, Location loc) {
        warps.put(name, loc);
        config.set(name + ".x", loc.getX());
        config.set(name + ".y", loc.getY());
        config.set(name + ".z", loc.getZ());
        config.set(name + ".yaw", loc.getYaw());
        config.set(name + ".pitch", loc.getPitch());
        config.set(name + ".world", loc.getWorld().getName());
        save();
    }

    public void delWarp(String name) {
        warps.remove(name);
        config.set(name, null);
        save();
    }

    public Location getWarp(String name) {
        return warps.get(name);
    }

    public Set<String> getWarps() {
        return warps.keySet();
    }

    private void save() {
        try {
            config.save(file);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
