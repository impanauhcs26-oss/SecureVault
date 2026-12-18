
package com.securevault.vault;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.securevault.database.DatabaseConnection;
import com.securevault.security.EncryptionUtil;

public class VaultDAO {

    // Find the database ID of a user
    public int getUserId(String username) {

        String sql = "SELECT user_id FROM users WHERE username = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("user_id");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return -1;
    }

    // Save encrypted credentials
    public boolean saveCredential(
            int userId,
            String masterKey,
            String title,
            String website,
            String username,
            String password) {

        String sql = """
            INSERT INTO vault_entries
            (user_id, title, website, encrypted_username,
             encrypted_password)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String encryptedUsername =
                    EncryptionUtil.encrypt(username, masterKey);

            String encryptedPassword =
                    EncryptionUtil.encrypt(password, masterKey);

            ps.setInt(1, userId);
            ps.setString(2, title);
            ps.setString(3, website);
            ps.setString(4, encryptedUsername);
            ps.setString(5, encryptedPassword);

            ps.executeUpdate();

            System.out.println("Credential saved successfully!");
            return true;

        } catch (Exception e) {
            System.out.println("Unable to save credential.");
            e.printStackTrace();
            return false;
        }
    }

    // Retrieve and decrypt credentials
    public List<String[]> getCredentials(
            int userId, String masterKey) {

        List<String[]> credentials = new ArrayList<>();

        String sql = """
            SELECT entry_id, title, website,
                   encrypted_username, encrypted_password
            FROM vault_entries
            WHERE user_id = ?
            """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    String decryptedUsername =
                            EncryptionUtil.decrypt(
                                    rs.getString("encrypted_username"),
                                    masterKey
                            );

                    String decryptedPassword =
                            EncryptionUtil.decrypt(
                                    rs.getString("encrypted_password"),
                                    masterKey
                            );

                    credentials.add(new String[] {
                        String.valueOf(rs.getInt("entry_id")),
                        rs.getString("title"),
                        rs.getString("website"),
                        decryptedUsername,
                        decryptedPassword
                    });
                }
            }

        } catch (Exception e) {
            System.out.println("Unable to retrieve credentials.");
            e.printStackTrace();
        }

        return credentials;
    }

    // Delete a saved credential
    public boolean deleteCredential(int entryId, int userId) {

        String sql = """
            DELETE FROM vault_entries
            WHERE entry_id = ? AND user_id = ?
            """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, entryId);
            ps.setInt(2, userId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}

