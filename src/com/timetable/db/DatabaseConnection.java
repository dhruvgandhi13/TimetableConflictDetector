package com.timetable.db;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Manages JDBC database connections using DriverManager.
 * Reads connection settings from data/db.properties (supports SQLite and MySQL).
 */
public class DatabaseConnection {

    private static final String DEFAULT_CONFIG_PATH = "data/db.properties";
    private final String dbType;
    private final String url;
    private final String user;
    private final String password;

    public DatabaseConnection() {
        this(DEFAULT_CONFIG_PATH);
    }

    public DatabaseConnection(String configPath) {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(configPath)) {
            props.load(fis);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + configPath + ". Start with run.bat.", e);
        }
        this.dbType = "mysql";
        this.url = props.getProperty("db.url", "").trim();
        if (!url.startsWith("jdbc:mysql:")) throw new IllegalArgumentException("MySQL URL required");
        this.user = props.getProperty("db.user", "").trim();
        if (user.isEmpty()) throw new IllegalArgumentException("Set db.user in data/db.properties");
        if (System.console() == null) throw new IllegalStateException("Launch run.bat in a terminal.");
        char[] input = System.console().readPassword("MySQL password for %s: ", user);
        if (input == null) throw new IllegalStateException("Login cancelled");
        this.password = new String(input);
        java.util.Arrays.fill(input, ' ');
        loadDriver();
    }

    /**
     * Direct constructor for custom/test JDBC URLs.
     */
    public DatabaseConnection(String dbType, String url, String user, String password) {
        this.dbType = dbType.trim().toLowerCase();
        this.url = url.trim();
        this.user = user != null ? user.trim() : "";
        this.password = password != null ? password.trim() : "";
        loadDriver();
    }

    private void loadDriver() {
        try {
            if ("mysql".equals(dbType)) {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } else {
                Class.forName("org.sqlite.JDBC");
                ensureDataDirectoryExists();
            }
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(
                "JDBC Driver not found for '" + dbType + "'. Ensure the driver JAR is inside the lib/ folder.", e);
        }
    }

    private void ensureDataDirectoryExists() {
        if (url.startsWith("jdbc:sqlite:")) {
            String pathPart = url.substring("jdbc:sqlite:".length());
            if (!":memory:".equals(pathPart)) {
                File dbFile = new File(pathPart);
                if (dbFile.getParentFile() != null && !dbFile.getParentFile().exists()) {
                    dbFile.getParentFile().mkdirs();
                }
            }
        }
    }

    /**
     * Opens a new JDBC Connection via DriverManager.
     * Enables foreign key enforcement for SQLite connections.
     */
    public Connection getConnection() throws SQLException {
        Connection conn;
        if (user.isEmpty()) {
            conn = DriverManager.getConnection(url);
        } else {
            conn = DriverManager.getConnection(url, user, password);
        }

        if ("sqlite".equals(dbType)) {
            try (Statement st = conn.createStatement()) {
                st.execute("PRAGMA foreign_keys = ON;");
            }
        }
        return conn;
    }

    public String getDbType() {
        return dbType;
    }

    public String getUrl() {
        return url;
    }

    /**
     * Retrieves live JDBC driver and database metadata using DatabaseMetaData.
     */
    public String getConnectionInfoSummary() {
        try (Connection conn = getConnection()) {
            DatabaseMetaData meta = conn.getMetaData();
            return String.format("%s %s | Driver: %s (%s) | URL: %s",
                    meta.getDatabaseProductName(),
                    meta.getDatabaseProductVersion(),
                    meta.getDriverName(),
                    meta.getDriverVersion(),
                    url);
        } catch (SQLException e) {
            return "Connection failed: " + e.getMessage();
        }
    }
}
