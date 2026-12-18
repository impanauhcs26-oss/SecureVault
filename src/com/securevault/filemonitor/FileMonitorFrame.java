
package com.securevault.filemonitor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.securevault.database.DatabaseConnection;
import com.securevault.security.FileHashUtil;

public class FileMonitorFrame extends JFrame {

    private int userId;

    private FileMonitorDAO monitorDAO = new FileMonitorDAO();

    private DefaultTableModel model;

    private JTable table;

    public FileMonitorFrame(int userId) {

        this.userId = userId;

        setTitle("SecureVault - File Integrity Monitor");
        setSize(850, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        String[] columns = {
                "File ID", "File Path", "Integrity Status"
        };

        model = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);

        JScrollPane scrollPane = new JScrollPane(table);

        JButton addButton = new JButton("Add File");
        JButton checkButton = new JButton("Check Integrity");
        JButton deleteButton = new JButton("Remove File");
        JButton refreshButton = new JButton("Refresh");

        JPanel buttonPanel = new JPanel();

        buttonPanel.add(addButton);
        buttonPanel.add(checkButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);

        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addFile());

        checkButton.addActionListener(e -> checkIntegrity());

        deleteButton.addActionListener(e -> deleteFile());

        refreshButton.addActionListener(e -> loadFiles());

        loadFiles();
    }

    // Load monitored files
    private void loadFiles() {

        model.setRowCount(0);

        String sql = """
                SELECT file_id, file_path
                FROM file_baselines
                WHERE user_id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    int fileId = result.getInt("file_id");

                    String filePath =
                            result.getString("file_path");

                    model.addRow(new Object[] {
                            fileId,
                            filePath,
                            "Not checked"
                    });
                }
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load monitored files."
            );
            e.printStackTrace();
        }
    }

    // Add a file
    private void addFile() {

        JFileChooser chooser = new JFileChooser();

        int result = chooser.showOpenDialog(this);

        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();

        boolean saved = monitorDAO.addFile(
                userId,
                file.getAbsolutePath()
        );

        if (saved) {

            JOptionPane.showMessageDialog(
                    this,
                    "File added successfully!"
            );

            loadFiles();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to add file. It may already be monitored."
            );
        }
    }

    // Check file integrity
    private void checkIntegrity() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a file first."
            );

            return;
        }

        int fileId = (int) model.getValueAt(selectedRow, 0);

        String filePath =
                (String) model.getValueAt(selectedRow, 1);

        String savedHash =
                monitorDAO.getSavedHash(fileId, userId);

        String currentHash =
                monitorDAO.getCurrentHash(filePath);

        if (savedHash == null || currentHash == null) {

            model.setValueAt(
                    "Unavailable",
                    selectedRow,
                    2
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to read the file. It may have been moved or deleted."
            );

            return;
        }

        if (savedHash.equals(currentHash)) {

            model.setValueAt(
                    "Unchanged",
                    selectedRow,
                    2
            );

            JOptionPane.showMessageDialog(
                    this,
                    "File integrity verified! No changes detected."
            );

        } else {

            model.setValueAt(
                    "MODIFIED",
                    selectedRow,
                    2
            );

            JOptionPane.showMessageDialog(
                    this,
                    "WARNING: File modification detected!"
            );
        }
    }

    // Remove a monitored file
    private void deleteFile() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a file first."
            );

            return;
        }

        int fileId = (int) model.getValueAt(selectedRow, 0);

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Remove this file from monitoring?",
                "Confirm",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {

            if (monitorDAO.deleteFile(fileId, userId)) {

                JOptionPane.showMessageDialog(
                        this,
                        "File removed successfully!"
                );

                loadFiles();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Unable to remove file."
                );
            }
        }
    }
}

