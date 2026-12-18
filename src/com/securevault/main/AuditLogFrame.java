package com.securevault.main;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import com.securevault.database.AuditLogDAO;

public class AuditLogFrame extends JFrame {

    private int userId;
    private AuditLogDAO dao = new AuditLogDAO();
    private DefaultTableModel model;

    public AuditLogFrame(int userId) {

        this.userId = userId;

        setTitle("SecureVault - Audit Logs");
        setSize(750, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        String[] columns = {"Action", "Details", "Timestamp"};

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        JTable table = new JTable(model);

        JButton refreshButton = new JButton("Refresh");

        refreshButton.addActionListener(e -> loadLogs());

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(refreshButton, BorderLayout.SOUTH);

        loadLogs();
    }

    private void loadLogs() {

        model.setRowCount(0);

        List<String[]> logs = dao.getLogs(userId);

        DateTimeFormatter dbFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        DateTimeFormatter displayFormat = DateTimeFormatter.ofPattern("dd-MM-yyyy hh:mm:ss a");

        for (String[] log : logs) {
            try {
                String rawTime = log[2].split("\\.")[0];
                LocalDateTime utcDateTime = LocalDateTime.parse(rawTime, dbFormat);
                ZonedDateTime istDateTime = utcDateTime.atZone(ZoneId.of("UTC"))
                                                       .withZoneSameInstant(ZoneId.of("Asia/Kolkata"));
                log[2] = istDateTime.format(displayFormat);
            } catch (Exception e) {
                // Keep original timestamp if format doesn't match
            }
            model.addRow(log);
        }
    }
}

