package com.shop.ui;

import com.shop.model.User;
import com.shop.service.UserService;
import com.shop.util.UIConstants;
import com.shop.util.UIUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.List;
import com.shop.ui.dialogs.UserDialog;
public class UserPanel extends JPanel {

    private final UserService        userService = new UserService();
    private final DefaultTableModel  tableModel;
    private final JTable             table;
    private       List<User>         currentUsers;

    // Search field reference to read value
    private JTextField searchField;

    public UserPanel() {
        setBackground(UIConstants.CONTENT_BG);
        setLayout(new BorderLayout(0, 0));

        // Build table model
        tableModel = UIUtils.createTableModel(new String[]{
                "#", "Name", "Email", "Phone", "Role",
                "City", "Created At"
        });

        table = new JTable(tableModel);
        UIUtils.styleTable(table);
        configureColumns();

        build();
        loadData();
    }

    // ─────────────────────────────────────────
    // BUILD LAYOUT
    // ─────────────────────────────────────────
    private void build() {

        // ── Top bar ───────────────────────────
        add(buildTopBar(), BorderLayout.NORTH);

        // ── Center: table card ────────────────
        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(UIConstants.CONTENT_BG);
        center.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 24));

        UIUtils.RoundedPanel card =
                new UIUtils.RoundedPanel(UIConstants.CARD_RADIUS, Color.WHITE);
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                new UIUtils.RoundedBorder(UIConstants.CARD_RADIUS,
                        UIConstants.CARD_BORDER),
                BorderFactory.createEmptyBorder(0, 0, 0, 0)));

        card.add(UIUtils.scrollPane(table), BorderLayout.CENTER);
        center.add(card, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        // ── Bottom toolbar ────────────────────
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
                BorderFactory.createEmptyBorder(0, 28, 0, 20)
        ));

        // Left: title
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);
        JLabel title = UIUtils.createLabel(
                "👤  User Management",
                UIConstants.FONT_TITLE, UIConstants.TEXT_PRIMARY);
        left.add(title);
        bar.add(left, BorderLayout.WEST);

        // Right: search + refresh
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);

        searchField = UIUtils.createSearchField("Search by name...");
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                performSearch();
            }
        });

        JButton btnRefresh = UIUtils.defaultButton("⟳  Refresh");
        btnRefresh.addActionListener(e -> {
            searchField.setText("Search by name...");
            searchField.setForeground(UIConstants.TEXT_SECONDARY);
            loadData();
        });

        right.add(searchField);
        right.add(btnRefresh);
        bar.add(right, BorderLayout.EAST);
        return bar;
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
                BorderFactory.createEmptyBorder(0, 24, 0, 24)
        ));

        // Left: record count label
        JLabel lblCount = UIUtils.createLabel(
                "0 users", UIConstants.FONT_SMALL, UIConstants.TEXT_SECONDARY);

        // Right: CRUD buttons
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);

        JButton btnAdd    = UIUtils.primaryButton("➕  Add User");
        JButton btnEdit   = UIUtils.defaultButton("✏️  Edit");
        JButton btnDelete = UIUtils.dangerButton("🗑  Delete");
        JButton btnView   = UIUtils.defaultButton("👁  View");

        btnAdd.setPreferredSize(new Dimension(120, 34));
        btnEdit.setPreferredSize(new Dimension(100, 34));

        // Add
        btnAdd.addActionListener(e -> {
            UserDialog dlg = new UserDialog(
                    (Frame) SwingUtilities.getWindowAncestor(this), null);
            dlg.setVisible(true);
            if (dlg.isSaved()) loadData();
        });

        // Edit
        btnEdit.addActionListener(e -> {
            User selected = getSelectedUser();
            if (selected == null) {
                UIUtils.showError(this, "Please select a user to edit.");
                return;
            }
            UserDialog dlg = new UserDialog(
                    (Frame) SwingUtilities.getWindowAncestor(this), selected);
            dlg.setVisible(true);
            if (dlg.isSaved()) loadData();
        });

        // Delete
        btnDelete.addActionListener(e -> {
            User selected = getSelectedUser();
            if (selected == null) {
                UIUtils.showError(this, "Please select a user to delete.");
                return;
            }
            if (UIUtils.confirm(this,
                    "Delete user \"" + selected.getName() + "\"?\n" +
                            "This action cannot be undone.")) {
                try {
                    userService.deleteUser(selected.getId().toHexString());
                    UIUtils.showSuccess(this, "User deleted successfully.");
                    loadData();
                } catch (Exception ex) {
                    UIUtils.showError(this, ex.getMessage());
                }
            }
        });

        // View detail
        btnView.addActionListener(e -> {
            User selected = getSelectedUser();
            if (selected == null) {
                UIUtils.showError(this, "Please select a user to view.");
                return;
            }
            showUserDetail(selected);
        });

        right.add(btnView);
        right.add(btnEdit);
        right.add(btnDelete);
        right.add(btnAdd);
        bar.add(lblCount, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);

        // Update count dynamically
        tableModel.addTableModelListener(ev ->
                lblCount.setText(tableModel.getRowCount() + " user(s)"));

        return bar;
    }

    // ─────────────────────────────────────────
    // LOAD ALL DATA
    // ─────────────────────────────────────────
    public void loadData() {
        SwingWorker<List<User>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<User> doInBackground() {
                return userService.getAllUsers();
            }

            @Override
            protected void done() {
                try {
                    currentUsers = get();
                    populateTable(currentUsers);
                } catch (Exception e) {
                    UIUtils.showError(UserPanel.this,
                            "Failed to load users: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    // ─────────────────────────────────────────
    // SEARCH
    // ─────────────────────────────────────────
    private void performSearch() {
        String kw = searchField.getText().trim();
        if (kw.isEmpty() || kw.equals("Search by name...")) {
            populateTable(currentUsers);
            return;
        }
        SwingWorker<List<User>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<User> doInBackground() {
                return userService.searchUsers(kw);
            }

            @Override
            protected void done() {
                try {
                    populateTable(get());
                } catch (Exception e) {
                    UIUtils.showError(UserPanel.this, e.getMessage());
                }
            }
        };
        worker.execute();
    }

    // ─────────────────────────────────────────
    // POPULATE TABLE
    // ─────────────────────────────────────────
    private void populateTable(List<User> users) {
        tableModel.setRowCount(0);
        if (users == null) return;
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy");
        int i = 1;
        for (User u : users) {
            tableModel.addRow(new Object[]{
                    i++,
                    u.getName(),
                    u.getEmail(),
                    u.getPhone(),
                    u.getRole(),
                    u.getAddress() != null ? u.getAddress().getCity() : "—",
                    u.getCreatedAt() != null ? sdf.format(u.getCreatedAt()) : "—"
            });
        }
    }

    // ─────────────────────────────────────────
    // GET SELECTED USER
    // ─────────────────────────────────────────
    private User getSelectedUser() {
        int row = table.getSelectedRow();
        if (row < 0 || currentUsers == null) return null;
        int modelRow = table.convertRowIndexToModel(row);
        if (modelRow >= currentUsers.size()) return null;
        return currentUsers.get(modelRow);
    }

    // ─────────────────────────────────────────
    // VIEW USER DETAIL DIALOG
    // ─────────────────────────────────────────
    private void showUserDetail(User u) {
        JDialog dlg = new JDialog(
                (Frame) SwingUtilities.getWindowAncestor(this),
                "User Details", true);
        dlg.setSize(420, 420);
        dlg.setLocationRelativeTo(this);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIConstants.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        JLabel hTitle = new JLabel("👤  " + u.getName());
        hTitle.setFont(UIConstants.FONT_SUBTITLE);
        hTitle.setForeground(Color.WHITE);
        header.add(hTitle);
        root.add(header, BorderLayout.NORTH);

        // Detail rows
        JPanel body = new JPanel();
        body.setBackground(Color.WHITE);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm");

        addDetailRow(body, "ID",         u.getId().toHexString());
        addDetailRow(body, "Name",       u.getName());
        addDetailRow(body, "Email",      u.getEmail());
        addDetailRow(body, "Phone",      u.getPhone());
        addDetailRow(body, "Role",       u.getRole().toUpperCase());
        addDetailRow(body, "City",
                u.getAddress() != null ? u.getAddress().getCity()    : "—");
        addDetailRow(body, "Street",
                u.getAddress() != null ? u.getAddress().getStreet()  : "—");
        addDetailRow(body, "Zip Code",
                u.getAddress() != null ? u.getAddress().getZipCode() : "—");
        addDetailRow(body, "Created At",
                u.getCreatedAt() != null ? sdf.format(u.getCreatedAt()) : "—");

        root.add(new JScrollPane(body), BorderLayout.CENTER);

        // Close button
        JPanel btnP = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 10));
        btnP.setBackground(Color.WHITE);
        btnP.setBorder(BorderFactory.createMatteBorder(
                1, 0, 0, 0, UIConstants.DIVIDER));
        JButton close = UIUtils.primaryButton("Close");
        close.addActionListener(e -> dlg.dispose());
        btnP.add(close);
        root.add(btnP, BorderLayout.SOUTH);

        dlg.setContentPane(root);
        dlg.setVisible(true);
    }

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

        row.add(lbl, BorderLayout.WEST);
        row.add(val, BorderLayout.CENTER);
        parent.add(row);

        // Thin divider
        JSeparator sep = new JSeparator();
        sep.setForeground(UIConstants.DIVIDER);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        parent.add(sep);
    }

    // ─────────────────────────────────────────
    // COLUMN WIDTHS & RENDERERS
    // ─────────────────────────────────────────
    private void configureColumns() {
        int[] widths = {40, 160, 200, 120, 90, 120, 120};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i)
                    .setPreferredWidth(widths[i]);
        }

        // Role column — coloured badge
        table.getColumnModel().getColumn(4)
                .setCellRenderer(new RoleBadgeRenderer());
    }

    // ─────────────────────────────────────────
    // ROLE BADGE RENDERER
    // ─────────────────────────────────────────
    private static class RoleBadgeRenderer
            extends JLabel implements TableCellRenderer {

        public RoleBadgeRenderer() {
            setOpaque(true);
            setHorizontalAlignment(CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int col) {

            String role = value != null ? value.toString() : "";
            setText(role.toUpperCase());
            setFont(new Font("Segoe UI", Font.BOLD, 10));
            setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

            if (isSelected) {
                setBackground(UIConstants.PRIMARY_LIGHT);
                setForeground(UIConstants.TEXT_PRIMARY);
                return this;
            }

            if ("admin".equalsIgnoreCase(role)) {
                setBackground(new Color(239, 68, 68, 40));
                setForeground(new Color(185, 28, 28));
            } else {
                setBackground(new Color(34, 197, 94, 40));
                setForeground(new Color(21, 128, 61));
            }
            return this;
        }
    }
}