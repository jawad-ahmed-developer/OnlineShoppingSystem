package com.shop.ui;

import com.shop.model.Cart;
import com.shop.model.CartItem;
import com.shop.model.User;
import com.shop.service.CartService;
import com.shop.service.UserService;
import com.shop.ui.dialogs.CartDialog;
import com.shop.util.UIConstants;
import com.shop.util.UIUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CartPanel extends JPanel {

    private final CartService       cartService = new CartService();
    private final UserService       userService = new UserService();
    private final DefaultTableModel tableModel;
    private final JTable            table;
    private       List<Cart>        currentCarts;

    public CartPanel() {
        setBackground(UIConstants.CONTENT_BG);
        setLayout(new BorderLayout());

        tableModel = UIUtils.createTableModel(new String[]{
                "#", "User ID", "User Name", "Items", "Total Amount"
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
                "🛒  Cart Management",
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
                "0 carts", UIConstants.FONT_SMALL, UIConstants.TEXT_SECONDARY);
        tableModel.addTableModelListener(
                e -> lblCount.setText(tableModel.getRowCount() + " cart(s)"));

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);

        JButton btnManage = UIUtils.createButton(
                "🛒  Manage Cart", UIConstants.STAT_ORANGE, Color.WHITE);
        JButton btnView   = UIUtils.defaultButton("👁  View Items");
        JButton btnDelete = UIUtils.dangerButton("🗑  Delete");

        btnManage.setPreferredSize(new Dimension(140, 34));

        // Open Cart Manager dialog
        btnManage.addActionListener(e -> {
            CartDialog dlg = new CartDialog(
                    (Frame) SwingUtilities.getWindowAncestor(this));
            dlg.setVisible(true);
            if (dlg.isSaved()) loadData();
        });

        // View selected cart items
        btnView.addActionListener(e -> {
            Cart sel = getSelected();
            if (sel == null) {
                UIUtils.showError(this, "Please select a cart to view.");
                return;
            }
            showCartItems(sel);
        });

        // Delete cart
        btnDelete.addActionListener(e -> {
            Cart sel = getSelected();
            if (sel == null) {
                UIUtils.showError(this, "Please select a cart to delete.");
                return;
            }
            if (UIUtils.confirm(this, "Delete this cart? This cannot be undone.")) {
                try {
                    cartService.deleteCart(sel.getId().toHexString());
                    UIUtils.showSuccess(this, "Cart deleted.");
                    loadData();
                } catch (Exception ex) {
                    UIUtils.showError(this, ex.getMessage());
                }
            }
        });

        right.add(btnView);
        right.add(btnDelete);
        right.add(btnManage);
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
                List<Cart> carts = cartService.getAllCarts();
                List<User> users = userService.getAllUsers();
                return new Object[]{carts, users};
            }
            @Override
            @SuppressWarnings("unchecked")
            protected void done() {
                try {
                    Object[] res = get();
                    currentCarts = (List<Cart>) res[0];
                    List<User> users = (List<User>) res[1];
                    populateTable(currentCarts, users);
                } catch (Exception e) {
                    UIUtils.showError(CartPanel.this,
                            "Failed to load: " + e.getMessage());
                }
            }
        };
        w.execute();
    }

    // ─────────────────────────────────────────
    // POPULATE TABLE
    // ─────────────────────────────────────────
    private void populateTable(List<Cart> carts, List<User> users) {
        tableModel.setRowCount(0);
        if (carts == null) return;
        int i = 1;
        for (Cart c : carts) {
            String userName = "Unknown";
            if (c.getUserId() != null) {
                for (User u : users) {
                    if (u.getId().equals(c.getUserId())) {
                        userName = u.getName();
                        break;
                    }
                }
            }
            int itemCount = c.getItems() != null ? c.getItems().size() : 0;
            tableModel.addRow(new Object[]{
                    i++,
                    c.getUserId() != null
                            ? c.getUserId().toHexString() : "—",
                    userName,
                    itemCount + " item(s)",
                    String.format("$%.2f", c.getTotalAmount())
            });
        }
    }

    // ─────────────────────────────────────────
    // GET SELECTED
    // ─────────────────────────────────────────
    private Cart getSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || currentCarts == null) return null;
        int modelRow = table.convertRowIndexToModel(row);
        if (modelRow >= currentCarts.size()) return null;
        return currentCarts.get(modelRow);
    }

    // ─────────────────────────────────────────
    // VIEW CART ITEMS DIALOG
    // ─────────────────────────────────────────
    private void showCartItems(Cart cart) {
        JDialog dlg = new JDialog(
                (Frame) SwingUtilities.getWindowAncestor(this),
                "Cart Items", true);
        dlg.setSize(500, 360);
        dlg.setLocationRelativeTo(this);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIConstants.STAT_ORANGE);
        header.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        JLabel hLbl = new JLabel("🛒  Cart — "
                + (cart.getUserId() != null
                ? cart.getUserId().toHexString() : "Unknown"));
        hLbl.setFont(UIConstants.FONT_SUBTITLE);
        hLbl.setForeground(Color.WHITE);
        header.add(hLbl, BorderLayout.WEST);
        JLabel totalLbl = new JLabel(
                String.format("Total: $%.2f", cart.getTotalAmount()));
        totalLbl.setFont(UIConstants.FONT_SUBTITLE);
        totalLbl.setForeground(Color.WHITE);
        header.add(totalLbl, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        DefaultTableModel model = UIUtils.createTableModel(
                new String[]{"Product", "Price", "Qty", "Subtotal"});
        JTable t = new JTable(model);
        UIUtils.styleTable(t);

        if (cart.getItems() != null) {
            for (CartItem item : cart.getItems()) {
                model.addRow(new Object[]{
                        item.getName(),
                        String.format("$%.2f", item.getPrice()),
                        item.getQuantity(),
                        String.format("$%.2f", item.getSubtotal())
                });
            }
        }

        root.add(UIUtils.scrollPane(t), BorderLayout.CENTER);

        JPanel btnP = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 10));
        btnP.setBackground(Color.WHITE);
        btnP.setBorder(BorderFactory.createMatteBorder(
                1, 0, 0, 0, UIConstants.DIVIDER));
        JButton close = UIUtils.createButton(
                "Close", UIConstants.STAT_ORANGE, Color.WHITE);
        close.addActionListener(e -> dlg.dispose());
        btnP.add(close);
        root.add(btnP, BorderLayout.SOUTH);

        dlg.setContentPane(root);
        dlg.setVisible(true);
    }

    private void configureColumns() {
        int[] widths = {40, 200, 160, 90, 120};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }
}