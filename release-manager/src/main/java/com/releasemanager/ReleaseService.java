package com.releasemanager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ReleaseService {

    public synchronized int handleDeploy(String serviceName, int serviceVersion) throws SQLException {
        try (Connection conn = Database.getConnection()) {

            Integer currentVersion = getCurrentVersion(conn, serviceName);
            boolean versionChanged;

            if (currentVersion == null) {
                insertService(conn, serviceName, serviceVersion);
                versionChanged = true;
            } else if (!currentVersion.equals(serviceVersion)) {
                updateService(conn, serviceName, serviceVersion);
                versionChanged = true;
            } else {
                versionChanged = false;
            }

            if (versionChanged) {
                return createSystemVersionSnapshot(conn);
            }

            return getLatestSystemVersion(conn);
        }
    }

    public List<ServiceEntry> getServicesForVersion(int systemVersion) throws SQLException {
        List<ServiceEntry> result = new ArrayList<>();

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT service_name, version_number FROM system_version_entry WHERE system_version_id = ?")) {
            ps.setInt(1, systemVersion);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                result.add(new ServiceEntry(rs.getString("service_name"), rs.getInt("version_number")));
            }
        }

        return result;
    }

    private Integer getCurrentVersion(Connection conn, String serviceName) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT version_number FROM service_deployment WHERE service_name = ?")) {
            ps.setString(1, serviceName);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("version_number");
            }
            return null;
        }
    }

    private void insertService(Connection conn, String serviceName, int version) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO service_deployment (service_name, version_number) VALUES (?, ?)")) {
            ps.setString(1, serviceName);
            ps.setInt(2, version);
            ps.executeUpdate();
        }
    }

    private void updateService(Connection conn, String serviceName, int version) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE service_deployment SET version_number = ? WHERE service_name = ?")) {
            ps.setInt(1, version);
            ps.setString(2, serviceName);
            ps.executeUpdate();
        }
    }

    private int createSystemVersionSnapshot(Connection conn) throws SQLException {
        int newId;
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO system_version (created_at) VALUES (CURRENT_TIMESTAMP)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            keys.next();
            newId = keys.getInt(1);
        }

        try (PreparedStatement select = conn.prepareStatement(
                     "SELECT service_name, version_number FROM service_deployment");
             PreparedStatement insert = conn.prepareStatement(
                     "INSERT INTO system_version_entry (system_version_id, service_name, version_number) VALUES (?, ?, ?)")) {

            ResultSet rs = select.executeQuery();
            while (rs.next()) {
                insert.setInt(1, newId);
                insert.setString(2, rs.getString("service_name"));
                insert.setInt(3, rs.getInt("version_number"));
                insert.addBatch();
            }
            insert.executeBatch();
        }

        return newId;
    }

    private int getLatestSystemVersion(Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT MAX(id) FROM system_version")) {
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1);
        }
    }

    public static class ServiceEntry {
        private final String name;
        private final int version;

        public ServiceEntry(String name, int version) {
            this.name = name;
            this.version = version;
        }

        public String getName() { return name; }
        public int getVersion() { return version; }
    }
}
