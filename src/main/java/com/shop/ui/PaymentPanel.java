package com.shop.ui;

import com.shop.model.Payment;
import com.shop.service.PaymentService;
import com.shop.ui.dialogs.PaymentDialog;
import com.shop.util.UIConstants;
import com.shop.util.UIUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;

public class PaymentPanel extends JPanel {

    private final PaymentService    paymentService =
            new PaymentService();
    private final DefaultTableModel tableModel;
    private final JTable            table;
    private       List<Payment>     currentPayments;

    // Filter combo
    private JComboBox<String> cbFilter;

    public PaymentPanel() {
        setBackground(UIConstants.CONTENT_BG);
        setLayout(new BorderLayout());

        tableModel = UIUtils.createTableModel(
                new String[]{
                        "#", "Order ID", "Customer Amount",
                        "Method", "Status", "Date"
                });
        table = new JTable(tableModel);
        UIUtils.styleTable(table);
        configureColumns();

        build();
        loadData("All");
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
    // TOP BAR — with filter dropdown
    // ─────────────────────────────────────────
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Color.WHITE);
        bar.setPreferredSize(
                new Dimension(0, UIConstants.TOPBAR_HEIGHT));
        bar.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(
                                0, 0, 1, 0, UIConstants.DIVIDER),
                        BorderFactory.createEmptyBorder(
                                0, 28, 0, 20)));

        JLabel title = UIUtils.createLabel(
                "💳  Payment Management",
                UIConstants.FONT_TITLE,
                UIConstants.TEXT_PRIMARY);
        bar.add(title, BorderLayout.WEST);

        // Right side: filter + refresh
        JPanel right = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);

        // Filter label
        JLabel filterLbl = UIUtils.createLabel(
                "Filter:",
                UIConstants.FONT_BOLD,
                UIConstants.TEXT_SECONDARY);

        // Filter dropdown
        cbFilter = new JComboBox<>(new String[]{
                "All",
                Payment.STATUS_PENDING,
                Payment.STATUS_PAID,
                Payment.STATUS_FAILED,
                Payment.STATUS_REFUNDED
        });
        cbFilter.setFont(UIConstants.FONT_BODY);
        cbFilter.setBackground(Color.WHITE);
        cbFilter.setPreferredSize(
                new Dimension(130, 34));
        cbFilter.addActionListener(e -> {
            String sel =
                    (String) cbFilter.getSelectedItem();
            loadData(sel != null ? sel : "All");
        });

        JButton btnRefresh =
                UIUtils.defaultButton("⟳  Refresh");
        btnRefresh.addActionListener(e -> {
            cbFilter.setSelectedIndex(0);
            loadData("All");
        });

        right.add(filterLbl);
        right.add(cbFilter);
        right.add(btnRefresh);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    // ─────────────────────────────────────────
    // CENTER
    // ─────────────────────────────────────────
    private JPanel buildCenter() {
        JPanel center = new JPanel(
                new BorderLayout());
        center.setBackground(UIConstants.CONTENT_BG);
        center.setBorder(
                BorderFactory.createEmptyBorder(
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
    // BOTTOM BAR — no Add button
    // ─────────────────────────────────────────
    private JPanel buildBottomBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Color.WHITE);
        bar.setPreferredSize(new Dimension(0, 60));
        bar.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(
                                1, 0, 0, 0, UIConstants.DIVIDER),
                        BorderFactory.createEmptyBorder(
                                0, 24, 0, 24)));

        JLabel lblCount = UIUtils.createLabel(
                "0 payments",
                UIConstants.FONT_SMALL,
                UIConstants.TEXT_SECONDARY);
        tableModel.addTableModelListener(e ->
                lblCount.setText(
                        tableModel.getRowCount()
                                + " payment(s)"));

        JPanel right = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);

        // No Add button — payments added from
        // OrderPanel only
        JButton btnUpdate = UIUtils.createButton(
                "🔄  Update Status",
                UIConstants.STAT_TEAL, Color.WHITE);
        JButton btnView =
                UIUtils.defaultButton("👁  View");
        JButton btnDelete =
                UIUtils.dangerButton("🗑  Delete");

        btnUpdate.setPreferredSize(
                new Dimension(145, 34));

        // Update status
        btnUpdate.addActionListener(e -> {
            Payment sel = getSelected();
            if (sel == null) {
                UIUtils.showError(this,
                        "Please select a payment "
                                + "to update.");
                return;
            }
            showUpdateStatus(sel);
        });

        // View
        btnView.addActionListener(e -> {
            Payment sel = getSelected();
            if (sel == null) {
                UIUtils.showError(this,
                        "Please select a payment "
                                + "to view.");
                return;
            }
            showDetail(sel);
        });

        // Delete
        btnDelete.addActionListener(e -> {
            Payment sel = getSelected();
            if (sel == null) {
                UIUtils.showError(this,
                        "Please select a payment "
                                + "to delete.");
                return;
            }
            if (UIUtils.confirm(this,
                    "Delete this payment record?\n"
                            + "This cannot be undone.")) {
                try {
                    paymentService.deletePayment(
                            sel.getId().toHexString());
                    UIUtils.showSuccess(this,
                            "Payment deleted.");
                    String f = (String)
                            cbFilter.getSelectedItem();
                    loadData(f != null ? f : "All");
                } catch (Exception ex) {
                    UIUtils.showError(this,
                            ex.getMessage());
                }
            }
        });

        right.add(btnView);
        right.add(btnUpdate);
        right.add(btnDelete);
        bar.add(lblCount, BorderLayout.WEST);
        bar.add(right,    BorderLayout.EAST);
        return bar;
    }

    // ─────────────────────────────────────────
    // LOAD DATA — filtered by status
    // ─────────────────────────────────────────
    public void loadData(String statusFilter) {
        SwingWorker<List<Payment>, Void> w =
                new SwingWorker<>() {
                    @Override
                    protected List<Payment>
                    doInBackground() {
                        if ("All".equals(statusFilter)) {
                            return paymentService
                                    .getAllPayments();
                        }
                        return paymentService
                                .getPaymentsByStatus(
                                        statusFilter);
                    }

                    @Override
                    protected void done() {
                        try {
                            currentPayments = get();
                            populateTable(currentPayments);
                        } catch (Exception e) {
                            UIUtils.showError(
                                    PaymentPanel.this,
                                    "Failed to load: "
                                            + e.getMessage());
                        }
                    }
                };
        w.execute();
    }

    // ─────────────────────────────────────────
    // POPULATE TABLE
    // ─────────────────────────────────────────
    private void populateTable(List<Payment> payments) {
        tableModel.setRowCount(0);
        if (payments == null) return;
        SimpleDateFormat sdf =
                new SimpleDateFormat("MMM dd, yyyy");
        int i = 1;
        for (Payment p : payments) {
            tableModel.addRow(new Object[]{
                    i++,
                    p.getOrderId() != null
                            ? p.getOrderId()
                            .toHexString()
                            .substring(0, 12) + "..."
                            : "—",
                    String.format("$%.2f", p.getAmount()),
                    p.getPaymentMethod(),
                    p.getPaymentStatus(),
                    p.getTransactionDate() != null
                            ? sdf.format(
                            p.getTransactionDate()) : "—"
            });
        }
    }

    // ─────────────────────────────────────────
    // GET SELECTED
    // ─────────────────────────────────────────
    private Payment getSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || currentPayments == null)
            return null;
        int modelRow =
                table.convertRowIndexToModel(row);
        if (modelRow >= currentPayments.size())
            return null;
        return currentPayments.get(modelRow);
    }

    // ─────────────────────────────────────────
    // UPDATE STATUS DIALOG
    // ─────────────────────────────────────────
    private void showUpdateStatus(Payment payment) {
        JComboBox<String> cbStatus =
                new JComboBox<>(
                        PaymentService.VALID_STATUSES);
        cbStatus.setSelectedItem(
                payment.getPaymentStatus());
        cbStatus.setFont(UIConstants.FONT_BODY);

        // Show impact note
        JLabel impact = UIUtils.createLabel(
                "Note: Refunded → Order Cancelled  |  "
                        + "Failed → Order Pending",
                UIConstants.FONT_SMALL,
                UIConstants.TEXT_SECONDARY);

        JPanel panel = new JPanel(
                new BorderLayout(8, 8));
        panel.setBackground(Color.WHITE);
        panel.add(
                new JLabel("Select new payment status:"),
                BorderLayout.NORTH);
        panel.add(cbStatus,  BorderLayout.CENTER);
        panel.add(impact,    BorderLayout.SOUTH);

        int res = JOptionPane.showConfirmDialog(
                this, panel,
                "Update Payment Status",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (res == JOptionPane.OK_OPTION) {
            String newStatus =
                    (String) cbStatus.getSelectedItem();
            try {
                paymentService.updatePaymentStatus(
                        payment.getId().toHexString(),
                        newStatus);
                UIUtils.showSuccess(this,
                        "Payment status updated to: "
                                + newStatus
                                + "\nLinked order updated "
                                + "automatically.");
                String f = (String)
                        cbFilter.getSelectedItem();
                loadData(f != null ? f : "All");
            } catch (Exception ex) {
                UIUtils.showError(this,
                        ex.getMessage());
            }
        }
    }

    // ─────────────────────────────────────────
    // DETAIL DIALOG
    // ─────────────────────────────────────────
    private void showDetail(Payment p) {
        JDialog dlg = new JDialog(
                (Frame) SwingUtilities
                        .getWindowAncestor(this),
                "Payment Details", true);
        dlg.setSize(420, 320);
        dlg.setLocationRelativeTo(this);

        JPanel root = new JPanel(
                new BorderLayout());
        root.setBackground(Color.WHITE);

        JPanel header =
                new JPanel(new BorderLayout());
        header.setBackground(UIConstants.STAT_PINK);
        header.setBorder(
                BorderFactory.createEmptyBorder(
                        14, 20, 14, 20));
        JLabel hLbl = new JLabel(
                "💳  Payment Details");
        hLbl.setFont(UIConstants.FONT_SUBTITLE);
        hLbl.setForeground(Color.WHITE);
        header.add(hLbl, BorderLayout.WEST);
        root.add(header, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setBackground(Color.WHITE);
        body.setLayout(
                new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(
                BorderFactory.createEmptyBorder(
                        20, 24, 20, 24));

        SimpleDateFormat sdf =
                new SimpleDateFormat(
                        "MMM dd, yyyy HH:mm");

        addDetailRow(body, "ID",
                p.getId().toHexString());
        addDetailRow(body, "Order ID",
                p.getOrderId() != null
                        ? p.getOrderId().toHexString()
                        : "—");
        addDetailRow(body, "Amount",
                String.format("$%.2f", p.getAmount()));
        addDetailRow(body, "Method",
                p.getPaymentMethod());
        addDetailRow(body, "Status",
                p.getPaymentStatus());
        addDetailRow(body, "Date",
                p.getTransactionDate() != null
                        ? sdf.format(p.getTransactionDate())
                        : "—");

        root.add(body, BorderLayout.CENTER);

        JPanel btnP = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 16, 10));
        btnP.setBackground(Color.WHITE);
        btnP.setBorder(
                BorderFactory.createMatteBorder(
                        1, 0, 0, 0, UIConstants.DIVIDER));
        JButton close = UIUtils.createButton(
                "Close",
                UIConstants.STAT_PINK, Color.WHITE);
        close.addActionListener(e -> dlg.dispose());
        btnP.add(close);
        root.add(btnP, BorderLayout.SOUTH);

        dlg.setContentPane(root);
        dlg.setVisible(true);
    }

    private void addDetailRow(JPanel parent,
                              String label,
                              String value) {
        JPanel row = new JPanel(
                new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 34));
        row.setBorder(
                BorderFactory.createEmptyBorder(
                        4, 0, 4, 0));
        JLabel lbl = UIUtils.createLabel(
                label + ":",
                UIConstants.FONT_BOLD,
                UIConstants.TEXT_SECONDARY);
        lbl.setPreferredSize(new Dimension(90, 26));
        JLabel val = UIUtils.createLabel(
                value,
                UIConstants.FONT_BODY,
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

    private void configureColumns() {
        int[] widths = {40, 150, 110, 140, 110, 130};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(widths[i]);
        }
        table.getColumnModel()
                .getColumn(4)
                .setCellRenderer(
                        new PaymentStatusRenderer());
    }

    // ─────────────────────────────────────────
    // PAYMENT STATUS RENDERER
    // ─────────────────────────────────────────
    private static class PaymentStatusRenderer
            extends JLabel
            implements TableCellRenderer {
        public PaymentStatusRenderer() {
            setOpaque(true);
            setHorizontalAlignment(CENTER);
        }

        @Override
        public Component
        getTableCellRendererComponent(
                JTable table, Object value,
                boolean isSelected,
                boolean hasFocus,
                int row, int col) {
            String status =
                    value != null
                            ? value.toString() : "";
            setText(status);
            setFont(UIConstants.FONT_SMALL);
            setBorder(
                    BorderFactory.createEmptyBorder(
                            4, 8, 4, 8));
            if (isSelected) {
                setBackground(
                        UIConstants.PRIMARY_LIGHT);
                setForeground(
                        UIConstants.TEXT_PRIMARY);
                return this;
            }
            switch (status) {
                case "Paid" -> {
                    setBackground(
                            new Color(220, 252, 231));
                    setForeground(
                            new Color(21, 128, 61)); }
                case "Pending" -> {
                    setBackground(
                            new Color(254, 249, 195));
                    setForeground(
                            new Color(161, 98, 7)); }
                case "Failed" -> {
                    setBackground(
                            new Color(254, 226, 226));
                    setForeground(
                            new Color(185, 28, 28)); }
                case "Refunded" -> {
                    setBackground(
                            new Color(237, 233, 254));
                    setForeground(
                            new Color(109, 40, 217)); }
                default -> {
                    setBackground(row % 2 == 0
                            ? Color.WHITE
                            : UIConstants.TABLE_ROW_ALT);
                    setForeground(
                            UIConstants.TEXT_PRIMARY); }
            }
            return this;
        }
    }
}