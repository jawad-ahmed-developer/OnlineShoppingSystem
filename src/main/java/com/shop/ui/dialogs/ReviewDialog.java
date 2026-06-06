package com.shop.ui.dialogs;

import com.shop.model.Product;
import com.shop.model.User;
import com.shop.service.ReviewService;
import com.shop.util.UIConstants;
import com.shop.util.UIUtils;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ItemEvent;
import java.util.List;

public class ReviewDialog extends JDialog {

    private final ReviewService reviewService =
            new ReviewService();

    private boolean saved = false;

    // Widgets
    private JComboBox<UserItem>    cbUser;
    private JComboBox<ProductItem> cbProduct;
    private JComboBox<Integer>     cbRating;
    private JTextArea              taComment;

    // State labels
    private JLabel lblUserHint;
    private JLabel lblProductHint;

    public ReviewDialog(Frame parent) {
        super(parent, "Add New Review", true);
        buildUI();
        loadEligibleUsers();
        pack();
        setMinimumSize(new Dimension(480, 0));
        setLocationRelativeTo(parent);
    }

    // ─────────────────────────────────────────
    // BUILD UI
    // ─────────────────────────────────────────
    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        // ── Header ────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIConstants.STAT_TEAL);
        header.setBorder(
                BorderFactory.createEmptyBorder(
                        16, 20, 16, 20));
        JLabel title = new JLabel("⭐  Add New Review");
        title.setFont(UIConstants.FONT_SUBTITLE);
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);

        // Policy badge
        JLabel policy = new JLabel(
                "Delivered orders only");
        policy.setFont(UIConstants.FONT_SMALL);
        policy.setForeground(new Color(204, 251, 241));
        header.add(policy, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        // ── Form ──────────────────────────────
        JPanel form = new JPanel();
        form.setBackground(Color.WHITE);
        form.setLayout(
                new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(
                BorderFactory.createEmptyBorder(
                        24, 24, 12, 24));

        // ── SECTION: Reviewer ─────────────────
        form.add(sectionLabel(
                "👤  Reviewer  (must have a delivered order)"));
        form.add(Box.createVerticalStrut(8));

        cbUser = new JComboBox<>();
        cbUser.setFont(UIConstants.FONT_BODY);
        cbUser.setBackground(Color.WHITE);
        cbUser.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 34));

        // When user changes → reload their
        // delivered products
        cbUser.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                onUserSelected();
            }
        });
        form.add(cbUser);
        form.add(Box.createVerticalStrut(4));

        // Hint under user combo
        lblUserHint = UIUtils.createLabel(
                "Loading eligible reviewers...",
                UIConstants.FONT_SMALL,
                UIConstants.TEXT_SECONDARY);
        lblUserHint.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(lblUserHint);
        form.add(Box.createVerticalStrut(16));

        // ── SECTION: Product ──────────────────
        form.add(sectionLabel(
                "📦  Product  (from your delivered orders)"));
        form.add(Box.createVerticalStrut(8));

        cbProduct = new JComboBox<>();
        cbProduct.setFont(UIConstants.FONT_BODY);
        cbProduct.setBackground(Color.WHITE);
        cbProduct.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 34));
        cbProduct.setEnabled(false); // enabled after user chosen
        form.add(cbProduct);
        form.add(Box.createVerticalStrut(4));

        // Hint under product combo
        lblProductHint = UIUtils.createLabel(
                "Select a reviewer first.",
                UIConstants.FONT_SMALL,
                UIConstants.TEXT_SECONDARY);
        lblProductHint.setAlignmentX(
                Component.LEFT_ALIGNMENT);
        form.add(lblProductHint);
        form.add(Box.createVerticalStrut(16));

        // ── SECTION: Rating ───────────────────
        form.add(sectionLabel("⭐  Rating"));
        form.add(Box.createVerticalStrut(8));

        cbRating = new JComboBox<>(
                new Integer[]{5, 4, 3, 2, 1});
        cbRating.setFont(UIConstants.FONT_BODY);
        cbRating.setBackground(Color.WHITE);
        cbRating.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 34));
        cbRating.setRenderer(new StarRatingRenderer());
        form.add(cbRating);
        form.add(Box.createVerticalStrut(16));

        // ── SECTION: Comment ──────────────────
        form.add(sectionLabel("💬  Comment"));
        form.add(Box.createVerticalStrut(8));

        taComment = new JTextArea(4, 20);
        taComment.setFont(UIConstants.FONT_BODY);
        taComment.setLineWrap(true);
        taComment.setWrapStyleWord(true);
        taComment.setBorder(
                BorderFactory.createCompoundBorder(
                        new UIUtils.RoundedBorder(
                                6, UIConstants.CARD_BORDER),
                        BorderFactory.createEmptyBorder(
                                8, 10, 8, 10)));

        JScrollPane commentScroll =
                new JScrollPane(taComment);
        commentScroll.setBorder(
                BorderFactory.createEmptyBorder());
        commentScroll.setAlignmentX(
                Component.LEFT_ALIGNMENT);
        commentScroll.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 100));
        form.add(commentScroll);
        form.add(Box.createVerticalStrut(8));

        root.add(form, BorderLayout.CENTER);

        // ── Buttons ───────────────────────────
        JPanel btnPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 12, 12));
        btnPanel.setBackground(Color.WHITE);
        btnPanel.setBorder(
                BorderFactory.createMatteBorder(
                        1, 0, 0, 0, UIConstants.DIVIDER));

        JButton btnCancel =
                UIUtils.defaultButton("Cancel");
        JButton btnSave = UIUtils.createButton(
                "⭐  Submit Review",
                UIConstants.STAT_TEAL, Color.WHITE);
        btnSave.setPreferredSize(
                new Dimension(150, 34));

        btnCancel.addActionListener(e -> dispose());
        btnSave.addActionListener(e -> onSave());

        btnPanel.add(btnCancel);
        btnPanel.add(btnSave);
        root.add(btnPanel, BorderLayout.SOUTH);

        setContentPane(root);
    }

    // ─────────────────────────────────────────
    // STEP 1 — Load only eligible reviewers
    // (users who have at least one Delivered order)
    // ─────────────────────────────────────────
    private void loadEligibleUsers() {
        lblUserHint.setText(
                "Loading eligible reviewers...");
        lblUserHint.setForeground(
                UIConstants.TEXT_SECONDARY);

        SwingWorker<List<User>, Void> w =
                new SwingWorker<>() {
                    @Override
                    protected List<User> doInBackground() {
                        return reviewService
                                .getUsersWithDeliveredOrders();
                    }

                    @Override
                    protected void done() {
                        try {
                            List<User> users = get();
                            cbUser.removeAllItems();

                            if (users.isEmpty()) {
                                // No eligible users at all
                                lblUserHint.setText(
                                        "⚠  No users have "
                                                + "delivered orders yet.");
                                lblUserHint.setForeground(
                                        UIConstants.WARNING);
                                cbProduct.setEnabled(false);
                                return;
                            }

                            for (User u : users) {
                                cbUser.addItem(
                                        new UserItem(u));
                            }

                            lblUserHint.setText(
                                    users.size()
                                            + " eligible reviewer(s) "
                                            + "found.");
                            lblUserHint.setForeground(
                                    UIConstants.STAT_GREEN);

                            // Trigger product load for
                            // first user automatically
                            onUserSelected();

                        } catch (Exception e) {
                            lblUserHint.setText(
                                    "Error loading users.");
                            lblUserHint.setForeground(
                                    UIConstants.DANGER);
                        }
                    }
                };
        w.execute();
    }

    // ─────────────────────────────────────────
    // STEP 2 — When user changes, load only
    // products from THEIR Delivered orders
    // ─────────────────────────────────────────
    private void onUserSelected() {
        UserItem ui =
                (UserItem) cbUser.getSelectedItem();

        if (ui == null) {
            cbProduct.removeAllItems();
            cbProduct.setEnabled(false);
            lblProductHint.setText(
                    "Select a reviewer first.");
            lblProductHint.setForeground(
                    UIConstants.TEXT_SECONDARY);
            return;
        }

        // Disable product combo while loading
        cbProduct.setEnabled(false);
        cbProduct.removeAllItems();
        lblProductHint.setText("Loading products...");
        lblProductHint.setForeground(
                UIConstants.TEXT_SECONDARY);

        String userId = ui.user.getId().toHexString();

        SwingWorker<List<Product>, Void> w =
                new SwingWorker<>() {
                    @Override
                    protected List<Product> doInBackground() {
                        return reviewService
                                .getDeliveredProductsForUser(
                                        userId);
                    }

                    @Override
                    protected void done() {
                        try {
                            List<Product> products = get();
                            cbProduct.removeAllItems();

                            if (products.isEmpty()) {
                                // Should not normally
                                // happen since user was
                                // filtered — safety net
                                lblProductHint.setText(
                                        "⚠  No delivered "
                                                + "products found "
                                                + "for this user.");
                                lblProductHint.setForeground(
                                        UIConstants.WARNING);
                                cbProduct.setEnabled(false);
                                return;
                            }

                            for (Product p : products) {
                                cbProduct.addItem(
                                        new ProductItem(p));
                            }

                            cbProduct.setEnabled(true);
                            lblProductHint.setText(
                                    products.size()
                                            + " reviewable product(s) "
                                            + "available.");
                            lblProductHint.setForeground(
                                    UIConstants.STAT_GREEN);

                        } catch (Exception e) {
                            lblProductHint.setText(
                                    "Error loading products.");
                            lblProductHint.setForeground(
                                    UIConstants.DANGER);
                        }
                    }
                };
        w.execute();
    }

    // ─────────────────────────────────────────
    // SAVE
    // ─────────────────────────────────────────
    private void onSave() {
        UserItem    ui =
                (UserItem)    cbUser.getSelectedItem();
        ProductItem pi =
                (ProductItem) cbProduct.getSelectedItem();

        if (ui == null) {
            UIUtils.showError(this,
                    "Please select a reviewer.");
            return;
        }
        if (pi == null) {
            UIUtils.showError(this,
                    "Please select a product to review.");
            return;
        }
        if (!cbProduct.isEnabled()) {
            UIUtils.showError(this,
                    "This user has no delivered products "
                            + "available to review.");
            return;
        }

        int    rating  =
                (Integer) cbRating.getSelectedItem();
        String comment = taComment.getText().trim();

        if (comment.isEmpty()) {
            UIUtils.showError(this,
                    "Please write a comment.");
            return;
        }

        try {
            reviewService.addReview(
                    ui.user.getId().toHexString(),
                    pi.product.getId().toHexString(),
                    rating,
                    comment
            );
            UIUtils.showSuccess(this,
                    "✅ Review submitted successfully!");
            saved = true;
            dispose();

        } catch (IllegalArgumentException ex) {
            UIUtils.showError(this, ex.getMessage());
        } catch (Exception ex) {
            UIUtils.showError(this,
                    "Unexpected error: "
                            + ex.getMessage());
        }
    }

    // ─────────────────────────────────────────
    // HELPERS
    // ─────────────────────────────────────────
    private JPanel sectionLabel(String text) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 28));
        JLabel lbl = UIUtils.createLabel(
                text, UIConstants.FONT_BOLD,
                UIConstants.STAT_TEAL);
        p.add(lbl, BorderLayout.WEST);
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(204, 251, 241));
        p.add(sep, BorderLayout.SOUTH);
        return p;
    }

    public boolean isSaved() { return saved; }

    // ─────────────────────────────────────────
    // STAR RATING RENDERER FOR COMBOBOX
    // ─────────────────────────────────────────
    private static class StarRatingRenderer
            extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(
                JList<?> list, Object value,
                int index, boolean isSelected,
                boolean cellHasFocus) {
            super.getListCellRendererComponent(
                    list, value, index,
                    isSelected, cellHasFocus);
            if (value instanceof Integer rating) {
                StringBuilder stars = new StringBuilder();
                for (int i = 0; i < 5; i++) {
                    stars.append(i < rating ? "★" : "☆");
                }
                setText(stars + "  (" + rating + "/5)");
                setFont(new Font(
                        "Segoe UI Emoji", Font.PLAIN, 13));
            }
            return this;
        }
    }

    // ─────────────────────────────────────────
    // WRAPPER CLASSES
    // ─────────────────────────────────────────
    private static class UserItem {
        final User user;
        UserItem(User u) { this.user = u; }
        @Override public String toString() {
            return user.getName()
                    + " (" + user.getEmail() + ")";
        }
    }

    private static class ProductItem {
        final Product product;
        ProductItem(Product p) { this.product = p; }
        @Override public String toString() {
            return product.getName()
                    + " — " + product.getBrand();
        }
    }
}