package de.ghost.plotsystem.chestshop;

import de.ghost.plotsystem.main.Main;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.text.CollationKey;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ChestShopManager {

    private final Map<Block, ShopData> shopMap = new HashMap<>();
    private final Map<UUID, Block> linkPending = new HashMap<>();
    private final File file;
    private final FileConfiguration config;

    public ChestShopManager() {
        this.file = new File(Main.getInstance().getDataFolder(), "shops.yml");
        this.config = YamlConfiguration.loadConfiguration(file);
        loadShops();
    }

    public void setPendingLink(UUID uuid, Block signBlock) {
        linkPending.put(uuid, signBlock);
    }

    public boolean hasPendingLink(UUID uuid) {
        return linkPending.containsKey(uuid);
    }

    public Block getPendingSign(UUID uuid) {
        return linkPending.get(uuid);
    }

    public void completeLink(UUID uuid, Block chestBlock) {
        Block signBlock = linkPending.remove(uuid);
        ShopData data = new ShopData(signBlock, chestBlock, uuid);
        shopMap.put(signBlock, data);
        saveShop(data);
    }

    public boolean isShop(Block block) {
        return shopMap.containsKey(block);
    }

    public ShopData getShop(Block block) {
        for (ShopData data : shopMap.values()) {
            if (data.getSign().equals(block) || data.getChest().equals(block)) {
                return data;
            }
        }
        return null;
    }

    public void removeShop(Block signBlock) {
        shopMap.remove(signBlock);

        String key = getShopKey(signBlock);
        if (key != null) {
            config.set(key, null);
            saveFile();
        }
    }

    private void saveShop(ShopData data) {
        String key = serializeLocation(data.getSign().getLocation());
        config.set(key + ".sign", serializeLocation(data.getSign().getLocation()));
        config.set(key + ".chest", serializeLocation(data.getChest().getLocation()));
        config.set(key + ".owner", data.getOwner().toString());
        saveFile();
    }

    private void saveFile() {
        try {
            config.save(file);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void loadShops() {
        for (String key : config.getKeys(false)) {
            Location signLoc = deserializeLocation(config.getString(key + ".sign"));
            Location chestLoc = deserializeLocation(config.getString(key + ".chest"));

            // Welt nicht gefunden → Shop nicht laden
            if (signLoc == null || signLoc.getWorld() == null) {
                Bukkit.getLogger().warning("[ChestShop] Welt nicht gefunden für Shop-Schild bei: " + key);
                continue;
            }

            if (chestLoc == null || chestLoc.getWorld() == null) {
                Bukkit.getLogger().warning("[ChestShop] Welt nicht gefunden für Shop-Kiste bei: " + key);
                continue;
            }

            Block signBlock = signLoc.getBlock();
            Block chestBlock = chestLoc.getBlock();

            String ownerStr = config.getString(key + ".owner");
            if (ownerStr == null) {
                Bukkit.getLogger().warning("[ChestShop] Kein Besitzer für Shop bei: " + key);
                continue;
            }

            UUID owner = UUID.fromString(ownerStr);
            shopMap.put(signBlock, new ShopData(signBlock, chestBlock, owner));
        }
    }

    private String serializeLocation(Location loc) {
        return loc.getWorld().getName() + "," + loc.getBlockX() + "," + loc.getBlockY() + "," + loc.getBlockZ();
    }

    public Location deserializeLocation(String str) {
        if (str == null || !str.contains(":")) return null;

        String[] parts = str.split(":");
        if (parts.length < 4) return null;

        World world = Bukkit.getWorld(parts[0]);
        if (world == null) return null;

        double x = Double.parseDouble(parts[1]);
        double y = Double.parseDouble(parts[2]);
        double z = Double.parseDouble(parts[3]);

        return new Location(world, x, y, z);
    }

    public Collection<ShopData> getAllShops() {
        return shopMap.values();
    }

    public void removeShopByChest(Block chest) {
        ShopData toRemove = null;

        for (Map.Entry<Block, ShopData> entry : shopMap.entrySet()) {
            if (entry.getValue().getChest().equals(chest)) {
                toRemove = entry.getValue();
                break;
            }
        }

        if (toRemove != null) {
            String key = serializeLocation(toRemove.getSign().getLocation());
            config.set(key, null); // aus der Config löschen
            saveFile();
            shopMap.remove(toRemove.getSign());
        }
    }

    public boolean isShopBlock(Block block) {
        return getShop(block) != null;
    }

    private String getShopKey(Block signBlock) {
        Location loc = signBlock.getLocation();
        String locString = serializeLocation(loc);

        for (String key : config.getKeys(false)) {
            String saved = config.getString(key + ".sign");
            if (saved != null && saved.equals(locString)) return key;
        }
        return null;
    }

}
