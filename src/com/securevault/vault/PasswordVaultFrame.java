
package com.securevault.vault;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PasswordVaultFrame extends JFrame {

    private final int userId;
    private final String masterKey;

    private final VaultDAO vaultDAO = new VaultDAO();

    private DefaultTableModel tableModel;
    private JTable table;

    public PasswordVaultFrame(int userId, String masterKey) {

        this.userId = userId;
        this.masterKey = masterKey;

        setTitle("SecureVault - Password Vault");
        setSize(850, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JLabel heading = new JLabel("My Password Vault");
        heading.setFont(new Font("Arial", Font.BOLD, 24));

        mainPanel.add(heading, BorderLayout.NORTH);

        String[] columns = {
            "ID", "Title", "Website", "Username", "Password"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(table);

        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();

        JButton addButton = new JButton("Add Credential");
        JButton viewButton = new JButton("View Password");
        JButton deleteButton = new JButton("Delete");
        JButton refreshButton = new JButton("Refresh");

        buttonPanel.add(addButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addCredential());
        viewButton.addActionListener(e -> viewPassword());
        deleteButton.addActionListener(e -> deleteCredential());
        refreshButton.addActionListener(e -> loadCredentials());

        add(mainPanel);

        loadCredentials();
    }

    private void loadCredentials() {

        tableModel.setRowCount(0);

        List<String[]> credentials =
                vaultDAO.getCredentials(userId, masterKey);

        for (String[] credential : credentials) {

            tableModel.addRow(new Object[] {
                credential[0],
                credential[1],
                credential[2],
                credential[3],
                "********"
            });
        }
    }

    private void addCredential() {

        JTextField title = new JTextField();
        JTextField website = new JTextField();
        JTextField username = new JTextField();
        JPasswordField password = new JPasswordField();

        Object[] fields = {
            "Website / Account Name:", title,
            "Website URL:", website,
            "Username:", username,
            "Password:", password
        };

        int result = JOptionPane.showConfirmDialog(
            this,
            fields,
            "Add New Credential",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (result == JOptionPane.OK_OPTION) {

            String passwordValue =
                    new String(password.getPassword());

            if (title.getText().isBlank()
                    || passwordValue.isEmpty()) {

                JOptionPane.showMessageDialog(
                    this,
                    "Title and password are required."
                );

                return;
            }

            boolean success = vaultDAO.saveCredential(
                userId,
                masterKey,
                title.getText(),
                website.getText(),
                username.getText(),
                passwordValue
            );

            if (success) {
                JOptionPane.showMessageDialog(
                    this,
                    "Credential saved successfully!"
                );

                loadCredentials();
            }
        }
    }

    private void viewPassword() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Please select a credential first."
            );
            return;
        }

        List<String[]> credentials =
                vaultDAO.getCredentials(userId, masterKey);

        int modelRow = table.convertRowIndexToModel(selectedRow);

        if (modelRow >= credentials.size()) {
            return;
        }

        String[] credential = credentials.get(modelRow);

        JOptionPane.showMessageDialog(
            this,
            "Website: " + credential[2]
            + "\nUsername: " + credential[3]
            + "\nPassword: " + credential[4],
            "Credential Details",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void deleteCredential() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Please select a credential first."
            );
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);

        int entryId = Integer.parseInt(
            tableModel.getValueAt(modelRow, 0).toString()
        );

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Delete this credential?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            if (vaultDAO.deleteCredential(entryId, userId)) {

                JOptionPane.showMessageDialog(
                    this,
                    "Credential deleted successfully!"
                );

                loadCredentials();
            }
        }
    }
}

