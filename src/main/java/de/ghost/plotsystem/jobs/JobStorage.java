package de.ghost.plotsystem.jobs;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class JobStorage {

    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private static final Path path = Paths.get("plugins/JobsPlugin/data.json");

    public static Map<UUID, JobPlayer> loadAll() {
        if (!Files.exists(path)) return new HashMap<>();
        try (Reader r = Files.newBufferedReader(path)) {
            Type type = new TypeToken<Map<String, JobPlayer>>() {}.getType();
            Map<String, JobPlayer> rawMap = gson.fromJson(r, type);

            Map<UUID, JobPlayer> uuidMap = new HashMap<>();
            for (Map.Entry<String, JobPlayer> entry : rawMap.entrySet()) {
                UUID uuid = UUID.fromString(entry.getKey());
                uuidMap.put(uuid, entry.getValue());
            }
            return uuidMap;
        } catch (IOException | IllegalArgumentException e) {
            e.printStackTrace();
            return new HashMap<>();
        }
    }

    public static void saveAll(Map<UUID, JobPlayer> players) {
        try {
            Files.createDirectories(path.getParent());

            // UUID → String für JSON
            Map<String, JobPlayer> saveMap = new HashMap<>();
            for (Map.Entry<UUID, JobPlayer> entry : players.entrySet()) {
                saveMap.put(entry.getKey().toString(), entry.getValue());
            }

            try (Writer w = Files.newBufferedWriter(path)) {
                gson.toJson(saveMap, w);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
