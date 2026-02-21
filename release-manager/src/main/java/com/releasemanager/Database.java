package com.releasemanager;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {

    private static final String URL = "jdbc:h2:mem:releasedb;DB_CLOSE_DELAY=-1";
    private static final String USER = "sa";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void initialize() throws SQLException {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS service_deployment (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    service_name VARCHAR(255) UNIQUE NOT NULL,
                    version_number INT NOT NULL
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS system_version (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS system_version_entry (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    system_version_id BIGINT NOT NULL,
                    service_name VARCHAR(255) NOT NULL,
                    version_number INT NOT NULL,
                    FOREIGN KEY (system_version_id) REFERENCES system_version(id)
                )
            """);
        }
    }

    public static void reset() throws SQLException {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM system_version_entry");
            stmt.execute("DELETE FROM system_version");
            stmt.execute("DELETE FROM service_deployment");
            stmt.execute("ALTER TABLE system_version ALTER COLUMN id RESTART WITH 1");
            stmt.execute("ALTER TABLE system_version_entry ALTER COLUMN id RESTART WITH 1");
            stmt.execute("ALTER TABLE service_deployment ALTER COLUMN id RESTART WITH 1");
        }
    }
}
