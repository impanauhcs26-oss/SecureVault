
package com.securevault.authentication;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

import com.securevault.database.DatabaseConnection;
import com.securevault.security.PasswordUtil;

public class AdminSetup {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        try (Connection con = DatabaseConnection.getConnection()) {

            String checkSQL =
                    "SELECT COUNT(*) FROM users WHERE role = 'ADMIN'";

            try (PreparedStatement check =
                         con.prepareStatement(checkSQL);
                 ResultSet rs = check.executeQuery()) {

                rs.next();

                if (rs.getInt(1) > 0) {
                    System.out.println(
                            "An Admin account already exists."
                    );
                    return;
                }
            }

            System.out.println("=== SECUREVAULT ADMIN SETUP ===");

            System.out.print("Enter Admin username: ");
            String username = scanner.nextLine().trim();

            System.out.print("Enter Admin password: ");
            String password = scanner.nextLine();

            if (username.isEmpty() || password.length() < 8) {
                System.out.println(
                        "Username cannot be empty and password must have at least 8 characters."
                );
                return;
            }

            String salt = PasswordUtil.generateSalt();

            String hash = PasswordUtil.hashPassword(
                    password, salt
            );

            String insertSQL = """
                    INSERT INTO users
                    (username, password_hash, salt, role)
                    VALUES (?, ?, ?, 'ADMIN')
                    """;

            try (PreparedStatement insert =
                         con.prepareStatement(insertSQL)) {

                insert.setString(1, username);
                insert.setString(2, hash);
                insert.setString(3, salt);

                insert.executeUpdate();

                System.out.println(
                        "Admin account created successfully!"
                );
            }

        } catch (Exception e) {
            System.out.println("Admin setup failed.");
            e.printStackTrace();
        }
    }
}

