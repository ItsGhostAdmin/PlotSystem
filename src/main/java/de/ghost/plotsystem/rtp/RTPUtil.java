package de.ghost.plotsystem.rtp;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Random;

public class RTPUtil {

    public static ItemStack createItem(Material mat, String name) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            item.setItemMeta(meta);
        }
        return item;
    }

    public static Location getRandomLocation(World world) {
        Random rand = new Random();
        int tries = 0;
        while (tries < 30) {
            tries++;
            int x = rand.nextInt(2000) - 1000;
            int z = rand.nextInt(2000) - 1000;

            if (world.getEnvironment() == World.Environment.NETHER) {
                for (int y = 31; y < 100; y++) {
                    Location loc = new Location(world, x + 0.5, y, z + 0.5);
                    if (isSafeNetherLocation(loc)) return loc;
                }
            } else if (world.getEnvironment() == World.Environment.THE_END) {
                int y = world.getHighestBlockYAt(x, z) + 1;
                if (y > 0) {
                    Location loc = new Location(world, x + 0.5, y, z + 0.5);
                    if (isSafeOverworldLocation(loc)) return loc;
                }
            } else {
                int y = world.getHighestBlockYAt(x, z) + 1;
                Location loc = new Location(world, x + 0.5, y, z + 0.5);
                if (isSafeOverworldLocation(loc)) return loc;
            }
        }

        // Fallback
        return world.getSpawnLocation();
    }

    private static boolean isSafeNetherLocation(Location loc) {
        Block block = loc.getBlock();
        Block below = loc.clone().subtract(0, 1, 0).getBlock();
        Block above = loc.clone().add(0, 1, 0).getBlock();

        return block.getType().isAir()
                && above.getType().isAir()
                && below.getType().isSolid()
                && below.getType() != Material.LAVA
                && block.getType() != Material.LAVA;
    }

    private static boolean isSafeOverworldLocation(Location loc) {
        Block block = loc.getBlock();
        Block below = loc.clone().subtract(0, 1, 0).getBlock();
        Block above = loc.clone().add(0, 1, 0).getBlock();

        return block.getType().isAir()
                && above.getType().isAir()
                && below.getType().isSolid();
    }

}
