package de.ghost.plotsystem.playtime;

import de.ghost.plotsystem.main.Main;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class PlaytimeDatabase {

    private Connection connection;

    public void connect() {
        String url = "jdbc:mysql://45.142.114.119:3306/citybuild?autoReconnect=true&useSSL=false";
        String user = "admin";
        String passwort = "2YWXntk06xQZ";

        try {
            connection = DriverManager.getConnection(url, user, passwort);
            Main.getInstance().getLogger().info("MySQL Verbindung hergestellt");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void disconnect() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                Main.getInstance().getLogger().info("MySQL Verbindung geschlossen");
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS playtime (" +
                "uuid VARCHAR(36) PRIMARY KEY, " +
                "name VARCHAR(16), " +
                "seconds BIGINT)";
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(sql);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed() || !connection.isValid(2)) {
                connect();
            }
        } catch (SQLException e) {
            connect();
        }
        return connection;
    }

}
