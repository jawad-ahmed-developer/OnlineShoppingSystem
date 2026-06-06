package com.shop.ui;

import com.shop.model.Product;
import com.shop.model.Review;
import com.shop.model.User;
import com.shop.service.ProductService;
import com.shop.service.ReviewService;
import com.shop.service.UserService;
import com.shop.ui.dialogs.ReviewDialog;
import com.shop.util.UIConstants;
import com.shop.util.UIUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;

public class ReviewPanel extends JPanel {

    private final ReviewService     reviewService  = new ReviewService();
    private final UserService       userService    = new UserService();
    private final ProductService    productService = new ProductService();
    private final DefaultTableModel tableModel;
    private final JTable            table;
    private       List<Review>      currentReviews;

    public ReviewPanel() {
        setBackground(UIConstants.CONTENT_BG);
        setLayout(new BorderLayout());

        tableModel = UIUtils.createTableModel(new String[]{
                "#", "User", "Product", "Rating", "Comment", "Date"
        });
        table = new JTable(tableModel);
        UIUtils.styleTable(table);
        configureColumns();

        build();
        loadData();
    }

    // ─────────────────────────────────────────
    // BUILD
    // ─────────────────────────────────────────
    private void build() {
        add(buildTopBar(),    BorderLayout.NORTH);
        add(buildCenter(),    BorderLayout.CENTER);
        add(buildBottomBar(), BorderLayout.SOUTH);
    }

    // ─────────────────────────────────────────
    // TOP BAR
    // ─────────────────────────────────────────
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Color.WHITE);
        bar.setPreferredSize(new Dimension(0, UIConstants.TOPBAR_HEIGHT));
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UIConstants.DIVIDER),
                BorderFactory.createEmptyBorder(0, 28, 0, 20)));

        JLabel title = UIUtils.createLabel(
                "⭐  Review Management",
                UIConstants.FONT_TITLE, UIConstants.TEXT_PRIMARY);
        bar.add(title, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        JButton btnRefresh = UIUtils.defaultButton("⟳  Refresh");
        btnRefresh.addActionListener(e -> loadData());
        right.add(btnRefresh);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    // ─────────────────────────────────────────
    // CENTER
    // ─────────────────────────────────────────
    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(UIConstants.CONTENT_BG);
        center.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 24));

        UIUtils.RoundedPanel card =
                new UIUtils.RoundedPanel(UIConstants.CARD_RADIUS, Color.WHITE);
        card.setLayout(new BorderLayout());
        card.setBorder(new UIUtils.RoundedBorder(
                UIConstants.CARD_RADIUS, UIConstants.CARD_BORDER));
        card.add(UIUtils.scrollPane(table), BorderLayout.CENTER);
        center.add(card, BorderLayout.CENTER);
        return center;
    }

    // ─────────────────────────────────────────
    // BOTTOM BAR
    // ─────────────────────────────────────────
    private JPanel buildBottomBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Color.WHITE);
        bar.setPreferredSize(new Dimension(0, 60));
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UIConstants.DIVIDER),
                BorderFactory.createEmptyBorder(0, 24, 0, 24)));

        JLabel lblCount = UIUtils.createLabel(
                "0 reviews", UIConstants.FONT_SMALL, UIConstants.TEXT_SECONDARY);
        tableModel.addTableModelListener(
                e -> lblCount.setText(tableModel.getRowCount() + " review(s)"));

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);

        JButton btnAdd    = UIUtils.createButton(
                "⭐  Add Review", UIConstants.STAT_TEAL, Color.WHITE);
        JButton btnView   = UIUtils.defaultButton("👁  View");
        JButton btnDelete = UIUtils.dangerButton("🗑  Delete");

        btnAdd.setPreferredSize(new Dimension(130, 34));

        // Add
        btnAdd.addActionListener(e -> {
            ReviewDialog dlg = new ReviewDialog(
                    (Frame) SwingUtilities.getWindowAncestor(this));
            dlg.setVisible(true);
            if (dlg.isSaved()) loadData();
        });

        // View
        btnView.addActionListener(e -> {
            Review sel = getSelected();
            if (sel == null) {
                UIUtils.showError(this, "Please select a review to view.");
                return;
            }
            showDetail(sel);
        });

        // Delete
        btnDelete.addActionListener(e -> {
            Review sel = getSelected();
            if (sel == null) {
                UIUtils.showError(this, "Please select a review to delete.");
                return;
            }
            if (UIUtils.confirm(this,
                    "Delete this review? This cannot be undone.")) {
                try {
                    reviewService.deleteReview(sel.getId().toHexString());
                    UIUtils.showSuccess(this, "Review deleted.");
                    loadData();
                } catch (Exception ex) {
                    UIUtils.showError(this, ex.getMessage());
                }
            }
        });

        right.add(btnView);
        right.add(btnDelete);
        right.add(btnAdd);
        bar.add(lblCount, BorderLayout.WEST);
        bar.add(right,    BorderLayout.EAST);
        return bar;
    }

    // ─────────────────────────────────────────
    // LOAD DATA
    // ─────────────────────────────────────────
    public void loadData() {
        SwingWorker<Object[], Void> w = new SwingWorker<>() {
            @Override protected Object[] doInBackground() {
                return new Object[]{
                        reviewService.getAllReviews(),
                        userService.getAllUsers(),
                        productService.getAllProducts()
                };
            }
            @Override
            @SuppressWarnings("unchecked")
            protected void done() {
                try {
                    Object[] res     = get();
                    currentReviews   = (List<Review>)  res[0];
                    List<User>    users = (List<User>)    res[1];
                    List<Product> prods = (List<Product>) res[2];
                    populateTable(currentReviews, users, prods);
                } catch (Exception e) {
                    UIUtils.showError(ReviewPanel.this,
                            "Failed to load: " + e.getMessage());
                }
            }
        };
        w.execute();
    }

    // ─────────────────────────────────────────
    // POPULATE TABLE
    // ─────────────────────────────────────────
    private void populateTable(List<Review>  reviews,
                               List<User>    users,
                               List<Product> products) {
        tableModel.setRowCount(0);
        if (reviews == null) return;
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy");
        int i = 1;
        for (Review r : reviews) {

            // Resolve user name
            String userName = "Unknown";
            if (r.getUserId() != null) {
                for (User u : users) {
                    if (u.getId().equals(r.getUserId())) {
                        userName = u.getName();
                        break;
                    }
                }
            }

            // Resolve product name
            String productName = "Unknown";
            if (r.getProductId() != null) {
                for (Product p : products) {
                    if (p.getId().equals(r.getProductId())) {
                        productName = p.getName();
                        break;
                    }
                }
            }

            tableModel.addRow(new Object[]{
                    i++,
                    userName,
                    productName,
                    r.getRating(),
                    r.getComment(),
                    r.getCreatedAt() != null
                            ? sdf.format(r.getCreatedAt()) : "—"
            });
        }
    }

    // ─────────────────────────────────────────
    // GET SELECTED
    // ─────────────────────────────────────────
    private Review getSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || currentReviews == null) return null;
        int modelRow = table.convertRowIndexToModel(row);
        if (modelRow >= currentReviews.size()) return null;
        return currentReviews.get(modelRow);
    }

    // ─────────────────────────────────────────
    // DETAIL DIALOG
    // ─────────────────────────────────────────
    private void showDetail(Review r) {
        JDialog dlg = new JDialog(
                (Frame) SwingUtilities.getWindowAncestor(this),
                "Review Details", true);
        dlg.setSize(420, 340);
        dlg.setLocationRelativeTo(this);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        // Header with stars
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIConstants.STAT_TEAL);
        header.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        JLabel hLbl = new JLabel("⭐  Review Details");
        hLbl.setFont(UIConstants.FONT_SUBTITLE);
        hLbl.setForeground(Color.WHITE);
        JLabel starsLbl = new JLabel(r.getStarDisplay());
        starsLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        starsLbl.setForeground(Color.WHITE);
        header.add(hLbl,     BorderLayout.WEST);
        header.add(starsLbl, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setBackground(Color.WHITE);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm");

        addDetailRow(body, "ID",         r.getId().toHexString());
        addDetailRow(body, "User ID",
                r.getUserId()    != null ? r.getUserId().toHexString()    : "—");
        addDetailRow(body, "Product ID",
                r.getProductId() != null ? r.getProductId().toHexString() : "—");
        addDetailRow(body, "Rating",
                r.getRating() + " / 5  " + r.getStarDisplay());
        addDetailRow(body, "Date",
                r.getCreatedAt() != null ? sdf.format(r.getCreatedAt()) : "—");

        // Comment block
        body.add(Box.createVerticalStrut(10));
        JLabel commentLbl = UIUtils.createLabel(
                "Comment:", UIConstants.FONT_BOLD, UIConstants.TEXT_SECONDARY);
        commentLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(commentLbl);
        body.add(Box.createVerticalStrut(6));

        JTextArea commentArea = new JTextArea(r.getComment());
        commentArea.setEditable(false);
        commentArea.setLineWrap(true);
        commentArea.setWrapStyleWord(true);
        commentArea.setBackground(UIConstants.TABLE_ROW_ALT);
        commentArea.setFont(UIConstants.FONT_BODY);
        commentArea.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        commentArea.setAlignmentX(Component.LEFT_ALIGNMENT);
        commentArea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        body.add(commentArea);

        root.add(new JScrollPane(body) {{
            setBorder(BorderFactory.createEmptyBorder());
        }}, BorderLayout.CENTER);

        JPanel btnP = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 10));
        btnP.setBackground(Color.WHITE);
        btnP.setBorder(BorderFactory.createMatteBorder(
                1, 0, 0, 0, UIConstants.DIVIDER));
        JButton close = UIUtils.createButton(
                "Close", UIConstants.STAT_TEAL, Color.WHITE);
        close.addActionListener(e -> dlg.dispose());
        btnP.add(close);
        root.add(btnP, BorderLayout.SOUTH);

        dlg.setContentPane(root);
        dlg.setVisible(true);
    }

    // ─────────────────────────────────────────
    // DETAIL ROW HELPER
    // ─────────────────────────────────────────
    private void addDetailRow(JPanel parent, String label, String value) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        row.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        JLabel lbl = UIUtils.createLabel(
                label + ":", UIConstants.FONT_BOLD, UIConstants.TEXT_SECONDARY);
        lbl.setPreferredSize(new Dimension(90, 26));
        JLabel val = UIUtils.createLabel(
                value, UIConstants.FONT_BODY, UIConstants.TEXT_PRIMARY);
        val.setToolTipText(value);
        row.add(lbl, BorderLayout.WEST);
        row.add(val, BorderLayout.CENTER);
        parent.add(row);
        JSeparator sep = new JSeparator();
        sep.setForeground(UIConstants.DIVIDER);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        parent.add(sep);
    }

    // ─────────────────────────────────────────
    // COLUMN CONFIG & STAR RENDERER
    // ─────────────────────────────────────────
    private void configureColumns() {
        int[] widths = {40, 140, 160, 90, 220, 110};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        table.getColumnModel().getColumn(3)
                .setCellRenderer(new StarRatingRenderer());
    }

    // ─────────────────────────────────────────
    // STAR RATING TABLE RENDERER
    // ─────────────────────────────────────────
    private static class StarRatingRenderer
            extends JLabel implements TableCellRenderer {
        public StarRatingRenderer() {
            setOpaque(true);
            setHorizontalAlignment(CENTER);
            setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        }
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int col) {
            int rating = 0;
            try { rating = Integer.parseInt(value.toString()); }
            catch (Exception ignored) {}
            StringBuilder stars = new StringBuilder();
            for (int i = 0; i < 5; i++) {
                stars.append(i < rating ? "★" : "☆");
            }
            setText(stars.toString());
            setBackground(isSelected
                    ? UIConstants.PRIMARY_LIGHT
                    : row % 2 == 0 ? Color.WHITE : UIConstants.TABLE_ROW_ALT);
            setForeground(new Color(234, 179, 8));
            return this;
        }
    }
}