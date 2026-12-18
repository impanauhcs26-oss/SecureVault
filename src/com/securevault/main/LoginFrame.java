
package com.securevault.main;

import javax.swing.*;
import java.awt.*;

import com.securevault.authentication.UserDAO;
import com.securevault.authentication.LoginDAO;

public class LoginFrame extends JFrame {

    private JTextField loginUsername;
    private JPasswordField loginPassword;

    private JTextField registerUsername;
    private JPasswordField registerPassword;
    private JPasswordField confirmPassword;

    private UserDAO userDAO = new UserDAO();
    private LoginDAO loginDAO = new LoginDAO();

    public LoginFrame() {

        setTitle("SecureVault - Secure Password Manager");
        setSize(450, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();

        // LOGIN PANEL
        JPanel loginPanel = new JPanel(new GridLayout(5, 1, 10, 10));
        loginPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        loginPanel.add(new JLabel("Username:"));
        loginUsername = new JTextField();
        loginPanel.add(loginUsername);

        loginPanel.add(new JLabel("Password:"));
        loginPassword = new JPasswordField();
        loginPanel.add(loginPassword);

        JButton loginButton = new JButton("Login");
        loginPanel.add(loginButton);

        loginButton.addActionListener(e -> login());

        // REGISTRATION PANEL
        JPanel registerPanel = new JPanel(new GridLayout(6, 1, 10, 10));
        registerPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        registerPanel.add(new JLabel("Choose Username:"));
        registerUsername = new JTextField();
        registerPanel.add(registerUsername);

        registerPanel.add(new JLabel("Choose Password:"));
        registerPassword = new JPasswordField();
        registerPanel.add(registerPassword);

        registerPanel.add(new JLabel("Confirm Password:"));
        confirmPassword = new JPasswordField();
        registerPanel.add(confirmPassword);

        JButton registerButton = new JButton("Create Account");

        JPanel registerButtonPanel = new JPanel();
        registerButtonPanel.add(registerButton);
        registerPanel.add(registerButtonPanel);

        registerButton.addActionListener(e -> register());

        tabs.addTab("Login", loginPanel);
        tabs.addTab("Register", registerPanel);

        add(tabs);

    }

    private void login() {

        String username = loginUsername.getText();
        String password = new String(loginPassword.getPassword());

        if (loginDAO.loginUser(username, password)) {

            DashboardFrame dashboard = new DashboardFrame(username);

            dashboard.setVisible(true);

            dispose();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Invalid username or password."
            );
        }
    }

    /**
     * 
     */
    private void register() {

        String username = registerUsername.getText();
        String password = new String(registerPassword.getPassword());
        String confirm = new String(confirmPassword.getPassword());

        if (!password.equals(confirm)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Passwords do not match!"
            );

            return;
        }

        if (password.length() < 8) {
            JOptionPane.showMessageDialog(
                    this,
                    "Password must contain at least 8 characters."
            );
            return;
        }

        boolean success = userDAO.registerUser(username, password);

        if (success) {
            JOptionPane.showMessageDialog(
                    this,
                    "Account created successfully!"
            );
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            LoginFrame frame = new LoginFrame();
            frame.setVisible(true);
        });

    }
}
