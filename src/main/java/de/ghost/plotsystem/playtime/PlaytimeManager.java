package de.ghost.plotsystem.playtime;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.UUID;

public class PlaytimeManager implements Listener {

    private final PlaytimeDatabase db;
    private final HashMap<UUID, Long> sessionStart = new HashMap<>();

    public PlaytimeManager(PlaytimeDatabase db) {
        this.db = db;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();

        sessionStart.put(uuid, System.currentTimeMillis() / 1000);
        createPlayerEntryIfNotExists(player);
    }


    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        savePlaytime(e.getPlayer());
        sessionStart.remove(e.getPlayer().getUniqueId());
    }

    public void savePlaytime(Player p) {
        UUID uuid = p.getUniqueId();
        String name = p.getName();
        long joinTime = sessionStart.getOrDefault(uuid, System.currentTimeMillis() / 1000);
        long playedSeconds = (System.currentTimeMillis() / 1000) - joinTime;

        try {
            PreparedStatement ps = db.getConnection().prepareStatement(
                    "INSERT INTO playtime (uuid, name, seconds) VALUES (?, ?, ?) " +
                            "ON DUPLICATE KEY UPDATE name=?, seconds=seconds + ?");

            ps.setString(1, uuid.toString());
            ps.setString(2, name);
            ps.setString(3, String.valueOf(playedSeconds));
            ps.setString(4, name);
            ps.setString(5, String.valueOf(playedSeconds));
            ps.executeUpdate();
            ps.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public long getPlaytime(UUID uuid) {
        long dbSeconds = 0;

        try {
            PreparedStatement ps = db.getConnection().prepareStatement(
                    "SELECT seconds FROM playtime WHERE uuid = ?");
            ps.setString(1, uuid.toString());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                dbSeconds = rs.getLong("seconds");
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        if (sessionStart.containsKey(uuid)) {
            long sessionTime = (System.currentTimeMillis() / 1000) - sessionStart.get(uuid);
            return dbSeconds + sessionTime;
        }

        return dbSeconds;
    }

    public void saveAllOnlinePlayers() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            savePlaytime(player);
        }
    }

    public void createPlayerEntryIfNotExists(Player player) {
        UUID uuid = player.getUniqueId();
        String name = player.getName();

        try {
            PreparedStatement ps = db.getConnection().prepareStatement(
                    "INSERT IGNORE INTO playtime (uuid, name, seconds) VALUES (?, ?, 0)");
            ps.setString(1, uuid.toString());
            ps.setString(2, name);
            ps.executeUpdate();
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateOnlinePlaytimes() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            UUID uuid = player.getUniqueId();

            try {
                PreparedStatement ps = db.getConnection().prepareStatement(
                        "UPDATE playtime SET seconds = seconds + 1 WHERE uuid = ?");
                ps.setString(1, uuid.toString());
                ps.executeUpdate();
                ps.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public PlaytimeDatabase getDb() {
        return db;
    }

}
