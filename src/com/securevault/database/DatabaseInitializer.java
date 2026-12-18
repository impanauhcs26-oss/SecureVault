
package com.securevault.database;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {

    public static void createTables() {

        String users = """
            CREATE TABLE IF NOT EXISTS users (
                user_id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT NOT NULL UNIQUE,
                password_hash TEXT NOT NULL,
                salt TEXT NOT NULL,
                role TEXT NOT NULL DEFAULT 'USER'
            )
            """;

        String vaultEntries = """
            CREATE TABLE IF NOT EXISTS vault_entries (
                entry_id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL,
                title TEXT NOT NULL,
                website TEXT,
                encrypted_username TEXT,
                encrypted_password TEXT,
                nonce TEXT,
                created_at TEXT DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (user_id) REFERENCES users(user_id)
            )
            """;

        String vaultKeys = """
            CREATE TABLE IF NOT EXISTS vault_keys (
                user_id INTEGER PRIMARY KEY,
                key_salt TEXT NOT NULL,
                encrypted_master_key TEXT NOT NULL,
                FOREIGN KEY (user_id) REFERENCES users(user_id)
            )
            """;

        String fileBaselines = """
            CREATE TABLE IF NOT EXISTS file_baselines (
                file_id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL,
                file_path TEXT NOT NULL,
                file_hash TEXT NOT NULL,
                last_checked TEXT,
                FOREIGN KEY (user_id) REFERENCES users(user_id)
            )
            """;

        String auditLogs = """
            CREATE TABLE IF NOT EXISTS audit_logs (
                log_id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER,
                action TEXT NOT NULL,
                details TEXT,
                timestamp TEXT DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (user_id) REFERENCES users(user_id)
            )
            """;

        String appSettings = """
            CREATE TABLE IF NOT EXISTS app_settings (
                setting_id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL,
                setting_name TEXT NOT NULL,
                setting_value TEXT,
                FOREIGN KEY (user_id) REFERENCES users(user_id)
            )
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement()) {

            statement.execute(users);
            statement.execute(vaultEntries);
            statement.execute(vaultKeys);
            statement.execute(fileBaselines);
            statement.execute(auditLogs);
            statement.execute(appSettings);

            System.out.println(
                "All database tables created successfully!"
            );

        } catch (SQLException e) {

            System.out.println("Database initialization failed!");
            e.printStackTrace();

        }
    }

    public static void main(String[] args) {
        createTables();
    }
}
