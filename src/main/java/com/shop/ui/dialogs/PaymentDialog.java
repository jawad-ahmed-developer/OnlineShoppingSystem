package com.shop.ui.dialogs;

import com.shop.model.Order;
import com.shop.model.Payment;
import com.shop.service.OrderService;
import com.shop.service.PaymentService;
import com.shop.util.UIConstants;
import com.shop.util.UIUtils;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class PaymentDialog extends JDialog {

    private final PaymentService paymentService = new PaymentService();
    private final OrderService   orderService   = new OrderService();
    private final Payment        existingPayment;
    private       boolean        saved          = false;

    private JComboBox<OrderItem>  cbOrder;
    private JTextField            tfAmount;
    private JComboBox<String>     cbMethod;
    private JComboBox<String>     cbStatus;

    public PaymentDialog(Frame parent, Payment payment) {
        super(parent,
                payment == null ? "Add Payment" : "Edit Payment Status",
                true);
        this.existingPayment = payment;
        buildUI();
        if (payment == null) loadOrders();
        else                 populateFields(payment);
        pack();
        setMinimumSize(new Dimension(440, 0));
        setLocationRelativeTo(parent);
    }

    // ─────────────────────────────────────────
    // BUILD UI
    // ─────────────────────────────────────────
    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIConstants.STAT_PINK);
        header.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        JLabel title = new JLabel(existingPayment == null
                ? "💳  Add New Payment" : "🔄  Update Payment Status");
        title.setFont(UIConstants.FONT_SUBTITLE);
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        root.add(header, BorderLayout.NORTH);

        // Form
        JPanel form = new JPanel();
        form.setBackground(Color.WHITE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(24, 24, 12, 24));

        cbOrder = new JComboBox<>();
        cbOrder.setFont(UIConstants.FONT_BODY);
        cbOrder.setBackground(Color.WHITE);
        cbOrder.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        tfAmount = styledField();

        cbMethod = new JComboBox<>(PaymentService.VALID_METHODS);
        cbMethod.setFont(UIConstants.FONT_BODY);
        cbMethod.setBackground(Color.WHITE);
        cbMethod.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        cbStatus = new JComboBox<>(PaymentService.VALID_STATUSES);
        cbStatus.setFont(UIConstants.FONT_BODY);
        cbStatus.setBackground(Color.WHITE);
        cbStatus.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        if (existingPayment == null) {
            // ADD mode — all fields
            form.add(formRow("Order *",          cbOrder));
            form.add(Box.createVerticalStrut(12));
            form.add(formRow("Amount ($) *",     tfAmount));
            form.add(Box.createVerticalStrut(12));
            form.add(formRow("Method *",         cbMethod));
            form.add(Box.createVerticalStrut(12));
            form.add(formRow("Status *",         cbStatus));
        } else {
            // EDIT mode — status only
            JLabel orderInfo = UIUtils.createLabel(
                    "Order: " + existingPayment.getOrderId().toHexString()
                            .substring(0, 12) + "...",
                    UIConstants.FONT_BODY, UIConstants.TEXT_SECONDARY);
            orderInfo.setAlignmentX(Component.LEFT_ALIGNMENT);
            form.add(orderInfo);
            form.add(Box.createVerticalStrut(12));
            JLabel amtInfo = UIUtils.createLabel(
                    "Amount: $" + String.format("%.2f",
                            existingPayment.getAmount()),
                    UIConstants.FONT_BODY, UIConstants.TEXT_SECONDARY);
            amtInfo.setAlignmentX(Component.LEFT_ALIGNMENT);
            form.add(amtInfo);
            form.add(Box.createVerticalStrut(16));
            form.add(formRow("New Status *", cbStatus));
        }

        form.add(Box.createVerticalStrut(8));
        root.add(form, BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 12, 12));
        btnPanel.setBackground(Color.WHITE);
        btnPanel.setBorder(BorderFactory.createMatteBorder(
                1, 0, 0, 0, UIConstants.DIVIDER));

        JButton btnCancel = UIUtils.defaultButton("Cancel");
        JButton btnSave   = UIUtils.createButton(
                existingPayment == null ? "Add Payment" : "Update Status",
                UIConstants.STAT_PINK, Color.WHITE);
        btnSave.setPreferredSize(new Dimension(130, 34));

        btnCancel.addActionListener(e -> dispose());
        btnSave.addActionListener(e -> onSave());

        btnPanel.add(btnCancel);
        btnPanel.add(btnSave);
        root.add(btnPanel, BorderLayout.SOUTH);

        setContentPane(root);
    }

    // ─────────────────────────────────────────
    // LOAD ORDERS INTO COMBO
    // ─────────────────────────────────────────
    private void loadOrders() {
        SwingWorker<List<Order>, Void> w = new SwingWorker<>() {
            @Override protected List<Order> doInBackground() {
                return orderService.getAllOrders();
            }
            @Override protected void done() {
                try {
                    cbOrder.removeAllItems();
                    for (Order o : get()) cbOrder.addItem(new OrderItem(o));
                    // Auto-fill amount from selected order
                    cbOrder.addActionListener(ev -> {
                        OrderItem oi = (OrderItem) cbOrder.getSelectedItem();
                        if (oi != null) {
                            tfAmount.setText(
                                    String.format("%.2f", oi.order.getTotalAmount()));
                        }
                    });
                    if (cbOrder.getItemCount() > 0) {
                        cbOrder.setSelectedIndex(0);
                    }
                } catch (Exception ignored) {}
            }
        };
        w.execute();
    }

    // ─────────────────────────────────────────
    // POPULATE FOR EDIT
    // ─────────────────────────────────────────
    private void populateFields(Payment p) {
        cbStatus.setSelectedItem(p.getPaymentStatus());
    }

    // ─────────────────────────────────────────
    // SAVE
    // ─────────────────────────────────────────
    private void onSave() {
        try {
            if (existingPayment == null) {
                // ADD
                OrderItem oi = (OrderItem) cbOrder.getSelectedItem();
                if (oi == null) {
                    UIUtils.showError(this, "Please select an order.");
                    return;
                }
                double amount;
                try {
                    amount = Double.parseDouble(tfAmount.getText().trim());
                    if (amount <= 0) throw new NumberFormatException();
                } catch (NumberFormatException e) {
                    UIUtils.showError(this, "Amount must be a positive number.");
                    return;
                }
                String method = (String) cbMethod.getSelectedItem();
                String status = (String) cbStatus.getSelectedItem();

                paymentService.addPayment(
                        oi.order.getId().toHexString(),
                        amount, method, status);
                UIUtils.showSuccess(this, "Payment added successfully!");

            } else {
                // UPDATE STATUS
                String status = (String) cbStatus.getSelectedItem();
                paymentService.updatePaymentStatus(
                        existingPayment.getId().toHexString(), status);
                UIUtils.showSuccess(this, "Payment status updated!");
            }
            saved = true;
            dispose();
        } catch (IllegalArgumentException ex) {
            UIUtils.showError(this, ex.getMessage());
        } catch (Exception ex) {
            UIUtils.showError(this, "Unexpected error: " + ex.getMessage());
        }
    }

    // ─────────────────────────────────────────
    // HELPERS
    // ─────────────────────────────────────────
    private JTextField styledField() {
        JTextField tf = new JTextField(15);
        tf.setFont(UIConstants.FONT_BODY);
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        tf.setBorder(BorderFactory.createCompoundBorder(
                new UIUtils.RoundedBorder(6, UIConstants.CARD_BORDER),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));
        return tf;
    }

    private JPanel formRow(String labelText, JComponent input) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        JLabel label = UIUtils.createLabel(
                labelText, UIConstants.FONT_BOLD, UIConstants.TEXT_PRIMARY);
        label.setPreferredSize(new Dimension(110, 34));
        row.add(label, BorderLayout.WEST);
        row.add(input, BorderLayout.CENTER);
        return row;
    }

    public boolean isSaved() { return saved; }

    private static class OrderItem {
        final Order order;

        OrderItem(Order order) {
            this.order = order;
        }

        @Override
        public String toString() {
            return order.getId().toHexString().substring(0, 10)
                    + "...  $" + String.format("%.2f", order.getTotalAmount())
                    + "  [" + order.getStatus() + "]";
        }
    }
}