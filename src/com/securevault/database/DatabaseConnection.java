package com.securevault.database;





import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL =
            "jdbc:sqlite:data/securevault.db";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static void main(String[] args) {

        try (Connection connection = getConnection()) {

            System.out.println("SQLite connected successfully!");
            System.out.println("Database: securevault.db");
            System.out.println(new java.io.File("data/securevault.db").getAbsolutePath());
        } catch (SQLException e) {

            System.out.println("Database connection failed!");
            e.printStackTrace();
          
        }
    }


}
