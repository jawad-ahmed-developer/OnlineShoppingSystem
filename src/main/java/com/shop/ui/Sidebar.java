package com.shop.ui;

import com.shop.util.UIConstants;
import com.shop.util.UIUtils;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

public class Sidebar extends JPanel {

    // Nav items: label → card key
    private static final LinkedHashMap<String, String> NAV_ITEMS =
            new LinkedHashMap<>() {{
                put("🏠  Dashboard",  "DASHBOARD");
                put("👤  Users",      "USERS");
                put("📂  Categories", "CATEGORIES");
                put("📦  Products",   "PRODUCTS");
                put("🛒  Carts",      "CARTS");
                put("📋  Orders",     "ORDERS");
                put("⭐  Reviews",    "REVIEWS");
                put("💳  Payments",   "PAYMENTS");
                put("📊  Reports",    "REPORTS");
            }};

    private final Consumer<String> onNavigate;
    private       JPanel           activeBtn;
    private final Map<String, JPanel> btnMap = new LinkedHashMap<>();

    public Sidebar(Consumer<String> onNavigate) {
        this.onNavigate = onNavigate;
        setPreferredSize(new Dimension(UIConstants.SIDEBAR_WIDTH, 0));
        setBackground(UIConstants.SIDEBAR_BG);
        setLayout(new BorderLayout());
        build();
    }

    private void build() {
        // ── Logo area ──────────────────────────────
        JPanel logoPanel = new JPanel(new BorderLayout());
        logoPanel.setBackground(UIConstants.SIDEBAR_BG);
        logoPanel.setPreferredSize(new Dimension(UIConstants.SIDEBAR_WIDTH, 70));
        logoPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));

        JLabel logo = new JLabel("🛍 ShopManager");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 15));
        logo.setForeground(Color.WHITE);
        logoPanel.add(logo, BorderLayout.CENTER);

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(51, 65, 85));
        sep.setBackground(new Color(51, 65, 85));
        logoPanel.add(sep, BorderLayout.SOUTH);

        add(logoPanel, BorderLayout.NORTH);

        // ── Nav items ─────────────────────────────
        JPanel navPanel = new JPanel();
        navPanel.setBackground(UIConstants.SIDEBAR_BG);
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));
        navPanel.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        for (Map.Entry<String, String> entry : NAV_ITEMS.entrySet()) {
            JPanel btn = createNavButton(entry.getKey(), entry.getValue());
            navPanel.add(btn);
            navPanel.add(Box.createVerticalStrut(2));
            btnMap.put(entry.getValue(), btn);
        }

        // Set Dashboard as active by default
        setActive("DASHBOARD");

        add(navPanel, BorderLayout.CENTER);

        // ── Footer ────────────────────────────────
        JPanel footer = new JPanel(new BorderLayout(0, 8));
        footer.setBackground(UIConstants.SIDEBAR_BG);
        footer.setBorder(BorderFactory.createEmptyBorder(10, 14, 16, 14));

// Seed button
        JButton btnSeed = new JButton("🌱  Seed Sample Data") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover()
                        ? UIConstants.STAT_GREEN.darker()
                        : UIConstants.STAT_GREEN);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btnSeed.setFont(UIConstants.FONT_SMALL);
        btnSeed.setForeground(Color.WHITE);
        btnSeed.setContentAreaFilled(false);
        btnSeed.setBorderPainted(false);
        btnSeed.setFocusPainted(false);
        btnSeed.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnSeed.setPreferredSize(new Dimension(UIConstants.SIDEBAR_WIDTH - 28, 30));
        btnSeed.addActionListener(e -> {
            // Find parent frame
            Window win = SwingUtilities.getWindowAncestor(this);
            Frame frame = (win instanceof Frame f) ? f : null;
            new com.shop.ui.SeedDialog(frame).setVisible(true);
        });
        footer.add(btnSeed, BorderLayout.NORTH);

        JLabel ver = new JLabel("v1.0.0  •  DB Systems Project");
        ver.setFont(UIConstants.FONT_SMALL);
        ver.setForeground(new Color(100, 116, 139));
        footer.add(ver, BorderLayout.SOUTH);
        add(footer, BorderLayout.SOUTH);
    }

    private JPanel createNavButton(String label, String key) {
        JPanel btn = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(6, 0,
                        getWidth() - 12, getHeight(), 8, 8);
                g2.dispose();
            }
        };

        btn.setOpaque(false);
        btn.setMaximumSize(new Dimension(UIConstants.SIDEBAR_WIDTH, 42));
        btn.setPreferredSize(new Dimension(UIConstants.SIDEBAR_WIDTH, 42));
        btn.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
        btn.setBackground(UIConstants.SIDEBAR_BG);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel lbl = new JLabel(label);
        lbl.setFont(UIConstants.FONT_NAV);
        lbl.setForeground(new Color(148, 163, 184));
        btn.add(lbl, BorderLayout.CENTER);

        // Hover effect
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (btn != activeBtn) {
                    btn.setBackground(UIConstants.SIDEBAR_HOVER);
                    lbl.setForeground(Color.WHITE);
                    btn.repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (btn != activeBtn) {
                    btn.setBackground(UIConstants.SIDEBAR_BG);
                    lbl.setForeground(new Color(148, 163, 184));
                    btn.repaint();
                }
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                setActive(key);
                onNavigate.accept(key);
            }
        });

        return btn;
    }

    public void setActive(String key) {
        // Reset previous
        if (activeBtn != null) {
            activeBtn.setBackground(UIConstants.SIDEBAR_BG);
            JLabel lbl = (JLabel) activeBtn.getComponent(0);
            lbl.setFont(UIConstants.FONT_NAV);
            lbl.setForeground(new Color(148, 163, 184));
            activeBtn.repaint();
        }

        // Set new active
        JPanel target = btnMap.get(key);
        if (target != null) {
            activeBtn = target;
            target.setBackground(UIConstants.SIDEBAR_ACTIVE);
            JLabel lbl = (JLabel) target.getComponent(0);
            lbl.setFont(UIConstants.FONT_NAV_BOLD);
            lbl.setForeground(Color.WHITE);
            target.repaint();
        }
    }
}