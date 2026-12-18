
package com.securevault.main;

import javax.swing.*;
import java.awt.*;

import com.securevault.authentication.LoginDAO;
import com.securevault.vault.VaultDAO;
import com.securevault.vault.VaultKeyManager;
import com.securevault.vault.PasswordVaultFrame;
import com.securevault.filemonitor.FileMonitorFrame;
import com.securevault.security.LinkCheckerFrame;
import com.securevault.database.AuditLogDAO;

public class DashboardFrame extends JFrame {

    private String username;
    private String role;

    private VaultDAO vaultDAO = new VaultDAO();
    private VaultKeyManager keyManager = new VaultKeyManager();
    private AuditLogDAO auditDAO = new AuditLogDAO();

    public DashboardFrame(String username) {

        this.username = username;
        this.role = new LoginDAO().getRole(username);

        setTitle("SecureVault - Dashboard");
        setSize(650, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(25, 30, 25, 30)
        );

        JLabel heading = new JLabel(
            "Welcome, " + username + " (" + role + ")!",
            SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 22));
        mainPanel.add(heading, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(
            new GridLayout(0, 2, 15, 15)
        );

        JButton vaultButton = new JButton("Password Vault");
        JButton fileButton = new JButton("File Integrity Monitor");
        JButton linkButton = new JButton("Link Checker");
        JButton healthButton = new JButton("Security Health");
        JButton auditButton = new JButton("Audit Logs");
        JButton settingsButton = new JButton("Settings");

        buttonPanel.add(vaultButton);
        buttonPanel.add(fileButton);
        buttonPanel.add(linkButton);
        buttonPanel.add(healthButton);
        buttonPanel.add(auditButton);
        buttonPanel.add(settingsButton);

        if ("ADMIN".equalsIgnoreCase(role)) {
            JButton adminButton = new JButton("Admin Panel");
            buttonPanel.add(adminButton);

            adminButton.addActionListener(e -> openAdminPanel());
        }

        mainPanel.add(buttonPanel, BorderLayout.CENTER);

        JButton logoutButton = new JButton("Logout");

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(logoutButton);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);

        vaultButton.addActionListener(e -> openPasswordVault());
        fileButton.addActionListener(e -> openFileMonitor());

        linkButton.addActionListener(e -> {
            logActivity("LINK CHECKER", "Opened Link Checker");
            new LinkCheckerFrame().setVisible(true);
        });

        healthButton.addActionListener(e -> {
            logActivity("SECURITY HEALTH", "Viewed security report");
            new SecurityHealthFrame(getUserId()).setVisible(true);
        });

        auditButton.addActionListener(e -> {
            logActivity("AUDIT LOGS", "Viewed audit logs");
            new AuditLogFrame(getUserId()).setVisible(true);
        });

        settingsButton.addActionListener(e -> {
            logActivity("SETTINGS", "Opened settings");
            new SettingsFrame(getUserId()).setVisible(true);
        });

        logoutButton.addActionListener(e -> {
            logActivity("LOGOUT", "User logged out");
            new LoginFrame().setVisible(true);
            dispose();
        });
    }

    private int getUserId() {
        return vaultDAO.getUserId(username);
    }

    private void logActivity(String action, String details) {
        int userId = getUserId();

        if (userId != -1) {
            auditDAO.addLog(userId, action, details);
        }
    }

    private void openAdminPanel() {

        if (!"ADMIN".equalsIgnoreCase(role)) {
            JOptionPane.showMessageDialog(
                this,
                "Access denied. Admin privileges required."
            );
            return;
        }

        logActivity("ADMIN PANEL", "Viewed registered users");

        new AdminPanelFrame().setVisible(true);
    }

    private void openPasswordVault() {

        int userId = getUserId();

        if (userId == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Unable to identify your account."
            );
            return;
        }

        JPasswordField passwordField = new JPasswordField();

        int result = JOptionPane.showConfirmDialog(
            this,
            passwordField,
            "Enter your account password to unlock the vault",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String password = new String(passwordField.getPassword());

        if (password.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Password cannot be empty."
            );
            return;
        }

        String masterKey;

        if (keyManager.hasVault(userId)) {

            masterKey = keyManager.unlockVault(userId, password);

            if (masterKey == null) {
                JOptionPane.showMessageDialog(
                    this,
                    "Incorrect password or vault could not be unlocked."
                );
                return;
            }

        } else {

            boolean initialized =
                keyManager.initializeVault(userId, password);

            if (!initialized) {
                JOptionPane.showMessageDialog(
                    this,
                    "Vault setup failed."
                );
                return;
            }

            masterKey = keyManager.unlockVault(userId, password);

            if (masterKey == null) {
                JOptionPane.showMessageDialog(
                    this,
                    "Vault unlocking failed."
                );
                return;
            }
        }

        logActivity("PASSWORD VAULT", "Vault opened");

        new PasswordVaultFrame(userId, masterKey).setVisible(true);
    }

    private void openFileMonitor() {

        int userId = getUserId();

        if (userId == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Unable to identify your account."
            );
            return;
        }

        logActivity("FILE MONITOR", "Opened File Integrity Monitor");

        new FileMonitorFrame(userId).setVisible(true);
    }
}
