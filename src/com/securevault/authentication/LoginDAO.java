
package com.securevault.authentication;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.securevault.database.DatabaseConnection;
import com.securevault.security.PasswordUtil;

public class LoginDAO {

    public boolean loginUser(String username, String password) {

        String sql = """
                SELECT password_hash, salt
                FROM users
                WHERE username = ?
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String hash = rs.getString("password_hash");
                    String salt = rs.getString("salt");

                    return PasswordUtil.verifyPassword(
                            password, salt, hash
                    );
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public String getRole(String username) {

        String sql = "SELECT role FROM users WHERE username = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getString("role");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return "USER";
    }
}
