
package com.securevault.security;

import javax.swing.*;
import java.awt.*;

public class LinkCheckerFrame extends JFrame {

    private JTextField urlField;
    private JTextArea resultArea;

    public LinkCheckerFrame() {

        setTitle("SecureVault - Link Checker");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JLabel heading = new JLabel(
                "Website Link Checker",
                SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 22));

        mainPanel.add(heading, BorderLayout.NORTH);

        JPanel inputPanel = new JPanel(new BorderLayout(10, 10));

        urlField = new JTextField();

        JButton checkButton = new JButton("Check Link");

        inputPanel.add(
                new JLabel("Enter Website URL:"),
                BorderLayout.NORTH
        );

        inputPanel.add(urlField, BorderLayout.CENTER);

        inputPanel.add(checkButton, BorderLayout.EAST);

        resultArea = new JTextArea();

        resultArea.setEditable(false);

        resultArea.setFont(new Font("Arial", Font.PLAIN, 15));

        JScrollPane scrollPane =
                new JScrollPane(resultArea);

        mainPanel.add(inputPanel, BorderLayout.CENTER);

        mainPanel.add(scrollPane, BorderLayout.SOUTH);

        checkButton.addActionListener(e -> checkWebsite());

        urlField.addActionListener(e -> checkWebsite());

        add(mainPanel);
    }

    private void checkWebsite() {

        String link = urlField.getText().trim();

        if (link.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a website URL."
            );

            return;
        }

        resultArea.setText("Checking website...\n");

        checkButtonStatus(false);

        SwingWorker<String, Void> worker =
                new SwingWorker<>() {

            @Override
            protected String doInBackground() {

                return LinkCheckerUtil.checkLink(link);
            }

            @Override
            protected void done() {

                try {

                    resultArea.setText(
                            "Website: " + link +
                            "\n\nResult: " + get()
                    );

                } catch (Exception e) {

                    resultArea.setText(
                            "Unable to complete link check."
                    );

                } finally {

                    checkButtonStatus(true);
                }
            }
        };

        worker.execute();
    }

    private void checkButtonStatus(boolean enabled) {

        for (Component component :
                ((JPanel) getContentPane()
                .getComponent(0)).getComponents()) {

            if (component instanceof JPanel) {

                for (Component item :
                        ((JPanel) component).getComponents()) {

                    if (item instanceof JButton) {
                        item.setEnabled(enabled);
                    }
                }
            }
        }
    }
}
