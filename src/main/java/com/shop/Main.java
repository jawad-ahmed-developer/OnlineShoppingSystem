package com.shop;

import com.shop.config.MongoConfig;
import com.shop.ui.MainFrame;
import com.shop.ui.SeedDialog;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {

        // System look and feel
        try {
            UIManager.setLookAndFeel(
                    UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        // Test DB connection
        try {
            MongoConfig.getDatabase();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    null,
                    "❌ Failed to connect to MongoDB Atlas.\n\n"
                            + "Please check config.properties.\n\n"
                            + "Error: " + e.getMessage(),
                    "Connection Error",
                    JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        // Launch UI on EDT
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);

            // Offer to seed data if DB is empty
            offerSeedIfEmpty(frame);
        });

        // Shutdown hook
        Runtime.getRuntime().addShutdownHook(
                new Thread(MongoConfig::close));
    }

    // ─────────────────────────────────────────
    // OFFER SEED ON FIRST LAUNCH
    // ─────────────────────────────────────────
    private static void offerSeedIfEmpty(MainFrame frame) {
        SwingWorker<Long, Void> w = new SwingWorker<>() {
            @Override
            protected Long doInBackground() {
                return MongoConfig.getDatabase()
                        .getCollection("users")
                        .countDocuments();
            }

            @Override
            protected void done() {
                try {
                    long count = get();
                    if (count == 0) {
                        int choice = JOptionPane.showConfirmDialog(
                                frame,
                                "📦  Your database appears to be empty.\n\n"
                                        + "Would you like to load sample data?\n"
                                        + "(Recommended for first-time setup)",
                                "First Launch — Load Sample Data?",
                                JOptionPane.YES_NO_OPTION,
                                JOptionPane.QUESTION_MESSAGE);

                        if (choice == JOptionPane.YES_OPTION) {
                            new SeedDialog(frame).setVisible(true);
                        }
                    }
                } catch (Exception ignored) {}
            }
        };
        w.execute();
    }
}