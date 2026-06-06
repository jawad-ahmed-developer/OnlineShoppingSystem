package com.shop.ui;

import com.shop.util.DataSeeder;
import com.shop.util.UIConstants;
import com.shop.util.UIUtils;

import javax.swing.*;
import java.awt.*;

public class SeedDialog extends JDialog {

    public SeedDialog(Frame parent) {
        super(parent, "Sample Data", true);
        buildUI();
        pack();
        setMinimumSize(new Dimension(420, 0));
        setLocationRelativeTo(parent);
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(Color.WHITE);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIConstants.STAT_GREEN);
        header.setBorder(
                BorderFactory.createEmptyBorder(14, 20, 14, 20));
        JLabel title = new JLabel("🌱  Seed Sample Data");
        title.setFont(UIConstants.FONT_SUBTITLE);
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        root.add(header, BorderLayout.NORTH);

        // Body
        JPanel body = new JPanel();
        body.setBackground(Color.WHITE);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(
                BorderFactory.createEmptyBorder(20, 24, 16, 24));

        JLabel info = UIUtils.createLabel(
                "This will insert sample data into your MongoDB Atlas database:",
                UIConstants.FONT_BODY, UIConstants.TEXT_PRIMARY);
        info.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(info);
        body.add(Box.createVerticalStrut(14));

        // What gets seeded
        String[] items = {
                "✔  6 Categories",
                "✔  8 Users (1 admin + 7 customers)",
                "✔  17 Products across all categories",
                "✔  3 Carts with items",
                "✔  8 Orders with various statuses",
                "✔  8 Payments with various methods",
                "✔  10 Reviews with ratings"
        };
        for (String item : items) {
            JLabel lbl = UIUtils.createLabel(
                    item, UIConstants.FONT_BODY,
                    UIConstants.TEXT_SECONDARY);
            lbl.setBorder(
                    BorderFactory.createEmptyBorder(3, 0, 3, 0));
            lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
            body.add(lbl);
        }

        body.add(Box.createVerticalStrut(14));

        JLabel warning = UIUtils.createLabel(
                "⚠  Skipped automatically if data already exists.",
                UIConstants.FONT_SMALL, UIConstants.WARNING);
        warning.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(warning);

        root.add(body, BorderLayout.CENTER);

        // Progress bar (shown while seeding)
        JProgressBar progress = new JProgressBar();
        progress.setIndeterminate(false);
        progress.setVisible(false);
        progress.setBorder(
                BorderFactory.createEmptyBorder(0, 24, 0, 24));

        // Buttons
        JPanel btnPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 12, 12));
        btnPanel.setBackground(Color.WHITE);
        btnPanel.setBorder(BorderFactory.createMatteBorder(
                1, 0, 0, 0, UIConstants.DIVIDER));

        JButton btnCancel = UIUtils.defaultButton("Cancel");
        JButton btnSeed   = UIUtils.createButton(
                "🌱  Seed Now", UIConstants.STAT_GREEN, Color.WHITE);
        btnSeed.setPreferredSize(new Dimension(120, 34));

        btnCancel.addActionListener(e -> dispose());

        btnSeed.addActionListener(e -> {
            btnSeed.setEnabled(false);
            btnCancel.setEnabled(false);
            btnSeed.setText("Seeding...");
            progress.setVisible(true);
            progress.setIndeterminate(true);

            SwingWorker<Void, Void> worker = new SwingWorker<>() {
                @Override
                protected Void doInBackground() {
                    new DataSeeder().seed();
                    return null;
                }

                @Override
                protected void done() {
                    progress.setIndeterminate(false);
                    progress.setValue(100);
                    UIUtils.showSuccess(SeedDialog.this,
                            "✅ Sample data seeded successfully!\n\n"
                                    + "Refresh each panel to see the data.");
                    dispose();
                }
            };
            worker.execute();
        });

        btnPanel.add(btnCancel);
        btnPanel.add(btnSeed);

        JPanel south = new JPanel(new BorderLayout());
        south.setBackground(Color.WHITE);
        south.add(progress,  BorderLayout.NORTH);
        south.add(btnPanel,  BorderLayout.CENTER);
        root.add(south, BorderLayout.SOUTH);

        setContentPane(root);
    }
}