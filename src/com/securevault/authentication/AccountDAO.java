
package com.securevault.authentication;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.securevault.database.DatabaseConnection;
import com.securevault.security.PasswordUtil;
import com.securevault.vault.VaultKeyManager;

public class AccountDAO {

    private VaultKeyManager keyManager = new VaultKeyManager();

    public boolean changePassword(int userId, String oldPassword,
                                  String newPassword) {

        if (oldPassword == null || newPassword == null ||
            newPassword.length() < 8 ||
            oldPassword.equals(newPassword)) {
            return false;
        }

        // Verify the old login password first.
        String sql = """
            SELECT password_hash, salt
            FROM users WHERE user_id = ?
            """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) return false;

                if (!PasswordUtil.verifyPassword(
                    oldPassword,
                    rs.getString("salt"),
                    rs.getString("password_hash"))) {
                    return false;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }

        // Change both passwords atomically if a vault exists.
        if (keyManager.hasVault(userId)) {
            return keyManager.changeAllPasswords(
                userId, oldPassword, newPassword
            );
        }

        // No vault exists: update the login password only.
        String newSalt = PasswordUtil.generateSalt();

        String newHash;

        try {
            newHash = PasswordUtil.hashPassword(newPassword, newSalt);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }  
        String updateSQL = """
            UPDATE users SET password_hash = ?, salt = ?
            WHERE user_id = ?
            """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(updateSQL)) {

            ps.setString(1, newHash);
            ps.setString(2, newSalt);
            ps.setInt(3, userId);

            return ps.executeUpdate() == 1;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean changeUsername(int userId, String newUsername) {

        if (newUsername == null || newUsername.trim().isEmpty()) {
            return false;
        }

        String sql = """
            UPDATE users SET username = ?
            WHERE user_id = ?
            """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, newUsername.trim());
            ps.setInt(2, userId);

            return ps.executeUpdate() == 1;

        } catch (Exception e) {
            return false;
        }
    }

    public String[] getAccountInfo(int userId) {

        String sql =
            "SELECT username, role FROM users WHERE user_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new String[] {
                        rs.getString("username"),
                        rs.getString("role")
                    };
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }
}
