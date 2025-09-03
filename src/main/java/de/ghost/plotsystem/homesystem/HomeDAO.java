package de.ghost.plotsystem.homesystem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HomeDAO {

    private final Database db;

    public HomeDAO(Database db) {
        this.db = db;
    }

    public void createTableIfNotExists() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS homes (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "uuid VARCHAR(36) NOT NULL," +
                "name VARCHAR(32) NOT NULL," +
                "world VARCHAR(64) NOT NULL," +
                "x DOUBLE NOT NULL," +
                "y DOUBLE NOT NULL," +
                "z DOUBLE NOT NULL," +
                "yaw FLOAT NOT NULL," +
                "pitch FLOAT NOT NULL," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "UNIQUE KEY uuid_name (uuid, name)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;";
        try (Connection c = db.getConnection(); Statement st = c.createStatement()) {
            st.executeUpdate(sql);
        }
    }

    public boolean upsertHome(Home home) throws SQLException {
        String sql = "INSERT INTO homes (uuid, name, world, x, y, z, yaw, pitch) VALUES (?,?,?,?,?,?,?,?) " +
                "ON DUPLICATE KEY UPDATE world=VALUES(world), x=VALUES(x), y=VALUES(y), z=VALUES(z), yaw=VALUES(yaw), pitch=VALUES(pitch)";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, home.getUuid());
            ps.setString(2, home.getName().toLowerCase());
            ps.setString(3, home.getWorld());
            ps.setDouble(4, home.getX());
            ps.setDouble(5, home.getY());
            ps.setDouble(6, home.getZ());
            ps.setFloat(7, home.getYaw());
            ps.setFloat(8, home.getPitch());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteHome(String uuid, String name) throws SQLException {
        String sql = "DELETE FROM homes WHERE uuid=? AND name=?";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, uuid);
            ps.setString(2, name.toLowerCase());
            return ps.executeUpdate() > 0;
        }
    }

    public Home getHome(String uuid, String name) throws SQLException {
        String sql = "SELECT uuid,name,world,x,y,z,yaw,pitch FROM homes WHERE uuid=? AND name=?";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, uuid);
            ps.setString(2, name.toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Home(
                            rs.getString("uuid"),
                            rs.getString("name"),
                            rs.getString("world"),
                            rs.getDouble("x"),
                            rs.getDouble("y"),
                            rs.getDouble("z"),
                            rs.getFloat("yaw"),
                            rs.getFloat("pitch")
                    );
                }
            }
        }
        return null;
    }

    public List<Home> getHomes(String uuid) throws SQLException {
        String sql = "SELECT uuid,name,world,x,y,z,yaw,pitch FROM homes WHERE uuid=? ORDER BY name ASC";
        List<Home> list = new ArrayList<>();
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, uuid);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Home(
                            rs.getString("uuid"),
                            rs.getString("name"),
                            rs.getString("world"),
                            rs.getDouble("x"),
                            rs.getDouble("y"),
                            rs.getDouble("z"),
                            rs.getFloat("yaw"),
                            rs.getFloat("pitch")
                    ));
                }
            }
        }
        return list;
    }

    public int countHomes(String uuid) throws SQLException {
        String sql = "SELECT COUNT(*) FROM homes WHERE uuid=?";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, uuid);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return 0;
    }

}
