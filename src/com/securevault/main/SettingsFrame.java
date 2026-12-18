
package com.securevault.main;

import javax.swing.*;
import java.awt.*;

import com.securevault.authentication.AccountDAO;
import com.securevault.vault.VaultKeyManager;

public class SettingsFrame extends JFrame {

    private int userId;

    private AccountDAO accountDAO = new AccountDAO();
    private VaultKeyManager keyManager = new VaultKeyManager();

    private JLabel usernameLabel;
    private JLabel roleLabel;
    private JLabel vaultLabel;

    public SettingsFrame(int userId) {

        this.userId = userId;

        setTitle("SecureVault - Settings");
        setSize(500, 420);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(0, 1, 12, 12));
        panel.setBorder(
            BorderFactory.createEmptyBorder(25, 35, 25, 35)
        );

        JLabel heading = new JLabel(
            "Account Settings", SwingConstants.CENTER
        );
        heading.setFont(new Font("Arial", Font.BOLD, 23));

        usernameLabel = new JLabel();
        roleLabel = new JLabel();
        vaultLabel = new JLabel();

        JButton changeUsernameButton =
            new JButton("Change Username");

        JButton changePasswordButton =
            new JButton("Change Password");

        JButton refreshButton = new JButton("Refresh Information");

        JButton closeButton = new JButton("Close");

        panel.add(heading);
        panel.add(usernameLabel);
        panel.add(roleLabel);
        panel.add(vaultLabel);
        panel.add(changeUsernameButton);
        panel.add(changePasswordButton);
        panel.add(refreshButton);
        panel.add(closeButton);

        add(panel);

        changeUsernameButton.addActionListener(
            e -> changeUsername()
        );

        changePasswordButton.addActionListener(
            e -> changePassword()
        );

        refreshButton.addActionListener(
            e -> loadInformation()
        );

        closeButton.addActionListener(e -> dispose());

        loadInformation();
    }

    private void loadInformation() {

        String[] info = accountDAO.getAccountInfo(userId);

        if (info == null) {
            usernameLabel.setText("Username: unavailable");
            roleLabel.setText("Role: unavailable");
            vaultLabel.setText("Vault: unavailable");
            return;
        }

        usernameLabel.setText("Username: " + info[0]);
        roleLabel.setText("Account Role: " + info[1]);

        vaultLabel.setText(
            "Password Vault: " +
            (keyManager.hasVault(userId) ? "Initialized" : "Not initialized")
        );
    }

    private void changeUsername() {

        String newUsername = JOptionPane.showInputDialog(
            this,
            "Username updated. Please log out and log in again."
        );

        if (newUsername == null) return;

        newUsername = newUsername.trim();

        if (newUsername.isEmpty()) {
            JOptionPane.showMessageDialog(
                this, "Username cannot be empty."
            );
            return;
        }

        if (accountDAO.changeUsername(userId, newUsername)) {

            JOptionPane.showMessageDialog(
                this, "Username updated successfully. Please log in again."
            );

            loadInformation();

        } else {
            JOptionPane.showMessageDialog(
                this,
                "Username update failed. It may already be taken."
            );
        }
    }

    private void changePassword() {

        JPasswordField oldField = new JPasswordField();
        JPasswordField newField = new JPasswordField();
        JPasswordField confirmField = new JPasswordField();

        JPanel form = new JPanel(new GridLayout(0, 1, 5, 5));

        form.add(new JLabel("Current Password:"));
        form.add(oldField);

        form.add(new JLabel("New Password:"));
        form.add(newField);

        form.add(new JLabel("Confirm New Password:"));
        form.add(confirmField);

        int result = JOptionPane.showConfirmDialog(
            this,
            form,
            "Change Password",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) return;

        String oldPassword =
            new String(oldField.getPassword());

        String newPassword =
            new String(newField.getPassword());

        String confirmPassword =
            new String(confirmField.getPassword());

        if (newPassword.length() < 8) {
            JOptionPane.showMessageDialog(
                this, "New password must contain at least 8 characters."
            );
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(
                this, "New passwords do not match."
            );
            return;
        }

        boolean success = accountDAO.changePassword(
            userId, oldPassword, newPassword
        );

        if (success) {
            JOptionPane.showMessageDialog(
                this,
                "Password changed successfully. Please log in again."
            );
        } else {
            JOptionPane.showMessageDialog(
                this,
                "Password change failed. Check your current password."
            );
        }
    }
}
