package de.ghost.plotsystem.jobs;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class JobManager {

    private static final Map<UUID, JobPlayer> players = new HashMap<>();

    public static void init() {
        players.putAll(JobStorage.loadAll());
    }

    public static void saveAll() {
        JobStorage.saveAll(players);
    }

    public static JobPlayer get(UUID uuid) {
        return players.computeIfAbsent(uuid, id -> new JobPlayer());
    }

    public static void setJob(UUID uuid, JobType type) {
        var player = get(uuid);
        player.setJob(type); // Richtig!
    }

}
