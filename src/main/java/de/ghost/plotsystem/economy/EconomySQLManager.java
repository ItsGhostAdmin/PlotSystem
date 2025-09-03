package de.ghost.plotsystem.economy;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class EconomySQLManager {

    private Connection connection;

    public void connect() {
        try {
            String url = "jdbc:mysql://45.142.114.119:3306/citybuild?autoReconnect=true&useSSL=false";
            String user = "admin";
            String passwort = "2YWXntk06xQZ";
            connection = DriverManager.getConnection(url, user, passwort);
            System.out.println("Economy verbunden");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void createTable() {
        try (PreparedStatement ps = connection.prepareStatement(
                "CREATE TABLE IF NOT EXISTS economy (" +
                        "uuid VARCHAR(36) NOT NULL PRIMARY KEY," +
                        "money DOUBLE NOT NULL DEFAULT 0," +
                        "bank DOUBLE NOT NULL DEFAULT 0" +
                        ")"
        )) {
            ps.executeUpdate();
            System.out.println("[MySQL] Tabelle 'economy' wurde überprüft/erstellt.");
        } catch (SQLException e) {
            System.err.println("[MySQL] Fehler beim Erstellen der Tabelle 'economy':");
            e.printStackTrace();
        }
    }

    public void disconnect() {
        try {
            if (connection != null) connection.close();
        } catch (SQLException e) {
            e.printStackTrace();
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
