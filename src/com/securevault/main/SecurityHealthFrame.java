
package com.securevault.main;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

import com.securevault.database.DatabaseConnection;

public class SecurityHealthFrame extends JFrame {

    private int userId;
    private JTextArea reportArea;

    public SecurityHealthFrame(int userId) {

        this.userId = userId;

        setTitle("SecureVault - Security Health");
        setSize(550, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel heading = new JLabel(
                "Security Health Overview",
                SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 22));

        reportArea = new JTextArea();
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 15));

        JButton refreshButton = new JButton("Refresh");

        refreshButton.addActionListener(e -> loadReport());

        add(heading, BorderLayout.NORTH);
        add(new JScrollPane(reportArea), BorderLayout.CENTER);
        add(refreshButton, BorderLayout.SOUTH);

        loadReport();
    }

    private int getCount(String tableName) throws SQLException {

        String sql = "SELECT COUNT(*) FROM " + tableName
                + " WHERE user_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private void loadReport() {

        try {

            int vaultCount = getCount("vault_entries");
            int fileCount = getCount("file_baselines");
            int logCount = getCount("audit_logs");

            reportArea.setText(
                    "       SECUREVAULT SECURITY REPORT\n"
                    + "========================================\n\n"

                    + "PASSWORD VAULT\n"
                    + "Saved credentials: " + vaultCount + "\n\n"

                    + "FILE INTEGRITY MONITOR\n"
                    + "Monitored files: " + fileCount + "\n\n"

                    + "AUDIT LOGS\n"
                    + "Recorded activities: " + logCount + "\n\n"

                    + "========================================\n"
                    + "Database connection: ACTIVE\n"
                    + "Password hashing: PBKDF2-HMAC-SHA256\n"
                    + "Encryption: AES-GCM\n"
                    + "File hashing: SHA-256\n\n"

                    + "Note: These are configuration and usage\n"
                    + "indicators, not a certified security score."
            );

        } catch (SQLException e) {

            reportArea.setText(
                    "Unable to generate security report."
            );

            e.printStackTrace();
        }
    }
}

