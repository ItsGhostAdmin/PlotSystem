package de.ghost.plotsystem.util;

import de.ghost.plotsystem.plot.Plot;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.block.Biome;
import org.bukkit.generator.ChunkGenerator;

import java.util.Random;

public class WorldGenerator {

    public static void generateCityBuildWorld() {
        World world = Bukkit.getWorld("citybuild");
        if (world == null) {
            WorldCreator creator = new WorldCreator("citybuild");
            creator.generator(new PlotChunkGenerator());
            world = Bukkit.createWorld(creator);
        }
    }

    private static class PlotChunkGenerator extends ChunkGenerator {

        @Override
        public ChunkData generateChunkData(World world, Random random, int cx, int cz, BiomeGrid biome) {
            ChunkData chunkData = createChunkData(world);
            int originX = cx << 4;
            int originZ = cz << 4;

            int plotSize = Plot.SIZE;         // 32
            int roadWidth = 7;
            int fullSize = plotSize + roadWidth;

            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    int blockX = originX + x;
                    int blockZ = originZ + z;

                    int modX = Math.floorMod(blockX, fullSize);
                    int modZ = Math.floorMod(blockZ, fullSize);

                    boolean isRoad = modX >= plotSize || modZ >= plotSize;

                    for (int y = 1; y < 63; y++) chunkData.setBlock(x, y, z, Material.STONE);
                    chunkData.setBlock(x, 0, z, Material.BEDROCK);

                    if (isRoad) {
                        chunkData.setBlock(x, 63, z, Material.STRIPPED_SPRUCE_LOG);
                    } else {
                        chunkData.setBlock(x, 63, z, Material.GRASS_BLOCK);
                    }

                    // Plot-Rand (nur bei Plot, nicht Straße)
                    if (!isRoad && (modX == 0 || modZ == 0 || modX == plotSize - 1 || modZ == plotSize - 1)) {
                        chunkData.setBlock(x, 64, z, Material.PRISMARINE_SLAB); // unclaimed default
                    }

                    // Setze Biom auf Plains
                    biome.setBiome(x, z, Biome.PLAINS);
                }
            }
            return chunkData;
        }
    }

}
