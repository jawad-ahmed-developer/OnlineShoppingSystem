package com.shop.ui;

import com.shop.model.Cart;
import com.shop.model.Order;
import com.shop.model.OrderItem;
import com.shop.model.User;
import com.shop.service.CartService;
import com.shop.service.OrderService;
import com.shop.service.UserService;
import com.shop.ui.dialogs.OrderDialog;
import com.shop.util.UIConstants;
import com.shop.util.UIUtils;
import com.shop.model.Payment;
import com.shop.service.PaymentService;
import com.shop.ui.dialogs.AddPaymentDialog;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.List;
import com.shop.model.Payment;



public class OrderPanel extends JPanel {

    private final OrderService      orderService = new OrderService();
    private final UserService       userService  = new UserService();
    private final CartService       cartService  = new CartService();
    private final DefaultTableModel tableModel;
    private final JTable            table;
    private       List<Order>       currentOrders;
    private       List<User>        currentUsers;
    private       JTextField        searchField;
    private final PaymentService paymentService = new PaymentService();
    public OrderPanel() {
        setBackground(UIConstants.CONTENT_BG);
        setLayout(new BorderLayout());

        tableModel = UIUtils.createTableModel(new String[]{
                "#", "Order ID", "Customer", "Items",
                "Total", "Status", "Payment", "Ordered At"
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
        bar.setPreferredSize(
                new Dimension(0, UIConstants.TOPBAR_HEIGHT));
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(
                        0, 0, 1, 0, UIConstants.DIVIDER),
                BorderFactory.createEmptyBorder(0, 28, 0, 20)));

        JLabel title = UIUtils.createLabel(
                "📋  Order Management",
                UIConstants.FONT_TITLE, UIConstants.TEXT_PRIMARY);
        bar.add(title, BorderLayout.WEST);

        JPanel right = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);

        searchField = UIUtils.createSearchField(
                "Filter by status...");
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                performSearch();
            }
        });

        JButton btnRefresh = UIUtils.defaultButton("⟳  Refresh");
        btnRefresh.addActionListener(e -> {
            searchField.setText("Filter by status...");
            searchField.setForeground(
                    UIConstants.TEXT_SECONDARY);
            loadData();
        });

        right.add(searchField);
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
        center.setBorder(BorderFactory.createEmptyBorder(
                0, 24, 0, 24));

        UIUtils.RoundedPanel card =
                new UIUtils.RoundedPanel(
                        UIConstants.CARD_RADIUS, Color.WHITE);
        card.setLayout(new BorderLayout());
        card.setBorder(new UIUtils.RoundedBorder(
                UIConstants.CARD_RADIUS,
                UIConstants.CARD_BORDER));
        card.add(UIUtils.scrollPane(table),
                BorderLayout.CENTER);
        center.add(card, BorderLayout.CENTER);
        return center;
    }

    // ─────────────────────────────────────────
    // BOTTOM BAR — KEY CHANGE IS HERE
    // ─────────────────────────────────────────
    private JPanel buildBottomBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Color.WHITE);
        bar.setPreferredSize(new Dimension(0, 60));
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(
                        1, 0, 0, 0, UIConstants.DIVIDER),
                BorderFactory.createEmptyBorder(
                        0, 24, 0, 24)));

        JLabel lblCount = UIUtils.createLabel(
                "0 orders",
                UIConstants.FONT_SMALL,
                UIConstants.TEXT_SECONDARY);
        tableModel.addTableModelListener(e ->
                lblCount.setText(
                        tableModel.getRowCount() + " order(s)"));

        JPanel right = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);

        JButton btnFromCart = UIUtils.createButton(
                "🛒  Order from Cart",
                UIConstants.STAT_TEAL, Color.WHITE);
        JButton btnNew = UIUtils.primaryButton(
                "➕  New Order");
        JButton btnPayment = UIUtils.createButton(
                "💳  Add Payment",
                UIConstants.STAT_PINK, Color.WHITE);
        JButton btnStatus = UIUtils.createButton(
                "🔄  Status",
                UIConstants.STAT_ORANGE, Color.WHITE);
        JButton btnView   =
                UIUtils.defaultButton("👁  View");
        JButton btnDelete =
                UIUtils.dangerButton("🗑  Delete");

        btnFromCart.setPreferredSize(
                new Dimension(155, 34));
        btnNew.setPreferredSize(
                new Dimension(120, 34));
        btnPayment.setPreferredSize(
                new Dimension(135, 34));
        btnStatus.setPreferredSize(
                new Dimension(100, 34));

        // Order from Cart
        btnFromCart.addActionListener(
                e -> showOrderFromCartPicker());

        // New Manual Order
        btnNew.addActionListener(e -> {
            OrderDialog dlg = new OrderDialog(
                    (Frame) SwingUtilities
                            .getWindowAncestor(this));
            dlg.setVisible(true);
            if (dlg.isSaved()) loadData();
        });

        // Add Payment — opens for selected order
        btnPayment.addActionListener(e -> {
            Order sel = getSelected();
            if (sel == null) {
                UIUtils.showError(this,
                        "Please select an order "
                                + "to add payment for.");
                return;
            }
            // Check no payment exists already
            Payment existing =
                    paymentService.getPaymentByOrderId(
                            sel.getId().toHexString());
            if (existing != null) {
                UIUtils.showError(this,
                        "A payment already exists "
                                + "for this order.\n\n"
                                + "Go to the Payments panel "
                                + "to update its status.");
                return;
            }
            AddPaymentDialog dlg =
                    new AddPaymentDialog(
                            (Frame) SwingUtilities
                                    .getWindowAncestor(this),
                            sel);
            dlg.setVisible(true);
            if (dlg.isSaved()) loadData();
        });

        // Update Status
        btnStatus.addActionListener(e -> {
            Order sel = getSelected();
            if (sel == null) {
                UIUtils.showError(this,
                        "Please select an order.");
                return;
            }
            showUpdateStatus(sel);
        });

        // View
        btnView.addActionListener(e -> {
            Order sel = getSelected();
            if (sel == null) {
                UIUtils.showError(this,
                        "Please select an order to view.");
                return;
            }
            showDetail(sel);
        });

        // Delete
        btnDelete.addActionListener(e -> {
            Order sel = getSelected();
            if (sel == null) {
                UIUtils.showError(this,
                        "Please select an order to delete.");
                return;
            }
            if (UIUtils.confirm(this,
                    "Delete order "
                            + sel.getId().toHexString()
                            + "?")) {
                try {
                    orderService.deleteOrder(
                            sel.getId().toHexString());
                    UIUtils.showSuccess(this,
                            "Order deleted.");
                    loadData();
                } catch (Exception ex) {
                    UIUtils.showError(this,
                            ex.getMessage());
                }
            }
        });

        right.add(btnView);
        right.add(btnStatus);
        right.add(btnDelete);
        right.add(btnPayment);
        right.add(btnNew);
        right.add(btnFromCart);
        bar.add(lblCount, BorderLayout.WEST);
        bar.add(right,    BorderLayout.EAST);
        return bar;
    }

    // ─────────────────────────────────────────
    // ORDER FROM CART PICKER DIALOG
    // Shows all carts that have items and lets
    // the user pick which cart to order from
    // ─────────────────────────────────────────
    private void showOrderFromCartPicker() {
        SwingWorker<Object[], Void> w = new SwingWorker<>() {
            @Override
            protected Object[] doInBackground() {
                List<Cart> carts =
                        cartService.getAllCarts();
                List<User> users =
                        userService.getAllUsers();
                return new Object[]{carts, users};
            }

            @Override
            @SuppressWarnings("unchecked")
            protected void done() {
                try {
                    Object[]   res   = get();
                    List<Cart> carts =
                            (List<Cart>) res[0];
                    List<User> users =
                            (List<User>) res[1];

                    // Filter: only carts with items
                    List<Cart> activeCarts =
                            carts.stream()
                                    .filter(c ->
                                            c.getItems() != null
                                                    && !c.getItems().isEmpty())
                                    .toList();

                    if (activeCarts.isEmpty()) {
                        UIUtils.showError(
                                OrderPanel.this,
                                "No active carts found.\n\n"
                                        + "Please add products to a "
                                        + "cart first via the "
                                        + "Carts module.");
                        return;
                    }

                    // Build picker entries
                    CartPickerItem[] items =
                            activeCarts.stream()
                                    .map(c -> {
                                        User owner = users.stream()
                                                .filter(u -> u.getId()
                                                        .equals(c.getUserId()))
                                                .findFirst()
                                                .orElse(null);
                                        return new CartPickerItem(
                                                c, owner);
                                    })
                                    .toArray(CartPickerItem[]::new);

                    // Show picker
                    CartPickerItem chosen =
                            (CartPickerItem)
                                    JOptionPane.showInputDialog(
                                            OrderPanel.this,
                                            "Select a cart to order from:",
                                            "🛒  Order from Cart",
                                            JOptionPane.PLAIN_MESSAGE,
                                            null,
                                            items,
                                            items[0]);

                    if (chosen == null) return;

                    // Find owner user object
                    User owner = users.stream()
                            .filter(u -> u.getId().equals(
                                    chosen.cart.getUserId()))
                            .findFirst()
                            .orElse(null);

                    if (owner == null) {
                        UIUtils.showError(
                                OrderPanel.this,
                                "Could not find cart owner.");
                        return;
                    }

                    // Open OrderDialog in cart mode
                    OrderDialog dlg = new OrderDialog(
                            (Frame) SwingUtilities
                                    .getWindowAncestor(
                                            OrderPanel.this),
                            chosen.cart,
                            owner);
                    dlg.setVisible(true);
                    if (dlg.isSaved()) loadData();

                } catch (Exception ex) {
                    UIUtils.showError(
                            OrderPanel.this,
                            "Error: " + ex.getMessage());
                }
            }
        };
        w.execute();
    }

    // ─────────────────────────────────────────
    // LOAD DATA
    // ─────────────────────────────────────────
    public void loadData() {
        SwingWorker<Object[], Void> w = new SwingWorker<>() {
            @Override
            protected Object[] doInBackground() {
                return new Object[]{
                        orderService.getAllOrders(),
                        userService.getAllUsers()
                };
            }

            @Override
            @SuppressWarnings("unchecked")
            protected void done() {
                try {
                    Object[] res = get();
                    currentOrders =
                            (List<Order>) res[0];
                    currentUsers  =
                            (List<User>)  res[1];
                    populateTable(
                            currentOrders, currentUsers);
                } catch (Exception e) {
                    UIUtils.showError(OrderPanel.this,
                            "Failed to load: "
                                    + e.getMessage());
                }
            }
        };
        w.execute();
    }

    // ─────────────────────────────────────────
    // SEARCH
    // ─────────────────────────────────────────
    private void performSearch() {
        String kw = searchField.getText().trim();
        if (kw.isEmpty()
                || kw.equals("Filter by status...")) {
            if (currentOrders != null && currentUsers != null) {
                populateTable(currentOrders, currentUsers);
            }
            return;
        }
        SwingWorker<Object[], Void> w = new SwingWorker<>() {
            @Override
            protected Object[] doInBackground() {
                return new Object[]{
                        orderService.searchOrders(kw),
                        userService.getAllUsers()
                };
            }

            @Override
            @SuppressWarnings("unchecked")
            protected void done() {
                try {
                    Object[] res = get();
                    populateTable(
                            (List<Order>) res[0],
                            (List<User>)  res[1]);
                } catch (Exception e) {
                    UIUtils.showError(
                            OrderPanel.this, e.getMessage());
                }
            }
        };
        w.execute();
    }

    // ─────────────────────────────────────────
    // POPULATE TABLE
    // ─────────────────────────────────────────
    // FIND AND REPLACE the entire populateTable() method:
    private void populateTable(List<Order> orders,
                               List<User>  users) {
        tableModel.setRowCount(0);
        if (orders == null) return;
        SimpleDateFormat sdf =
                new SimpleDateFormat("MMM dd, yyyy");
        int i = 1;
        for (Order o : orders) {

            // Resolve customer name
            String userName = "Unknown";
            if (o.getUserId() != null) {
                for (User u : users) {
                    if (u.getId().equals(o.getUserId())) {
                        userName = u.getName();
                        break;
                    }
                }
            }

            // Check if a payment exists and is Paid
            String paymentLabel = "";
            try {
                Payment p = paymentService
                        .getPaymentByOrderId(
                                o.getId().toHexString());
                if (p != null) {
                    paymentLabel = p.getPaymentStatus();
                }
            } catch (Exception ignored) {}

            int itemCount = o.getProducts() != null
                    ? o.getProducts().size() : 0;

            tableModel.addRow(new Object[]{
                    i++,
                    o.getId().toHexString()
                            .substring(0, 10) + "...",
                    userName,
                    itemCount + " item(s)",
                    String.format("$%.2f", o.getTotalAmount()),
                    o.getStatus(),
                    paymentLabel,
                    o.getOrderedAt() != null
                            ? sdf.format(o.getOrderedAt()) : "—"
            });
        }
    }

    // ─────────────────────────────────────────
    // GET SELECTED ORDER
    // ─────────────────────────────────────────
    private Order getSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || currentOrders == null) return null;
        int modelRow =
                table.convertRowIndexToModel(row);
        if (modelRow >= currentOrders.size()) return null;
        return currentOrders.get(modelRow);
    }

    // ─────────────────────────────────────────
    // UPDATE STATUS DIALOG
    // ─────────────────────────────────────────
    private void showUpdateStatus(Order order) {
        JComboBox<String> cbStatus =
                new JComboBox<>(OrderService.VALID_STATUSES);
        cbStatus.setSelectedItem(order.getStatus());
        cbStatus.setFont(UIConstants.FONT_BODY);

        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(Color.WHITE);
        panel.add(new JLabel("Select new status:"),
                BorderLayout.NORTH);
        panel.add(cbStatus, BorderLayout.CENTER);

        int res = JOptionPane.showConfirmDialog(
                this, panel,
                "Update Order Status",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (res == JOptionPane.OK_OPTION) {
            String newStatus =
                    (String) cbStatus.getSelectedItem();
            try {
                orderService.updateOrderStatus(
                        order.getId().toHexString(),
                        newStatus);
                UIUtils.showSuccess(this,
                        "Status updated to: " + newStatus);
                loadData();
            } catch (Exception ex) {
                UIUtils.showError(this, ex.getMessage());
            }
        }
    }

    // ─────────────────────────────────────────
    // DETAIL DIALOG
    // ─────────────────────────────────────────
    private void showDetail(Order order) {
        JDialog dlg = new JDialog(
                (Frame) SwingUtilities
                        .getWindowAncestor(this),
                "Order Details", true);
        dlg.setSize(500, 480);
        dlg.setLocationRelativeTo(this);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIConstants.STAT_ORANGE);
        header.setBorder(BorderFactory.createEmptyBorder(
                14, 20, 14, 20));
        JLabel hLbl = new JLabel("📋  Order — "
                + order.getId().toHexString()
                .substring(0, 12) + "...");
        hLbl.setFont(UIConstants.FONT_SUBTITLE);
        hLbl.setForeground(Color.WHITE);
        JLabel statusLbl = new JLabel(order.getStatus());
        statusLbl.setFont(UIConstants.FONT_BOLD);
        statusLbl.setForeground(Color.WHITE);
        header.add(hLbl,      BorderLayout.WEST);
        header.add(statusLbl, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setBackground(Color.WHITE);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(BorderFactory.createEmptyBorder(
                16, 24, 16, 24));

        SimpleDateFormat sdf =
                new SimpleDateFormat("MMM dd, yyyy HH:mm");

        addDetailRow(body, "Order ID",
                order.getId().toHexString());
        addDetailRow(body, "Customer ID",
                order.getUserId() != null
                        ? order.getUserId().toHexString() : "—");
        addDetailRow(body, "Status", order.getStatus());
        addDetailRow(body, "Total",
                String.format("$%.2f",
                        order.getTotalAmount()));
        addDetailRow(body, "Ordered At",
                order.getOrderedAt() != null
                        ? sdf.format(order.getOrderedAt()) : "—");

        if (order.getShippingAddress() != null) {
            addDetailRow(body, "Ship City",
                    order.getShippingAddress().getCity());
            addDetailRow(body, "Ship Street",
                    order.getShippingAddress().getStreet());
        }

        body.add(Box.createVerticalStrut(12));
        JLabel itemsLbl = UIUtils.createLabel(
                "Products:", UIConstants.FONT_BOLD,
                UIConstants.TEXT_SECONDARY);
        itemsLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(itemsLbl);
        body.add(Box.createVerticalStrut(6));

        DefaultTableModel im = UIUtils.createTableModel(
                new String[]{"Product", "Price",
                        "Qty", "Subtotal"});
        JTable it = new JTable(im);
        UIUtils.styleTable(it);
        it.setPreferredScrollableViewportSize(
                new Dimension(400, 120));

        if (order.getProducts() != null) {
            for (OrderItem oi : order.getProducts()) {
                im.addRow(new Object[]{
                        oi.getName(),
                        String.format("$%.2f", oi.getPrice()),
                        oi.getQuantity(),
                        String.format("$%.2f", oi.getSubtotal())
                });
            }
        }
        JScrollPane isp = UIUtils.scrollPane(it);
        isp.setAlignmentX(Component.LEFT_ALIGNMENT);
        isp.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 140));
        body.add(isp);

        JScrollPane bodyScroll = new JScrollPane(body);
        bodyScroll.setBorder(
                BorderFactory.createEmptyBorder());
        root.add(bodyScroll, BorderLayout.CENTER);

        JPanel btnP = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 16, 10));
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

    // ─────────────────────────────────────────
    // DETAIL ROW HELPER
    // ─────────────────────────────────────────
    private void addDetailRow(JPanel parent,
                              String label,
                              String value) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 34));
        row.setBorder(BorderFactory.createEmptyBorder(
                4, 0, 4, 0));
        JLabel lbl = UIUtils.createLabel(
                label + ":", UIConstants.FONT_BOLD,
                UIConstants.TEXT_SECONDARY);
        lbl.setPreferredSize(new Dimension(100, 26));
        JLabel val = UIUtils.createLabel(
                value, UIConstants.FONT_BODY,
                UIConstants.TEXT_PRIMARY);
        val.setToolTipText(value);
        row.add(lbl, BorderLayout.WEST);
        row.add(val, BorderLayout.CENTER);
        parent.add(row);
        JSeparator sep = new JSeparator();
        sep.setForeground(UIConstants.DIVIDER);
        sep.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 1));
        parent.add(sep);
    }

    // ─────────────────────────────────────────
    // COLUMN CONFIG
    // ─────────────────────────────────────────

    private void configureColumns() {
        int[] widths = {40, 120, 140, 70, 90, 100, 80, 100};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(widths[i]);
        }
        // Order status renderer — column 5
        table.getColumnModel()
                .getColumn(5)
                .setCellRenderer(new StatusRenderer());

        // Payment status renderer — column 6
        table.getColumnModel()
                .getColumn(6)
                .setCellRenderer(new PaymentLabelRenderer());
    }

    // ─────────────────────────────────────────
    // STATUS RENDERER
    // ─────────────────────────────────────────
    private static class StatusRenderer
            extends JLabel
            implements TableCellRenderer {
        public StatusRenderer() {
            setOpaque(true);
            setHorizontalAlignment(CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value,
                boolean isSelected, boolean hasFocus,
                int row, int col) {
            String status =
                    value != null ? value.toString() : "";
            setText(status);
            setFont(UIConstants.FONT_SMALL);
            setBorder(BorderFactory.createEmptyBorder(
                    4, 8, 4, 8));
            if (isSelected) {
                setBackground(UIConstants.PRIMARY_LIGHT);
                setForeground(UIConstants.TEXT_PRIMARY);
                return this;
            }
            switch (status) {
                case "Delivered"  -> {
                    setBackground(new Color(220,252,231));
                    setForeground(new Color(21,128,61)); }
                case "Pending"    -> {
                    setBackground(new Color(254,249,195));
                    setForeground(new Color(161,98,7)); }
                case "Processing" -> {
                    setBackground(new Color(219,234,254));
                    setForeground(new Color(29,78,216)); }
                case "Shipped"    -> {
                    setBackground(new Color(237,233,254));
                    setForeground(new Color(109,40,217)); }
                case "Cancelled"  -> {
                    setBackground(new Color(254,226,226));
                    setForeground(new Color(185,28,28)); }
                default           -> {
                    setBackground(row % 2 == 0
                            ? Color.WHITE
                            : UIConstants.TABLE_ROW_ALT);
                    setForeground(
                            UIConstants.TEXT_PRIMARY); }
            }
            return this;
        }
    }

    // Add after StatusRenderer class:
    private static class PaymentLabelRenderer
            extends JLabel
            implements TableCellRenderer {

        public PaymentLabelRenderer() {
            setOpaque(true);
            setHorizontalAlignment(CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value,
                boolean isSelected, boolean hasFocus,
                int row, int col) {

            String status =
                    value != null ? value.toString() : "";
            setFont(UIConstants.FONT_SMALL);
            setBorder(BorderFactory.createEmptyBorder(
                    4, 6, 4, 6));

            if (isSelected) {
                setBackground(UIConstants.PRIMARY_LIGHT);
                setForeground(UIConstants.TEXT_PRIMARY);
                setText(status);
                return this;
            }

            switch (status) {
                case "Paid" -> {
                    setText("✔ Paid");
                    setBackground(
                            new Color(220, 252, 231));
                    setForeground(
                            new Color(21, 128, 61)); }
                case "Pending" -> {
                    setText("⏳ Pending");
                    setBackground(
                            new Color(254, 249, 195));
                    setForeground(
                            new Color(161, 98, 7)); }
                case "Failed" -> {
                    setText("✘ Failed");
                    setBackground(
                            new Color(254, 226, 226));
                    setForeground(
                            new Color(185, 28, 28)); }
                case "Refunded" -> {
                    setText("↩ Refunded");
                    setBackground(
                            new Color(237, 233, 254));
                    setForeground(
                            new Color(109, 40, 217)); }
                default -> {
                    setText("—");
                    setBackground(row % 2 == 0
                            ? Color.WHITE
                            : UIConstants.TABLE_ROW_ALT);
                    setForeground(
                            UIConstants.TEXT_SECONDARY); }
            }
            return this;
        }
    }


    // ─────────────────────────────────────────
    // CART PICKER ITEM WRAPPER
    // ─────────────────────────────────────────
    private static class CartPickerItem {
        final Cart cart;
        final User owner;

        CartPickerItem(Cart cart, User owner) {
            this.cart  = cart;
            this.owner = owner;
        }

        @Override
        public String toString() {
            String ownerName = owner != null
                    ? owner.getName() : "Unknown";
            int itemCount = cart.getItems() != null
                    ? cart.getItems().size() : 0;
            return ownerName
                    + "  —  "
                    + itemCount + " item(s)"
                    + "  —  $"
                    + String.format("%.2f",
                    cart.getTotalAmount());
        }
    }
}