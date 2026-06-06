package com.shop.ui;

import com.shop.model.Category;
import com.shop.service.CategoryService;
import com.shop.util.UIConstants;
import com.shop.util.UIUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import com.shop.ui.dialogs.CategoryDialog;

public class CategoryPanel extends JPanel {

    private final CategoryService   categoryService = new CategoryService();
    private final DefaultTableModel tableModel;
    private final JTable            table;
    private       List<Category>    currentCategories;
    private       JTextField        searchField;

    public CategoryPanel() {
        setBackground(UIConstants.CONTENT_BG);
        setLayout(new BorderLayout());

        tableModel = UIUtils.createTableModel(new String[]{
                "#", "Category Name", "Description"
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
                "📂  Category Management",
                UIConstants.FONT_TITLE, UIConstants.TEXT_PRIMARY);
        bar.add(title, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);

        searchField = UIUtils.createSearchField("Search categories...");
        searchField.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { performSearch(); }
        });

        JButton btnRefresh = UIUtils.defaultButton("⟳  Refresh");
        btnRefresh.addActionListener(e -> {
            searchField.setText("Search categories...");
            searchField.setForeground(UIConstants.TEXT_SECONDARY);
            loadData();
        });

        right.add(searchField);
        right.add(btnRefresh);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    // ─────────────────────────────────────────
    // CENTER TABLE CARD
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
                "0 categories", UIConstants.FONT_SMALL, UIConstants.TEXT_SECONDARY);
        tableModel.addTableModelListener(
                e -> lblCount.setText(tableModel.getRowCount() + " categorie(s)"));

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);

        JButton btnAdd    = UIUtils.createButton(
                "➕  Add", UIConstants.STAT_GREEN, Color.WHITE);
        JButton btnEdit   = UIUtils.defaultButton("✏️  Edit");
        JButton btnDelete = UIUtils.dangerButton("🗑  Delete");
        JButton btnView   = UIUtils.defaultButton("👁  View");

        btnAdd.setPreferredSize(new Dimension(110, 34));

        btnAdd.addActionListener(e -> {
            CategoryDialog dlg = new CategoryDialog(
                    (Frame) SwingUtilities.getWindowAncestor(this), null);
            dlg.setVisible(true);
            if (dlg.isSaved()) loadData();
        });

        btnEdit.addActionListener(e -> {
            Category sel = getSelected();
            if (sel == null) {
                UIUtils.showError(this, "Please select a category to edit.");
                return;
            }
            CategoryDialog dlg = new CategoryDialog(
                    (Frame) SwingUtilities.getWindowAncestor(this), sel);
            dlg.setVisible(true);
            if (dlg.isSaved()) loadData();
        });

        btnDelete.addActionListener(e -> {
            Category sel = getSelected();
            if (sel == null) {
                UIUtils.showError(this, "Please select a category to delete.");
                return;
            }
            if (UIUtils.confirm(this,
                    "Delete category \"" + sel.getName() + "\"?\n" +
                            "Products linked to this category will lose their reference.")) {
                try {
                    categoryService.deleteCategory(sel.getId().toHexString());
                    UIUtils.showSuccess(this, "Category deleted.");
                    loadData();
                } catch (Exception ex) {
                    UIUtils.showError(this, ex.getMessage());
                }
            }
        });

        btnView.addActionListener(e -> {
            Category sel = getSelected();
            if (sel == null) {
                UIUtils.showError(this, "Please select a category to view.");
                return;
            }
            showDetail(sel);
        });

        right.add(btnView);
        right.add(btnEdit);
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
        SwingWorker<List<Category>, Void> w = new SwingWorker<>() {
            @Override protected List<Category> doInBackground() {
                return categoryService.getAllCategories();
            }
            @Override protected void done() {
                try {
                    currentCategories = get();
                    populateTable(currentCategories);
                } catch (Exception e) {
                    UIUtils.showError(CategoryPanel.this,
                            "Failed to load: " + e.getMessage());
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
        if (kw.isEmpty() || kw.equals("Search categories...")) {
            populateTable(currentCategories);
            return;
        }
        SwingWorker<List<Category>, Void> w = new SwingWorker<>() {
            @Override protected List<Category> doInBackground() {
                return categoryService.searchCategories(kw);
            }
            @Override protected void done() {
                try { populateTable(get()); }
                catch (Exception e) { UIUtils.showError(CategoryPanel.this, e.getMessage()); }
            }
        };
        w.execute();
    }

    // ─────────────────────────────────────────
    // POPULATE TABLE
    // ─────────────────────────────────────────
    private void populateTable(List<Category> list) {
        tableModel.setRowCount(0);
        if (list == null) return;
        int i = 1;
        for (Category c : list) {
            tableModel.addRow(new Object[]{
                    i++,
                    c.getName(),
                    c.getDescription()
            });
        }
    }

    // ─────────────────────────────────────────
    // GET SELECTED
    // ─────────────────────────────────────────
    private Category getSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || currentCategories == null) return null;
        int modelRow = table.convertRowIndexToModel(row);
        if (modelRow >= currentCategories.size()) return null;
        return currentCategories.get(modelRow);
    }

    // ─────────────────────────────────────────
    // DETAIL DIALOG
    // ─────────────────────────────────────────
    private void showDetail(Category c) {
        JDialog dlg = new JDialog(
                (Frame) SwingUtilities.getWindowAncestor(this),
                "Category Details", true);
        dlg.setSize(400, 260);
        dlg.setLocationRelativeTo(this);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIConstants.STAT_GREEN);
        header.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        JLabel hLbl = new JLabel("📂  " + c.getName());
        hLbl.setFont(UIConstants.FONT_SUBTITLE);
        hLbl.setForeground(Color.WHITE);
        header.add(hLbl);
        root.add(header, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setBackground(Color.WHITE);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        addDetailRow(body, "ID",          c.getId().toHexString());
        addDetailRow(body, "Name",        c.getName());
        addDetailRow(body, "Description", c.getDescription());

        root.add(body, BorderLayout.CENTER);

        JPanel btnP = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 10));
        btnP.setBackground(Color.WHITE);
        btnP.setBorder(BorderFactory.createMatteBorder(
                1, 0, 0, 0, UIConstants.DIVIDER));
        JButton close = UIUtils.createButton(
                "Close", UIConstants.STAT_GREEN, Color.WHITE);
        close.addActionListener(e -> dlg.dispose());
        btnP.add(close);
        root.add(btnP, BorderLayout.SOUTH);

        dlg.setContentPane(root);
        dlg.setVisible(true);
    }

    private void addDetailRow(JPanel p, String label, String value) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        row.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        JLabel lbl = UIUtils.createLabel(
                label + ":", UIConstants.FONT_BOLD, UIConstants.TEXT_SECONDARY);
        lbl.setPreferredSize(new Dimension(90, 26));
        JLabel val = UIUtils.createLabel(
                value, UIConstants.FONT_BODY, UIConstants.TEXT_PRIMARY);
        val.setToolTipText(value);
        row.add(lbl, BorderLayout.WEST);
        row.add(val, BorderLayout.CENTER);
        p.add(row);
        JSeparator sep = new JSeparator();
        sep.setForeground(UIConstants.DIVIDER);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        p.add(sep);
    }

    private void configureColumns() {
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(200);
        table.getColumnModel().getColumn(2).setPreferredWidth(400);
    }
}