
package com.securevault.authentication;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import com.securevault.database.DatabaseConnection;
import com.securevault.security.PasswordUtil;

public class UserDAO {

    public boolean registerUser(String username, String password) {

        if (username == null || username.isBlank()
                || password == null || password.isEmpty()) {
            System.out.println("Username and password are required.");
            return false;
        }

        try {

            // Generate a unique salt
            String salt = PasswordUtil.generateSalt();

            // Hash the password
            String hash = PasswordUtil.hashPassword(password, salt);

            String sql = """
                INSERT INTO users (username, password_hash, salt, role)
                VALUES (?, ?, ?, ?)
                """;

            try (Connection connection = DatabaseConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, username);
                statement.setString(2, hash);
                statement.setString(3, salt);
                statement.setString(4, "USER");

                statement.executeUpdate();

                System.out.println("Registration successful!");
                return true;
            }

        } catch (SQLException e) {

            if (e.getMessage() != null
                    && e.getMessage().contains("UNIQUE")) {
                System.out.println("Username already exists.");
            } else {
                System.out.println("Registration failed.");
                e.printStackTrace();
            }

        } catch (Exception e) {
            System.out.println("Password processing failed.");
            e.printStackTrace();
        }

        return false;
    }
}
