package com.shop.ui.dialogs;

import com.shop.model.*;
import com.shop.service.*;
import com.shop.util.UIConstants;
import com.shop.util.UIUtils;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDialog extends JDialog {

    private final OrderService   orderService   = new OrderService();
    private final UserService    userService    = new UserService();
    private final ProductService productService = new ProductService();
    private final CartService    cartService    = new CartService();

    private boolean saved = false;

    // Mode
    private final boolean cartMode;
    private final Cart    sourceCart;
    private final User    cartOwner;   // kept for post-load selection

    // Widgets
    private JComboBox<UserItem>    cbUser;
    private JComboBox<ProductItem> cbProduct;
    private JTextField             tfQty, tfCity, tfStreet;
    private JTable                 itemsTable;
    private EditableItemsModel     itemsModel;
    private JLabel                 lblTotal;
    private JButton                btnAddItem;
    private JButton                btnRemoveLast;

    // ─────────────────────────────────────────
    // CONSTRUCTOR 1 — Manual order
    // ─────────────────────────────────────────
    public OrderDialog(Frame parent) {
        super(parent, "Create New Order", true);
        this.cartMode   = false;
        this.sourceCart = null;
        this.cartOwner  = null;
        buildUI();
        loadUsersAndProducts(null);   // null = no user to pre-select
        pack();
        setMinimumSize(new Dimension(680, 600));
        setLocationRelativeTo(parent);
    }

    // ─────────────────────────────────────────
    // CONSTRUCTOR 2 — Order from Cart
    // ─────────────────────────────────────────
    public OrderDialog(Frame parent, Cart cart, User owner) {
        super(parent,
                "Place Order — " + owner.getName(), true);
        this.cartMode   = true;
        this.sourceCart = cart;
        this.cartOwner  = owner;
        buildUI();

        // Pass owner so loadUsers() selects them
        // once the combo is actually populated
        loadUsersAndProducts(owner);

        pack();
        setMinimumSize(new Dimension(680, 600));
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
        header.setBackground(cartMode
                ? UIConstants.STAT_TEAL
                : UIConstants.STAT_ORANGE);
        header.setBorder(BorderFactory.createEmptyBorder(
                16, 20, 16, 20));

        JLabel title = new JLabel(cartMode
                ? "🛒  Place Order from Cart"
                : "📋  Create New Order");
        title.setFont(UIConstants.FONT_SUBTITLE);
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);

        if (cartMode) {
            JLabel badge = new JLabel(
                    "Edit qty or remove items before placing");
            badge.setFont(UIConstants.FONT_SMALL);
            badge.setForeground(new Color(204, 251, 241));
            header.add(badge, BorderLayout.EAST);
        }
        root.add(header, BorderLayout.NORTH);

        // ── Body ──────────────────────────────
        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setBackground(Color.WHITE);
        body.setBorder(BorderFactory.createEmptyBorder(
                20, 20, 12, 20));

        body.add(buildLeftPanel(),  BorderLayout.WEST);
        body.add(buildRightPanel(), BorderLayout.CENTER);
        root.add(body, BorderLayout.CENTER);

        // ── Buttons ───────────────────────────
        root.add(buildButtonPanel(), BorderLayout.SOUTH);
        setContentPane(root);
    }

    // ─────────────────────────────────────────
    // LEFT PANEL
    // ─────────────────────────────────────────
    private JPanel buildLeftPanel() {
        JPanel left = new JPanel();
        left.setBackground(Color.WHITE);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setPreferredSize(new Dimension(260, 0));

        // ── Customer ──────────────────────────
        left.add(sectionLabel("👤  Customer",
                cartMode ? UIConstants.STAT_TEAL
                        : UIConstants.PRIMARY));
        left.add(Box.createVerticalStrut(8));

        cbUser = new JComboBox<>();
        cbUser.setFont(UIConstants.FONT_BODY);
        cbUser.setBackground(Color.WHITE);
        cbUser.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 34));
        // In cart mode user is fixed — no switching
        cbUser.setEnabled(!cartMode);
        left.add(cbUser);
        left.add(Box.createVerticalStrut(16));

        // ── Shipping ──────────────────────────
        left.add(sectionLabel("🏠  Shipping Address",
                cartMode ? UIConstants.STAT_TEAL
                        : UIConstants.PRIMARY));
        left.add(Box.createVerticalStrut(8));

        tfCity   = styledField("City");
        tfStreet = styledField("Street");
        left.add(labeledRow("City *",   tfCity));
        left.add(Box.createVerticalStrut(8));
        left.add(labeledRow("Street *", tfStreet));
        left.add(Box.createVerticalStrut(16));

        // ── Add Products (manual mode only) ───
        Color addColor = cartMode
                ? UIConstants.TEXT_SECONDARY
                : UIConstants.PRIMARY;
        left.add(sectionLabel("📦  Add Products", addColor));
        left.add(Box.createVerticalStrut(8));

        cbProduct = new JComboBox<>();
        cbProduct.setFont(UIConstants.FONT_BODY);
        cbProduct.setBackground(Color.WHITE);
        cbProduct.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 34));
        cbProduct.setEnabled(!cartMode);
        left.add(cbProduct);
        left.add(Box.createVerticalStrut(8));

        tfQty = styledField("1");
        tfQty.setEnabled(!cartMode);
        left.add(labeledRow("Qty *", tfQty));
        left.add(Box.createVerticalStrut(10));

        btnAddItem = UIUtils.createButton(
                "➕  Add Product",
                cartMode ? new Color(210, 210, 210)
                        : UIConstants.PRIMARY,
                cartMode ? UIConstants.TEXT_SECONDARY
                        : Color.WHITE);
        btnAddItem.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnAddItem.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 34));
        btnAddItem.setEnabled(!cartMode);
        btnAddItem.addActionListener(e -> onAddItem());
        left.add(btnAddItem);
        left.add(Box.createVerticalStrut(8));

        btnRemoveLast = UIUtils.dangerButton(
                "🗑  Remove Last");
        btnRemoveLast.setAlignmentX(
                Component.LEFT_ALIGNMENT);
        btnRemoveLast.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 34));
        btnRemoveLast.setEnabled(!cartMode);
        btnRemoveLast.addActionListener(
                e -> onRemoveLast());
        left.add(btnRemoveLast);

        // Cart mode instructions
        if (cartMode) {
            left.add(Box.createVerticalStrut(16));

            String[] hints = {
                    "ℹ  Cart items are pre-loaded.",
                    "✏  Double-click Qty to edit.",
                    "🗑  Click ✕ to remove a row.",
                    "✅  Fill address → Place Order."
            };
            for (String h : hints) {
                JLabel lbl = UIUtils.createLabel(
                        h, UIConstants.FONT_SMALL,
                        UIConstants.STAT_TEAL);
                lbl.setAlignmentX(
                        Component.LEFT_ALIGNMENT);
                lbl.setBorder(
                        BorderFactory.createEmptyBorder(
                                2, 0, 2, 0));
                left.add(lbl);
            }
        }

        return left;
    }

    // ─────────────────────────────────────────
    // RIGHT PANEL — editable items table
    // ─────────────────────────────────────────
    private JPanel buildRightPanel() {
        JPanel right = new JPanel(
                new BorderLayout(0, 8));
        right.setBackground(Color.WHITE);

        // Header row
        JPanel rhdr = new JPanel(new BorderLayout());
        rhdr.setOpaque(false);
        JLabel itemsTitle = UIUtils.createLabel(
                cartMode
                        ? "🛒  Cart Items  (editable)"
                        : "📋  Order Items",
                UIConstants.FONT_SUBTITLE,
                UIConstants.TEXT_PRIMARY);
        rhdr.add(itemsTitle, BorderLayout.WEST);

        if (cartMode) {
            JLabel editHint = UIUtils.createLabel(
                    "Double-click Qty to edit",
                    UIConstants.FONT_SMALL,
                    UIConstants.TEXT_SECONDARY);
            rhdr.add(editHint, BorderLayout.EAST);
        }
        right.add(rhdr, BorderLayout.NORTH);

        // Items table — custom editable model
        itemsModel = new EditableItemsModel();
        itemsTable = new JTable(itemsModel);
        UIUtils.styleTable(itemsTable);

        // Column widths
        itemsTable.getColumnModel()
                .getColumn(0).setPreferredWidth(180);
        itemsTable.getColumnModel()
                .getColumn(1).setPreferredWidth(75);
        itemsTable.getColumnModel()
                .getColumn(2).setPreferredWidth(60);
        itemsTable.getColumnModel()
                .getColumn(3).setPreferredWidth(85);
        itemsTable.getColumnModel()
                .getColumn(4).setPreferredWidth(45);

        // Remove button column renderer + editor
        itemsTable.getColumnModel()
                .getColumn(4)
                .setCellRenderer(new RemoveBtnRenderer());
        itemsTable.getColumnModel()
                .getColumn(4)
                .setCellEditor(new RemoveBtnEditor());

        // Qty column — editable only in cart mode
        // Recalculate total when qty cell changes
        itemsModel.addTableModelListener(e -> {
            if (e.getColumn() == 2) {  // Qty column
                recalculateTotal();
            }
        });

        right.add(UIUtils.scrollPane(itemsTable),
                BorderLayout.CENTER);

        // Total row
        JPanel totalRow = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 0, 4));
        totalRow.setBackground(Color.WHITE);
        lblTotal = UIUtils.createLabel(
                "Total: $0.00",
                UIConstants.FONT_SUBTITLE,
                UIConstants.STAT_GREEN);
        totalRow.add(lblTotal);
        right.add(totalRow, BorderLayout.SOUTH);

        return right;
    }

    // ─────────────────────────────────────────
    // BUTTON PANEL
    // ─────────────────────────────────────────
    private JPanel buildButtonPanel() {
        JPanel p = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 12, 12));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createMatteBorder(
                1, 0, 0, 0, UIConstants.DIVIDER));

        JButton btnCancel = UIUtils.defaultButton("Cancel");
        Color   btnColor  = cartMode
                ? UIConstants.STAT_TEAL
                : UIConstants.STAT_GREEN;
        String  btnLabel  = cartMode
                ? "🛒  Place Order"
                : "✅  Create Order";
        JButton btnCreate = UIUtils.createButton(
                btnLabel, btnColor, Color.WHITE);
        btnCreate.setPreferredSize(new Dimension(150, 34));

        btnCancel.addActionListener(e -> dispose());
        btnCreate.addActionListener(e -> onCreateOrder());

        p.add(btnCancel);
        p.add(btnCreate);
        return p;
    }

    // ─────────────────────────────────────────
    // LOAD USERS + PRODUCTS — single worker
    // Solves the race condition: selection happens
    // inside done() after combo is populated
    // ─────────────────────────────────────────
    private void loadUsersAndProducts(User userToSelect) {
        SwingWorker<Object[], Void> w = new SwingWorker<>() {
            @Override
            protected Object[] doInBackground() {
                return new Object[]{
                        userService.getAllUsers(),
                        productService.getAllProducts()
                };
            }

            @Override
            @SuppressWarnings("unchecked")
            protected void done() {
                try {
                    Object[]       res      = get();
                    List<User>     users    =
                            (List<User>)    res[0];
                    List<Product>  products =
                            (List<Product>) res[1];

                    // Populate users combo
                    cbUser.removeAllItems();
                    for (User u : users) {
                        cbUser.addItem(new UserItem(u));
                    }

                    // Select correct user NOW — combo
                    // is populated so selection works
                    if (userToSelect != null) {
                        for (int i = 0;
                             i < cbUser.getItemCount();
                             i++) {
                            UserItem ui =
                                    cbUser.getItemAt(i);
                            if (ui.user.getId().equals(
                                    userToSelect.getId())) {
                                cbUser.setSelectedIndex(i);
                                break;
                            }
                        }
                    }

                    // Populate products combo
                    cbProduct.removeAllItems();
                    for (Product p : products) {
                        cbProduct.addItem(
                                new ProductItem(p));
                    }

                    // Load cart items AFTER products
                    // are ready (needed for stock checks)
                    if (cartMode && sourceCart != null) {
                        loadItemsFromCart(sourceCart);
                    }

                } catch (Exception ignored) {}
            }
        };
        w.execute();
    }

    // ─────────────────────────────────────────
    // LOAD ITEMS FROM CART
    // ─────────────────────────────────────────
    private void loadItemsFromCart(Cart cart) {
        itemsModel.clearRows();
        if (cart.getItems() == null) return;
        for (CartItem ci : cart.getItems()) {
            itemsModel.addRow(new ItemRow(
                    ci.getProductId().toHexString(),
                    ci.getName(),
                    ci.getPrice(),
                    ci.getQuantity()
            ));
        }
        recalculateTotal();
    }

    // ─────────────────────────────────────────
    // ADD ITEM (manual mode)
    // ─────────────────────────────────────────
    private void onAddItem() {
        ProductItem pi =
                (ProductItem) cbProduct.getSelectedItem();
        if (pi == null) {
            UIUtils.showError(this,
                    "Please select a product.");
            return;
        }
        int qty;
        try {
            qty = Integer.parseInt(
                    tfQty.getText().trim());
            if (qty < 1) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            UIUtils.showError(this,
                    "Quantity must be a positive number.");
            return;
        }
        if (pi.product.getStock() < qty) {
            UIUtils.showError(this,
                    "Insufficient stock. Available: "
                            + pi.product.getStock());
            return;
        }
        itemsModel.addRow(new ItemRow(
                pi.product.getId().toHexString(),
                pi.product.getName(),
                pi.product.getPrice(),
                qty
        ));
        recalculateTotal();
    }

    // ─────────────────────────────────────────
    // REMOVE LAST ITEM (manual mode)
    // ─────────────────────────────────────────
    private void onRemoveLast() {
        int rowCount = itemsModel.getRowCount();
        if (rowCount > 0) {
            itemsModel.removeRow(rowCount - 1);
            recalculateTotal();
        }
    }

    // ─────────────────────────────────────────
    // REMOVE SPECIFIC ROW (called by Remove btn)
    // ─────────────────────────────────────────
    private void removeRow(int row) {
        if (row >= 0 && row < itemsModel.getRowCount()) {
            itemsModel.removeRow(row);
            recalculateTotal();
        }
    }

    // ─────────────────────────────────────────
    // RECALCULATE TOTAL
    // ─────────────────────────────────────────
    private void recalculateTotal() {
        double total = 0;
        for (int i = 0; i < itemsModel.getRowCount(); i++) {
            double price = itemsModel.getPrice(i);
            int    qty   = itemsModel.getQty(i);
            double sub   = price * qty;
            // Update subtotal cell
            itemsModel.setSubtotal(i,
                    String.format("$%.2f", sub));
            total += sub;
        }
        lblTotal.setText(
                String.format("Total:  $%.2f", total));
    }

    // ─────────────────────────────────────────
    // CREATE ORDER
    // ─────────────────────────────────────────
    private void onCreateOrder() {
        // Stop any active cell editing first
        if (itemsTable.isEditing()) {
            itemsTable.getCellEditor().stopCellEditing();
        }

        UserItem ui = (UserItem) cbUser.getSelectedItem();
        if (ui == null) {
            UIUtils.showError(this,
                    "Please select a customer.");
            return;
        }
        if (itemsModel.getRowCount() == 0) {
            UIUtils.showError(this,
                    "There are no products in this order.");
            return;
        }
        String city   = tfCity.getText().trim();
        String street = tfStreet.getText().trim();
        if (city.isEmpty()) {
            UIUtils.showError(this, "City is required.");
            return;
        }
        if (street.isEmpty()) {
            UIUtils.showError(this, "Street is required.");
            return;
        }

        // Build OrderItem list from table model
        List<OrderItem> orderItems = new ArrayList<>();
        for (int i = 0; i < itemsModel.getRowCount(); i++) {
            int qty = itemsModel.getQty(i);
            if (qty < 1) {
                UIUtils.showError(this,
                        "Quantity must be at least 1 for: "
                                + itemsModel.getProductName(i));
                return;
            }
            orderItems.add(new OrderItem(
                    new org.bson.types.ObjectId(
                            itemsModel.getProductId(i)),
                    itemsModel.getProductName(i),
                    itemsModel.getPrice(i),
                    qty
            ));
        }

        // Validate stock before committing
        for (OrderItem item : orderItems) {
            Product p = productService.getProductById(
                    item.getProductId());
            if (p == null) {
                UIUtils.showError(this,
                        "Product no longer exists: "
                                + item.getName());
                return;
            }
            if (p.getStock() < item.getQuantity()) {
                UIUtils.showError(this,
                        "Insufficient stock for \""
                                + item.getName() + "\".\n"
                                + "Available: " + p.getStock()
                                + "  —  Requested: "
                                + item.getQuantity());
                return;
            }
        }

        try {
            // Step 1 — Create order
            orderService.createOrder(
                    ui.user.getId(),
                    orderItems,
                    city, street
            );

            // Step 2 — Reduce stock
            for (OrderItem item : orderItems) {
                Product p = productService
                        .getProductById(item.getProductId());
                if (p != null) {
                    productService.updateStock(
                            p.getId().toHexString(),
                            p.getStock() - item.getQuantity()
                    );
                }
            }

            // Step 3 — Clear cart if cart mode
            if (cartMode && sourceCart != null) {
                cartService.clearCart(
                        sourceCart.getId().toHexString());
            }

            UIUtils.showSuccess(this,
                    cartMode
                            ? "✅ Order placed!\nYour cart has been cleared."
                            : "✅ Order created successfully!");
            saved = true;
            dispose();

        } catch (Exception ex) {
            UIUtils.showError(this,
                    "Failed to create order: "
                            + ex.getMessage());
        }
    }

    // ─────────────────────────────────────────
    // HELPERS
    // ─────────────────────────────────────────
    private JTextField styledField(String placeholder) {
        JTextField tf = new JTextField(placeholder, 15);
        tf.setFont(UIConstants.FONT_BODY);
        tf.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 34));
        tf.setBorder(BorderFactory.createCompoundBorder(
                new UIUtils.RoundedBorder(
                        6, UIConstants.CARD_BORDER),
                BorderFactory.createEmptyBorder(
                        4, 10, 4, 10)));
        return tf;
    }

    private JPanel labeledRow(String label,
                              JComponent input) {
        JPanel p = new JPanel(new BorderLayout(6, 0));
        p.setOpaque(false);
        p.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 36));
        JLabel lbl = UIUtils.createLabel(
                label, UIConstants.FONT_BOLD,
                UIConstants.TEXT_PRIMARY);
        lbl.setPreferredSize(new Dimension(60, 30));
        p.add(lbl,   BorderLayout.WEST);
        p.add(input, BorderLayout.CENTER);
        return p;
    }

    private JPanel sectionLabel(String text, Color color) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 28));
        JLabel lbl = UIUtils.createLabel(
                text, UIConstants.FONT_BOLD, color);
        p.add(lbl, BorderLayout.WEST);
        return p;
    }

    public boolean isSaved() { return saved; }

    // ═════════════════════════════════════════
    // INNER CLASS — ItemRow (data holder)
    // ═════════════════════════════════════════
    private static class ItemRow {
        String productId;
        String name;
        double price;
        int    qty;
        String subtotal;

        ItemRow(String pid, String name,
                double price, int qty) {
            this.productId = pid;
            this.name      = name;
            this.price     = price;
            this.qty       = qty;
            this.subtotal  = String.format(
                    "$%.2f", price * qty);
        }
    }

    // ═════════════════════════════════════════
    // INNER CLASS — EditableItemsModel
    // Columns: Product | Price | Qty | Subtotal | ✕
    // Only Qty column is editable
    // ═════════════════════════════════════════
    private class EditableItemsModel
            extends AbstractTableModel {

        private final String[] COLS = {
                "Product", "Price", "Qty", "Subtotal", ""
        };
        private final List<ItemRow> rows =
                new ArrayList<>();

        void addRow(ItemRow row) {
            rows.add(row);
            fireTableRowsInserted(
                    rows.size() - 1, rows.size() - 1);
        }

        void removeRow(int index) {
            rows.remove(index);
            fireTableRowsDeleted(index, index);
        }

        void clearRows() {
            int size = rows.size();
            rows.clear();
            if (size > 0) {
                fireTableRowsDeleted(0, size - 1);
            }
        }

        // Accessors used by onCreateOrder()
        String getProductId(int row) {
            return rows.get(row).productId;
        }
        String getProductName(int row) {
            return rows.get(row).name;
        }
        double getPrice(int row) {
            return rows.get(row).price;
        }
        int getQty(int row) {
            return rows.get(row).qty;
        }
        void setSubtotal(int row, String val) {
            rows.get(row).subtotal = val;
            fireTableCellUpdated(row, 3);
        }

        @Override public int getRowCount() {
            return rows.size();
        }
        @Override public int getColumnCount() {
            return COLS.length;
        }
        @Override public String getColumnName(int col) {
            return COLS[col];
        }

        // Only Qty (col 2) is editable
        @Override
        public boolean isCellEditable(int row, int col) {
            return col == 2;
        }

        @Override
        public Object getValueAt(int row, int col) {
            ItemRow r = rows.get(row);
            return switch (col) {
                case 0 -> r.name;
                case 1 -> String.format("$%.2f", r.price);
                case 2 -> r.qty;
                case 3 -> r.subtotal;
                case 4 -> "✕";   // remove button
                default -> "";
            };
        }

        @Override
        public void setValueAt(Object value,
                               int row, int col) {
            if (col != 2) return;  // only Qty editable
            try {
                int newQty = Integer.parseInt(
                        value.toString().trim());
                if (newQty < 1) {
                    UIUtils.showError(
                            OrderDialog.this,
                            "Quantity must be at least 1.");
                    return;
                }
                rows.get(row).qty = newQty;
                fireTableCellUpdated(row, 2);
                // Trigger total recalc
                recalculateTotal();
            } catch (NumberFormatException e) {
                UIUtils.showError(
                        OrderDialog.this,
                        "Please enter a valid number.");
            }
        }
    }

    // ═════════════════════════════════════════
    // INNER CLASS — RemoveBtnRenderer
    // Renders the ✕ button in the last column
    // ═════════════════════════════════════════
    private static class RemoveBtnRenderer
            extends JButton
            implements TableCellRenderer {

        RemoveBtnRenderer() {
            setOpaque(true);
            setText("✕");
            setFont(new Font("Segoe UI", Font.BOLD, 11));
            setForeground(UIConstants.DANGER);
            setBackground(new Color(254, 226, 226));
            setBorder(BorderFactory.createEmptyBorder(
                    2, 6, 2, 6));
            setFocusPainted(false);
            setBorderPainted(false);
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value,
                boolean isSelected, boolean hasFocus,
                int row, int col) {
            setBackground(isSelected
                    ? new Color(254, 200, 200)
                    : new Color(254, 226, 226));
            return this;
        }
    }

    // ═════════════════════════════════════════
    // INNER CLASS — RemoveBtnEditor
    // Handles click on ✕ button
    // ═════════════════════════════════════════
    private class RemoveBtnEditor
            extends AbstractCellEditor
            implements TableCellEditor {

        private final JButton btn;
        private       int     currentRow;

        RemoveBtnEditor() {
            btn = new JButton("✕");
            btn.setFont(
                    new Font("Segoe UI", Font.BOLD, 11));
            btn.setForeground(UIConstants.DANGER);
            btn.setBackground(new Color(254, 226, 226));
            btn.setBorder(BorderFactory.createEmptyBorder(
                    2, 6, 2, 6));
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setOpaque(true);

            btn.addActionListener(e -> {
                // Stop editing first then remove
                fireEditingStopped();
                removeRow(currentRow);
            });
        }

        @Override
        public Component getTableCellEditorComponent(
                JTable table, Object value,
                boolean isSelected, int row, int col) {
            currentRow = row;
            return btn;
        }

        @Override
        public Object getCellEditorValue() {
            return "✕";
        }
    }

    // ═════════════════════════════════════════
    // WRAPPER CLASSES
    // ═════════════════════════════════════════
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
                    + " [$"
                    + String.format("%.2f", product.getPrice())
                    + " | Stock: "
                    + product.getStock() + "]";
        }
    }
}