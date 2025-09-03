package de.ghost.plotsystem.homesystem;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class Database {

    private final String host;
    private final int port;
    private final String database;
    private final String user;
    private final String password;
    private final boolean useSSL;
    private final boolean autoReconnect;

    private Connection connection;


    public Database(String host, int port, String database, String user, String password, boolean useSSL, boolean autoReconnect) {
        this.host = host;
        this.port = port;
        this.database = database;
        this.user = user;
        this.password = password;
        this.useSSL = useSSL;
        this.autoReconnect = autoReconnect;
    }

    public synchronized void open() throws SQLException {
        closeQuietly();
        String url = "jdbc:mysql://" + host + ":" + port + "/" + database + "?useUnicode=true&characterEncoding=utf8&serverTimezone=UTC"
                + "&useSSL=" + useSSL + "&autoReconnect=" + autoReconnect;
        Properties props = new Properties();
        props.setProperty("user", user);
        props.setProperty("password", password);
        connection = DriverManager.getConnection(url, props);
    }

    public synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            open();
        }
        return connection;
    }

    public synchronized void closeQuietly() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException ignored) {}
            connection = null;
        }
    }

}
