package com.shop.util;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

public class UIUtils {

    // ─────────────────────────────────────────
    // ROUNDED PANEL
    // ─────────────────────────────────────────
    public static class RoundedPanel extends JPanel {
        private final int   radius;
        private final Color bg;

        public RoundedPanel(int radius, Color bg) {
            this.radius = radius;
            this.bg     = bg;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.dispose();
        }
    }

    // ─────────────────────────────────────────
    // ROUNDED BORDER
    // ─────────────────────────────────────────
    public static class RoundedBorder extends AbstractBorder {
        private final int   radius;
        private final Color color;

        public RoundedBorder(int radius, Color color) {
            this.radius = radius;
            this.color  = color;
        }

        @Override
        public void paintBorder(Component c, Graphics g,
                                int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, w - 1, h - 1, radius, radius);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(6, 10, 6, 10);
        }
    }

    // ─────────────────────────────────────────
    // STYLED BUTTON
    // ─────────────────────────────────────────
    public static JButton createButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) {
                    g2.setColor(bg.darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(bg.brighter());
                } else {
                    g2.setColor(bg);
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(),
                        UIConstants.BTN_RADIUS, UIConstants.BTN_RADIUS);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(UIConstants.FONT_BUTTON);
        btn.setForeground(fg);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(UIConstants.BTN_PRIMARY_SIZE);
        return btn;
    }

    // ─────────────────────────────────────────
    // PRIMARY BUTTON (blue)
    // ─────────────────────────────────────────
    public static JButton primaryButton(String text) {
        return createButton(text, UIConstants.PRIMARY, Color.WHITE);
    }

    // ─────────────────────────────────────────
    // DANGER BUTTON (red)
    // ─────────────────────────────────────────
    public static JButton dangerButton(String text) {
        JButton btn = createButton(text, UIConstants.DANGER, Color.WHITE);
        btn.setPreferredSize(UIConstants.BTN_DANGER_SIZE);
        return btn;
    }

    // ─────────────────────────────────────────
    // SUCCESS BUTTON (green)
    // ─────────────────────────────────────────
    public static JButton successButton(String text) {
        return createButton(text, UIConstants.SUCCESS, Color.WHITE);
    }

    // ─────────────────────────────────────────
    // DEFAULT BUTTON (grey)
    // ─────────────────────────────────────────
    public static JButton defaultButton(String text) {
        return createButton(
                text,
                new Color(226, 232, 240),
                UIConstants.TEXT_PRIMARY);
    }

    // ─────────────────────────────────────────
    // SEARCH FIELD
    // ─────────────────────────────────────────
    public static JTextField createSearchField(String placeholder) {
        JTextField field = new JTextField(placeholder) {
            boolean showPlaceholder = true;

            {
                addFocusListener(new FocusAdapter() {
                    @Override
                    public void focusGained(FocusEvent e) {
                        if (showPlaceholder) {
                            setText("");
                            setForeground(UIConstants.TEXT_PRIMARY);
                            showPlaceholder = false;
                        }
                    }

                    @Override
                    public void focusLost(FocusEvent e) {
                        if (getText().isEmpty()) {
                            setText(placeholder);
                            setForeground(UIConstants.TEXT_SECONDARY);
                            showPlaceholder = true;
                        }
                    }
                });
                setForeground(UIConstants.TEXT_SECONDARY);
            }

            public boolean isShowingPlaceholder() {
                return showPlaceholder;
            }
        };

        field.setFont(UIConstants.FONT_BODY);
        field.setPreferredSize(new Dimension(220, 34));
        field.setBorder(new RoundedBorder(8, UIConstants.CARD_BORDER));
        field.setBackground(Color.WHITE);
        return field;
    }

    // ─────────────────────────────────────────
    // STYLED LABEL
    // ─────────────────────────────────────────
    public static JLabel createLabel(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    // ─────────────────────────────────────────
    // STYLED TABLE
    // ─────────────────────────────────────────
    public static void styleTable(JTable table) {
        table.setFont(UIConstants.FONT_TABLE_BODY);
        table.setRowHeight(UIConstants.TABLE_ROW_HEIGHT);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(UIConstants.PRIMARY_LIGHT);
        table.setSelectionForeground(UIConstants.TEXT_PRIMARY);
        table.setBackground(Color.WHITE);
        table.setFillsViewportHeight(true);
        table.setDefaultEditor(Object.class, null); // non-editable

        // Alternating row color renderer
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object value, boolean isSelected,
                    boolean hasFocus, int row, int col) {

                Component c = super.getTableCellRendererComponent(
                        t, value, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    c.setBackground(
                            row % 2 == 0 ? Color.WHITE : UIConstants.TABLE_ROW_ALT);
                }
                ((JLabel) c).setBorder(
                        BorderFactory.createEmptyBorder(0, 12, 0, 12));
                return c;
            }
        });

        // Header style
        JTableHeader header = table.getTableHeader();
        header.setFont(UIConstants.FONT_TABLE_HEAD);
        header.setBackground(UIConstants.TABLE_HEADER);
        header.setForeground(UIConstants.TEXT_PRIMARY);
        header.setBorder(BorderFactory.createMatteBorder(
                0, 0, 2, 0, UIConstants.DIVIDER));
        header.setPreferredSize(
                new Dimension(header.getWidth(), 40));
        header.setReorderingAllowed(false);
        ((DefaultTableCellRenderer) header.getDefaultRenderer())
                .setHorizontalAlignment(JLabel.LEFT);
    }

    // ─────────────────────────────────────────
    // NON-EDITABLE TABLE MODEL
    // ─────────────────────────────────────────
    public static DefaultTableModel createTableModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
    }

    // ─────────────────────────────────────────
    // SCROLLPANE WRAPPER
    // ─────────────────────────────────────────
    public static JScrollPane scrollPane(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    // ─────────────────────────────────────────
    // FORM FIELD PAIR (label + input)
    // ─────────────────────────────────────────
    public static JPanel formRow(String labelText, JComponent input) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        JLabel label = createLabel(labelText, UIConstants.FONT_BOLD,
                UIConstants.TEXT_PRIMARY);
        label.setPreferredSize(new Dimension(110, 30));
        row.add(label, BorderLayout.WEST);
        row.add(input, BorderLayout.CENTER);
        return row;
    }

    // ─────────────────────────────────────────
    // SECTION TITLE PANEL
    // ─────────────────────────────────────────
    public static JPanel sectionTitle(String title) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        JLabel lbl = createLabel(title,
                UIConstants.FONT_SUBTITLE, UIConstants.TEXT_PRIMARY);
        panel.add(lbl, BorderLayout.WEST);
        return panel;
    }

    // ─────────────────────────────────────────
    // SHOW ERROR DIALOG
    // ─────────────────────────────────────────
    public static void showError(Component parent, String msg) {
        JOptionPane.showMessageDialog(
                parent, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // ─────────────────────────────────────────
    // SHOW SUCCESS DIALOG
    // ─────────────────────────────────────────
    public static void showSuccess(Component parent, String msg) {
        JOptionPane.showMessageDialog(
                parent, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    // ─────────────────────────────────────────
    // CONFIRM DIALOG
    // ─────────────────────────────────────────
    public static boolean confirm(Component parent, String msg) {
        return JOptionPane.showConfirmDialog(
                parent, msg, "Confirm",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE)
                == JOptionPane.YES_OPTION;
    }

    // Private constructor
    private UIUtils() {}
}