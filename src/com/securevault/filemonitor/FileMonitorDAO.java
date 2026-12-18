
package com.securevault.filemonitor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.securevault.database.DatabaseConnection;
import com.securevault.security.FileHashUtil;

public class FileMonitorDAO {

    // Save a new file baseline
    public boolean addFile(int userId, String filePath) {

        String sql = """
                INSERT INTO file_baselines
                (user_id, file_path, file_hash)
                VALUES (?, ?, ?)
                """;

        try {

            String hash = FileHashUtil.calculateHash(filePath);

            try (Connection connection =
                         DatabaseConnection.getConnection();
                 PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setInt(1, userId);
                statement.setString(2, filePath);
                statement.setString(3, hash);

                statement.executeUpdate();

                return true;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Retrieve the saved hash
    public String getSavedHash(int fileId, int userId) {

        String sql = """
                SELECT file_hash
                FROM file_baselines
                WHERE file_id = ? AND user_id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, fileId);
            statement.setInt(2, userId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return result.getString("file_hash");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // Get the current hash of a monitored file
    public String getCurrentHash(String filePath) {

        try {
            return FileHashUtil.calculateHash(filePath);

        } catch (Exception e) {
            return null;
        }
    }

    // Update the saved baseline
    public boolean updateBaseline(int fileId, int userId,
                                  String newHash) {

        String sql = """
                UPDATE file_baselines
                SET file_hash = ?, last_checked = CURRENT_TIMESTAMP
                WHERE file_id = ? AND user_id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, newHash);
            statement.setInt(2, fileId);
            statement.setInt(3, userId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Delete a monitored file
    public boolean deleteFile(int fileId, int userId) {

        String sql = """
                DELETE FROM file_baselines
                WHERE file_id = ? AND user_id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, fileId);
            statement.setInt(2, userId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}

