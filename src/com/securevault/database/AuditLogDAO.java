
package com.securevault.database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AuditLogDAO {

    public boolean addLog(int userId, String action, String details) {

        String sql = """
                INSERT INTO audit_logs (user_id, action, details)
                VALUES (?, ?, ?)
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, action);
            ps.setString(3, details);

            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<String[]> getLogs(int userId) {

        List<String[]> logs = new ArrayList<>();

        String sql = """
                SELECT action, details, timestamp
                FROM audit_logs
                WHERE user_id = ?
                ORDER BY log_id DESC
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    logs.add(new String[] {
                            rs.getString("action"),
                            rs.getString("details"),
                            rs.getString("timestamp")
                    });
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return logs;
    }
}

