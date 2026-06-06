package com.shop.ui.dialogs;

import com.shop.model.Order;
import com.shop.model.Payment;
import java.text.SimpleDateFormat;
import com.shop.model.User;
import com.shop.service.PaymentService;
import com.shop.service.UserService;
import com.shop.util.UIConstants;
import com.shop.util.UIUtils;

import javax.swing.*;
import java.awt.*;

public class AddPaymentDialog extends JDialog {

    private final PaymentService paymentService =
            new PaymentService();
    private final UserService userService =
            new UserService();

    private final Order   order;
    private       boolean saved = false;

    private JComboBox<String> cbMethod;
    private JComboBox<String> cbStatus;
    private JTextField        tfAmount;

    public AddPaymentDialog(Frame parent, Order order) {
        super(parent, "Add Payment for Order", true);
        this.order = order;
        buildUI();
        pack();
        setMinimumSize(new Dimension(460, 0));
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
        header.setBackground(UIConstants.STAT_PINK);
        header.setBorder(
                BorderFactory.createEmptyBorder(
                        16, 20, 16, 20));
        JLabel title = new JLabel(
                "💳  Add Payment");
        title.setFont(UIConstants.FONT_SUBTITLE);
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        root.add(header, BorderLayout.NORTH);

        // ── Order Summary Card ─────────────────
        JPanel summary = buildOrderSummary();
        root.add(summary, BorderLayout.CENTER);

        // ── Form ──────────────────────────────
        JPanel form = buildForm();
        root.add(form, BorderLayout.SOUTH);

        setContentPane(root);
    }

    // ─────────────────────────────────────────
    // ORDER SUMMARY — shows human readable info
    // so user knows exactly which order they are
    // paying for
    // ─────────────────────────────────────────
    private JPanel buildOrderSummary() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(Color.WHITE);
        wrapper.setBorder(
                BorderFactory.createEmptyBorder(
                        16, 24, 0, 24));

        UIUtils.RoundedPanel card =
                new UIUtils.RoundedPanel(8,
                        UIConstants.TABLE_ROW_ALT);
        card.setLayout(
                new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(
                BorderFactory.createEmptyBorder(
                        12, 16, 12, 16));

        // Resolve customer name
        String customerName = "Unknown";
        try {
            User u = userService.getUserById(
                    order.getUserId().toHexString());
            if (u != null) customerName = u.getName();
        } catch (Exception ignored) {}

        // Build product list string
        StringBuilder productList = new StringBuilder();
        if (order.getProducts() != null) {
            for (int i = 0;
                 i < order.getProducts().size(); i++) {
                if (i > 0) productList.append(", ");
                productList.append(
                        order.getProducts()
                                .get(i).getName());
            }
        }

        String orderedAt = order.getOrderedAt() != null
                ? new SimpleDateFormat("MMM dd, yyyy")
                .format(order.getOrderedAt())
                : "—";

        addSummaryRow(card, "Customer",   customerName);
        addSummaryRow(card, "Order Date", orderedAt);
        addSummaryRow(card, "Products",
                productList.toString());
        addSummaryRow(card, "Order Status",
                order.getStatus());
        addSummaryRow(card, "Amount Due",
                String.format("$%.2f",
                        order.getTotalAmount()));

        wrapper.add(card, BorderLayout.CENTER);
        return wrapper;
    }

    private void addSummaryRow(JPanel parent,
                               String label,
                               String value) {
        JPanel row = new JPanel(
                new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 28));
        row.setBorder(
                BorderFactory.createEmptyBorder(
                        2, 0, 2, 0));
        JLabel lbl = UIUtils.createLabel(
                label + ":",
                UIConstants.FONT_BOLD,
                UIConstants.TEXT_SECONDARY);
        lbl.setPreferredSize(new Dimension(100, 24));
        JLabel val = UIUtils.createLabel(
                value,
                UIConstants.FONT_BODY,
                UIConstants.TEXT_PRIMARY);
        val.setToolTipText(value);
        row.add(lbl, BorderLayout.WEST);
        row.add(val, BorderLayout.CENTER);
        parent.add(row);
    }

    // ─────────────────────────────────────────
    // FORM — payment fields
    // ─────────────────────────────────────────
    private JPanel buildForm() {
        JPanel wrapper = new JPanel(
                new BorderLayout());
        wrapper.setBackground(Color.WHITE);

        JPanel form = new JPanel();
        form.setBackground(Color.WHITE);
        form.setLayout(
                new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(
                BorderFactory.createEmptyBorder(
                        16, 24, 8, 24));

        // Amount — pre-filled from order total
        tfAmount = new JTextField(
                String.format("%.2f",
                        order.getTotalAmount()), 15);
        tfAmount.setFont(UIConstants.FONT_BODY);
        tfAmount.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 34));
        tfAmount.setBorder(
                BorderFactory.createCompoundBorder(
                        new UIUtils.RoundedBorder(
                                6, UIConstants.CARD_BORDER),
                        BorderFactory.createEmptyBorder(
                                4, 10, 4, 10)));
        form.add(formRow("Amount ($) *", tfAmount));
        form.add(Box.createVerticalStrut(10));

        // Payment method
        cbMethod = new JComboBox<>(
                PaymentService.VALID_METHODS);
        cbMethod.setFont(UIConstants.FONT_BODY);
        cbMethod.setBackground(Color.WHITE);
        cbMethod.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 34));
        form.add(formRow("Method *", cbMethod));
        form.add(Box.createVerticalStrut(10));

        // Payment status
        cbStatus = new JComboBox<>(
                PaymentService.VALID_STATUSES);
        cbStatus.setFont(UIConstants.FONT_BODY);
        cbStatus.setBackground(Color.WHITE);
        cbStatus.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 34));
        form.add(formRow("Status *", cbStatus));
        form.add(Box.createVerticalStrut(8));

        wrapper.add(form, BorderLayout.CENTER);
        wrapper.add(buildButtonPanel(),
                BorderLayout.SOUTH);
        return wrapper;
    }

    // ─────────────────────────────────────────
    // BUTTON PANEL
    // ─────────────────────────────────────────
    private JPanel buildButtonPanel() {
        JPanel p = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 12, 12));
        p.setBackground(Color.WHITE);
        p.setBorder(
                BorderFactory.createMatteBorder(
                        1, 0, 0, 0, UIConstants.DIVIDER));

        JButton btnCancel =
                UIUtils.defaultButton("Cancel");
        JButton btnSave = UIUtils.createButton(
                "💳  Add Payment",
                UIConstants.STAT_PINK, Color.WHITE);
        btnSave.setPreferredSize(
                new Dimension(140, 34));

        btnCancel.addActionListener(e -> dispose());
        btnSave.addActionListener(e -> onSave());

        p.add(btnCancel);
        p.add(btnSave);
        return p;
    }

    // ─────────────────────────────────────────
    // SAVE
    // ─────────────────────────────────────────
    private void onSave() {
        try {
            double amount;
            try {
                amount = Double.parseDouble(
                        tfAmount.getText().trim());
                if (amount <= 0)
                    throw new NumberFormatException();
            } catch (NumberFormatException e) {
                UIUtils.showError(this,
                        "Amount must be a positive number.");
                return;
            }

            String method =
                    (String) cbMethod.getSelectedItem();
            String status =
                    (String) cbStatus.getSelectedItem();

            paymentService.addPayment(
                    order.getId().toHexString(),
                    amount, method, status);

            UIUtils.showSuccess(this,
                    "✅ Payment added successfully!");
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
    // HELPER
    // ─────────────────────────────────────────
    private JPanel formRow(String labelText,
                           JComponent input) {
        JPanel row = new JPanel(
                new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 40));
        JLabel label = UIUtils.createLabel(
                labelText,
                UIConstants.FONT_BOLD,
                UIConstants.TEXT_PRIMARY);
        label.setPreferredSize(
                new Dimension(110, 34));
        row.add(label, BorderLayout.WEST);
        row.add(input, BorderLayout.CENTER);
        return row;
    }

    public boolean isSaved() { return saved; }
}