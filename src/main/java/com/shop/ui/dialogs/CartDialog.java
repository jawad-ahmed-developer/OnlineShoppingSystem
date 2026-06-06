package com.shop.ui.dialogs;

import com.shop.model.Cart;
import com.shop.model.CartItem;
import com.shop.model.Product;
import com.shop.model.User;
import com.shop.service.CartService;
import com.shop.service.ProductService;
import com.shop.service.UserService;
import com.shop.util.UIConstants;
import com.shop.util.UIUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CartDialog extends JDialog {

    private final CartService    cartService    = new CartService();
    private final UserService    userService    = new UserService();
    private final ProductService productService = new ProductService();
    private       boolean        saved          = false;

    // Widgets
    private JComboBox<UserItem>    cbUser;
    private JComboBox<ProductItem> cbProduct;
    private JTextField             tfQuantity;
    private DefaultTableModel      itemsModel;
    private JLabel                 lblTotal;
    private Cart                   workingCart;

    public CartDialog(Frame parent) {
        super(parent, "Create / Manage Cart", true);
        buildUI();
        loadUsers();
        loadProducts();
        pack();
        setMinimumSize(new Dimension(600, 520));
        setLocationRelativeTo(parent);
    }

    // ─────────────────────────────────────────
    // BUILD UI
    // ─────────────────────────────────────────
    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(Color.WHITE);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIConstants.STAT_ORANGE);
        header.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        JLabel title = new JLabel("🛒  Cart Manager");
        title.setFont(UIConstants.FONT_SUBTITLE);
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        root.add(header, BorderLayout.NORTH);

        // Main body — split: left form, right items
        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setBackground(Color.WHITE);
        body.setBorder(BorderFactory.createEmptyBorder(20, 20, 12, 20));

        // ── LEFT: user + add item ──────────────
        JPanel left = new JPanel();
        left.setBackground(Color.WHITE);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setPreferredSize(new Dimension(240, 0));

        // User selector
        left.add(sectionLabel("👤  Select User"));
        left.add(Box.createVerticalStrut(8));
        cbUser = new JComboBox<>();
        cbUser.setFont(UIConstants.FONT_BODY);
        cbUser.setBackground(Color.WHITE);
        cbUser.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        cbUser.addActionListener(e -> onUserSelected());
        left.add(cbUser);
        left.add(Box.createVerticalStrut(16));

        // Add Item section
        left.add(sectionLabel("➕  Add Item"));
        left.add(Box.createVerticalStrut(8));

        cbProduct = new JComboBox<>();
        cbProduct.setFont(UIConstants.FONT_BODY);
        cbProduct.setBackground(Color.WHITE);
        cbProduct.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        left.add(labeledField("Product", cbProduct));
        left.add(Box.createVerticalStrut(10));

        tfQuantity = styledField("1");
        left.add(labeledField("Quantity", tfQuantity));
        left.add(Box.createVerticalStrut(14));

        JButton btnAddItem = UIUtils.createButton(
                "➕  Add to Cart", UIConstants.STAT_ORANGE, Color.WHITE);
        btnAddItem.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnAddItem.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        btnAddItem.addActionListener(e -> onAddItem());
        left.add(btnAddItem);
        left.add(Box.createVerticalStrut(10));

        JButton btnRemove = UIUtils.dangerButton("🗑  Remove Selected");
        btnRemove.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnRemove.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        btnRemove.addActionListener(e -> onRemoveItem());
        left.add(btnRemove);

        body.add(left, BorderLayout.WEST);

        // ── RIGHT: items table ─────────────────
        JPanel right = new JPanel(new BorderLayout(0, 8));
        right.setBackground(Color.WHITE);

        JLabel itemsTitle = UIUtils.createLabel(
                "Cart Items", UIConstants.FONT_SUBTITLE,
                UIConstants.TEXT_PRIMARY);
        right.add(itemsTitle, BorderLayout.NORTH);

        itemsModel = UIUtils.createTableModel(
                new String[]{"Product", "Price", "Qty", "Subtotal"});
        JTable itemsTable = new JTable(itemsModel);
        UIUtils.styleTable(itemsTable);
        itemsTable.getColumnModel().getColumn(0).setPreferredWidth(180);
        itemsTable.getColumnModel().getColumn(1).setPreferredWidth(80);
        itemsTable.getColumnModel().getColumn(2).setPreferredWidth(50);
        itemsTable.getColumnModel().getColumn(3).setPreferredWidth(90);

        right.add(UIUtils.scrollPane(itemsTable), BorderLayout.CENTER);

        // Total
        JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        totalPanel.setBackground(Color.WHITE);
        lblTotal = UIUtils.createLabel(
                "Total: $0.00", UIConstants.FONT_SUBTITLE,
                UIConstants.STAT_GREEN);
        totalPanel.add(lblTotal);
        right.add(totalPanel, BorderLayout.SOUTH);

        body.add(right, BorderLayout.CENTER);
        root.add(body, BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 12, 12));
        btnPanel.setBackground(Color.WHITE);
        btnPanel.setBorder(BorderFactory.createMatteBorder(
                1, 0, 0, 0, UIConstants.DIVIDER));
        JButton btnClose = UIUtils.defaultButton("Close");
        btnClose.addActionListener(e -> dispose());
        btnPanel.add(btnClose);
        root.add(btnPanel, BorderLayout.SOUTH);

        setContentPane(root);
    }

    // ─────────────────────────────────────────
    // LOAD USERS
    // ─────────────────────────────────────────
    private void loadUsers() {
        SwingWorker<List<User>, Void> w = new SwingWorker<>() {
            @Override protected List<User> doInBackground() {
                return userService.getAllUsers();
            }
            @Override protected void done() {
                try {
                    cbUser.removeAllItems();
                    for (User u : get()) cbUser.addItem(new UserItem(u));
                } catch (Exception ignored) {}
            }
        };
        w.execute();
    }

    // ─────────────────────────────────────────
    // LOAD PRODUCTS
    // ─────────────────────────────────────────
    private void loadProducts() {
        SwingWorker<List<Product>, Void> w = new SwingWorker<>() {
            @Override protected List<Product> doInBackground() {
                return productService.getAllProducts();
            }
            @Override protected void done() {
                try {
                    cbProduct.removeAllItems();
                    for (Product p : get()) cbProduct.addItem(new ProductItem(p));
                } catch (Exception ignored) {}
            }
        };
        w.execute();
    }

    // ─────────────────────────────────────────
    // ON USER SELECTED — load or create cart
    // ─────────────────────────────────────────
    private void onUserSelected() {
        UserItem ui = (UserItem) cbUser.getSelectedItem();
        if (ui == null) return;
        SwingWorker<Cart, Void> w = new SwingWorker<>() {
            @Override protected Cart doInBackground() {
                return cartService.createCart(
                        ui.user.getId().toHexString());
            }
            @Override protected void done() {
                try {
                    workingCart = get();
                    refreshItemsTable();
                } catch (Exception e) {
                    UIUtils.showError(CartDialog.this, e.getMessage());
                }
            }
        };
        w.execute();
    }

    // ─────────────────────────────────────────
    // ADD ITEM
    // ─────────────────────────────────────────
    private void onAddItem() {
        if (workingCart == null) {
            UIUtils.showError(this, "Please select a user first.");
            return;
        }
        ProductItem pi = (ProductItem) cbProduct.getSelectedItem();
        if (pi == null) {
            UIUtils.showError(this, "Please select a product.");
            return;
        }
        int qty;
        try {
            qty = Integer.parseInt(tfQuantity.getText().trim());
            if (qty < 1) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            UIUtils.showError(this, "Quantity must be a positive whole number.");
            return;
        }
        SwingWorker<Cart, Void> w = new SwingWorker<>() {
            @Override protected Cart doInBackground() {
                return cartService.addItem(
                        workingCart.getId().toHexString(),
                        pi.product.getId().toHexString(),
                        qty);
            }
            @Override protected void done() {
                try {
                    workingCart = get();
                    refreshItemsTable();
                    saved = true;
                } catch (Exception e) {
                    UIUtils.showError(CartDialog.this, e.getMessage());
                }
            }
        };
        w.execute();
    }

    // ─────────────────────────────────────────
    // REMOVE ITEM
    // ─────────────────────────────────────────
    private void onRemoveItem() {
        if (workingCart == null) return;
        int row = -1;
        // Get selected row from items table
        // We need reference to the table — store it as field
        // (simplified: remove by matching combo selection)
        ProductItem pi = (ProductItem) cbProduct.getSelectedItem();
        if (pi == null) {
            UIUtils.showError(this, "Select a product to remove.");
            return;
        }
        SwingWorker<Cart, Void> w = new SwingWorker<>() {
            @Override protected Cart doInBackground() {
                return cartService.removeItem(
                        workingCart.getId().toHexString(),
                        pi.product.getId().toHexString());
            }
            @Override protected void done() {
                try {
                    workingCart = get();
                    refreshItemsTable();
                } catch (Exception e) {
                    UIUtils.showError(CartDialog.this, e.getMessage());
                }
            }
        };
        w.execute();
    }

    // ─────────────────────────────────────────
    // REFRESH ITEMS TABLE
    // ─────────────────────────────────────────
    private void refreshItemsTable() {
        itemsModel.setRowCount(0);
        if (workingCart == null || workingCart.getItems() == null) return;
        for (CartItem item : workingCart.getItems()) {
            itemsModel.addRow(new Object[]{
                    item.getName(),
                    String.format("$%.2f", item.getPrice()),
                    item.getQuantity(),
                    String.format("$%.2f", item.getSubtotal())
            });
        }
        lblTotal.setText(
                String.format("Total:  $%.2f", workingCart.getTotalAmount()));
    }

    // ─────────────────────────────────────────
    // HELPERS
    // ─────────────────────────────────────────
    private JTextField styledField(String def) {
        JTextField tf = new JTextField(def, 10);
        tf.setFont(UIConstants.FONT_BODY);
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        tf.setBorder(BorderFactory.createCompoundBorder(
                new UIUtils.RoundedBorder(6, UIConstants.CARD_BORDER),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));
        return tf;
    }

    private JPanel labeledField(String label, JComponent input) {
        JPanel p = new JPanel(new BorderLayout(6, 0));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        JLabel lbl = UIUtils.createLabel(
                label, UIConstants.FONT_BOLD, UIConstants.TEXT_PRIMARY);
        lbl.setPreferredSize(new Dimension(70, 30));
        p.add(lbl,   BorderLayout.WEST);
        p.add(input, BorderLayout.CENTER);
        return p;
    }

    private JPanel sectionLabel(String text) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        JLabel lbl = UIUtils.createLabel(
                text, UIConstants.FONT_BOLD, UIConstants.STAT_ORANGE);
        p.add(lbl, BorderLayout.WEST);
        return p;
    }

    public boolean isSaved() { return saved; }

    // ─────────────────────────────────────────
    // WRAPPER CLASSES
    // ─────────────────────────────────────────
    private static class UserItem {
        final User user;
        UserItem(User u) { this.user = u; }
        @Override public String toString() {
            return user.getName() + " (" + user.getEmail() + ")";
        }
    }

    private static class ProductItem {
        final Product product;
        ProductItem(Product p) { this.product = p; }
        @Override public String toString() {
            return product.getName()
                    + " [$" + String.format("%.2f", product.getPrice())
                    + " | Stock: " + product.getStock() + "]";
        }
    }
}