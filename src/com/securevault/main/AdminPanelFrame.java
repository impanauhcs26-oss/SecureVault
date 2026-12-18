
package com.securevault.main;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

import com.securevault.database.DatabaseConnection;

public class AdminPanelFrame extends JFrame {

    private DefaultTableModel model;

    public AdminPanelFrame() {

        setTitle("SecureVault - Admin Panel");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        model = new DefaultTableModel(
                new String[]{"User ID", "Username", "Role"}, 0) {

            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        JTable table = new JTable(model);

        JButton refreshButton = new JButton("Refresh");

        refreshButton.addActionListener(e -> loadUsers());

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(refreshButton, BorderLayout.SOUTH);

        loadUsers();
    }

    private void loadUsers() {

        model.setRowCount(0);

        String sql = """
                SELECT user_id, username, role
                FROM users
                ORDER BY user_id
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                model.addRow(new Object[]{
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("role")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this, "Unable to load users."
            );
            e.printStackTrace();
        }
    }
}

