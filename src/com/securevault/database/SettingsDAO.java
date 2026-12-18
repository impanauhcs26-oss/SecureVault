
package com.securevault.database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SettingsDAO {

    public boolean saveSetting(
            int userId, String name, String value) {

        String updateSQL = """
                UPDATE app_settings
                SET setting_value = ?
                WHERE user_id = ? AND setting_name = ?
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(updateSQL)) {

            ps.setString(1, value);
            ps.setInt(2, userId);
            ps.setString(3, name);

            int updated = ps.executeUpdate();

            if (updated == 0) {

                String insertSQL = """
                        INSERT INTO app_settings
                        (user_id, setting_name, setting_value)
                        VALUES (?, ?, ?)
                        """;

                try (PreparedStatement insert =
                             con.prepareStatement(insertSQL)) {

                    insert.setInt(1, userId);
                    insert.setString(2, name);
                    insert.setString(3, value);

                    insert.executeUpdate();
                }
            }

            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<String[]> getSettings(int userId) {

        List<String[]> settings = new ArrayList<>();

        String sql = """
                SELECT setting_name, setting_value
                FROM app_settings
                WHERE user_id = ?
                ORDER BY setting_name
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    settings.add(new String[] {
                            rs.getString("setting_name"),
                            rs.getString("setting_value")
                    });
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return settings;
    }

    public boolean deleteSetting(int userId, String name) {

        String sql = """
                DELETE FROM app_settings
                WHERE user_id = ? AND setting_name = ?
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, name);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}

