package com.shop.ui;

import com.shop.model.Category;
import com.shop.model.Product;
import com.shop.service.CategoryService;
import com.shop.service.ProductService;
import com.shop.util.UIConstants;
import com.shop.util.UIUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.List;

import com.shop.ui.dialogs.ProductDialog;

public class ProductPanel extends JPanel {

    private final ProductService    productService  = new ProductService();
    private final CategoryService   categoryService = new CategoryService();
    private final DefaultTableModel tableModel;
    private final JTable            table;
    private       List<Product>     currentProducts;
    private       JTextField        searchField;

    public ProductPanel() {
        setBackground(UIConstants.CONTENT_BG);
        setLayout(new BorderLayout());

        tableModel = UIUtils.createTableModel(new String[]{
                "#", "Name", "Brand", "Category",
                "Price", "Stock", "Tags", "Created At"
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
                "📦  Product Management",
                UIConstants.FONT_TITLE, UIConstants.TEXT_PRIMARY);
        bar.add(title, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);

        searchField = UIUtils.createSearchField("Search products...");
        searchField.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { performSearch(); }
        });

        JButton btnRefresh = UIUtils.defaultButton("⟳  Refresh");
        btnRefresh.addActionListener(e -> {
            searchField.setText("Search products...");
            searchField.setForeground(UIConstants.TEXT_SECONDARY);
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
                "0 products", UIConstants.FONT_SMALL, UIConstants.TEXT_SECONDARY);
        tableModel.addTableModelListener(
                e -> lblCount.setText(tableModel.getRowCount() + " product(s)"));

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);

        JButton btnAdd    = UIUtils.createButton(
                "➕  Add", UIConstants.STAT_PURPLE, Color.WHITE);
        JButton btnEdit   = UIUtils.defaultButton("✏️  Edit");
        JButton btnDelete = UIUtils.dangerButton("🗑  Delete");
        JButton btnView   = UIUtils.defaultButton("👁  View");
        JButton btnStock  = UIUtils.createButton(
                "📦  Stock", UIConstants.STAT_ORANGE, Color.WHITE);

        btnAdd.setPreferredSize(new Dimension(110, 34));
        btnStock.setPreferredSize(new Dimension(110, 34));

        // ADD
        btnAdd.addActionListener(e -> {
            ProductDialog dlg = new ProductDialog(
                    (Frame) SwingUtilities.getWindowAncestor(this), null);
            dlg.setVisible(true);
            if (dlg.isSaved()) loadData();
        });

        // EDIT
        btnEdit.addActionListener(e -> {
            Product sel = getSelected();
            if (sel == null) {
                UIUtils.showError(this, "Please select a product to edit.");
                return;
            }
            ProductDialog dlg = new ProductDialog(
                    (Frame) SwingUtilities.getWindowAncestor(this), sel);
            dlg.setVisible(true);
            if (dlg.isSaved()) loadData();
        });

        // DELETE
        btnDelete.addActionListener(e -> {
            Product sel = getSelected();
            if (sel == null) {
                UIUtils.showError(this, "Please select a product to delete.");
                return;
            }
            if (UIUtils.confirm(this,
                    "Delete product \"" + sel.getName() + "\"?\n" +
                            "This cannot be undone.")) {
                try {
                    productService.deleteProduct(sel.getId().toHexString());
                    UIUtils.showSuccess(this, "Product deleted.");
                    loadData();
                } catch (Exception ex) {
                    UIUtils.showError(this, ex.getMessage());
                }
            }
        });

        // VIEW
        btnView.addActionListener(e -> {
            Product sel = getSelected();
            if (sel == null) {
                UIUtils.showError(this, "Please select a product to view.");
                return;
            }
            showDetail(sel);
        });

        // QUICK STOCK UPDATE
        btnStock.addActionListener(e -> {
            Product sel = getSelected();
            if (sel == null) {
                UIUtils.showError(this, "Please select a product.");
                return;
            }
            showUpdateStock(sel);
        });

        right.add(btnView);
        right.add(btnStock);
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
        SwingWorker<Object[], Void> w = new SwingWorker<>() {
            @Override
            protected Object[] doInBackground() {
                List<Product>  prods = productService.getAllProducts();
                List<Category> cats  = categoryService.getAllCategories();
                return new Object[]{prods, cats};
            }

            @Override
            @SuppressWarnings("unchecked")
            protected void done() {
                try {
                    Object[] res = get();
                    currentProducts = (List<Product>)  res[0];
                    List<Category> cats = (List<Category>) res[1];
                    populateTable(currentProducts, cats);
                } catch (Exception e) {
                    UIUtils.showError(ProductPanel.this,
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
        if (kw.isEmpty() || kw.equals("Search products...")) {
            loadData();
            return;
        }
        SwingWorker<Object[], Void> w = new SwingWorker<>() {
            @Override
            protected Object[] doInBackground() {
                List<Product>  prods = productService.searchProducts(kw);
                List<Category> cats  = categoryService.getAllCategories();
                return new Object[]{prods, cats};
            }

            @Override
            @SuppressWarnings("unchecked")
            protected void done() {
                try {
                    Object[] res = get();
                    currentProducts = (List<Product>) res[0];
                    populateTable(currentProducts, (List<Category>) res[1]);
                } catch (Exception e) {
                    UIUtils.showError(ProductPanel.this, e.getMessage());
                }
            }
        };
        w.execute();
    }

    // ─────────────────────────────────────────
    // POPULATE TABLE
    // ─────────────────────────────────────────
    private void populateTable(List<Product> products, List<Category> cats) {
        tableModel.setRowCount(0);
        if (products == null) return;
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy");
        int i = 1;
        for (Product p : products) {
            // Resolve category name from list
            String catName = "Unknown";
            if (p.getCategoryId() != null) {
                for (Category c : cats) {
                    if (c.getId().equals(p.getCategoryId())) {
                        catName = c.getName();
                        break;
                    }
                }
            }
            tableModel.addRow(new Object[]{
                    i++,
                    p.getName(),
                    p.getBrand(),
                    catName,
                    String.format("$%.2f", p.getPrice()),
                    p.getStock(),
                    productService.tagsToString(p.getTags()),
                    p.getCreatedAt() != null ? sdf.format(p.getCreatedAt()) : "—"
            });
        }
    }

    // ─────────────────────────────────────────
    // GET SELECTED PRODUCT
    // ─────────────────────────────────────────
    private Product getSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || currentProducts == null) return null;
        int modelRow = table.convertRowIndexToModel(row);
        if (modelRow >= currentProducts.size()) return null;
        return currentProducts.get(modelRow);
    }

    // ─────────────────────────────────────────
    // QUICK STOCK UPDATE DIALOG
    // ─────────────────────────────────────────
    private void showUpdateStock(Product p) {
        JPanel panel = new JPanel(new GridLayout(2, 1, 6, 6));
        panel.setBackground(Color.WHITE);
        panel.add(new JLabel("Current stock: " + p.getStock()));
        JTextField tfNew = new JTextField(String.valueOf(p.getStock()));
        panel.add(tfNew);

        int res = JOptionPane.showConfirmDialog(
                this, panel,
                "Update Stock — " + p.getName(),
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (res == JOptionPane.OK_OPTION) {
            try {
                int newStock = Integer.parseInt(tfNew.getText().trim());
                productService.updateStock(
                        p.getId().toHexString(), newStock);
                UIUtils.showSuccess(this, "Stock updated to " + newStock);
                loadData();
            } catch (NumberFormatException ex) {
                UIUtils.showError(this, "Please enter a valid whole number.");
            } catch (Exception ex) {
                UIUtils.showError(this, ex.getMessage());
            }
        }
    }

    // ─────────────────────────────────────────
    // DETAIL DIALOG
    // ─────────────────────────────────────────
    private void showDetail(Product p) {
        JDialog dlg = new JDialog(
                (Frame) SwingUtilities.getWindowAncestor(this),
                "Product Details", true);
        dlg.setSize(480, 500);
        dlg.setLocationRelativeTo(this);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIConstants.STAT_PURPLE);
        header.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        JLabel hLbl = new JLabel("📦  " + p.getName());
        hLbl.setFont(UIConstants.FONT_SUBTITLE);
        hLbl.setForeground(Color.WHITE);

        // Price badge
        JLabel priceBadge = new JLabel(
                String.format("$%.2f", p.getPrice()));
        priceBadge.setFont(UIConstants.FONT_SUBTITLE);
        priceBadge.setForeground(Color.WHITE);
        header.add(hLbl,       BorderLayout.WEST);
        header.add(priceBadge, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        // Body
        JPanel body = new JPanel();
        body.setBackground(Color.WHITE);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy");

        addDetailRow(body, "ID",          p.getId().toHexString());
        addDetailRow(body, "Name",        p.getName());
        addDetailRow(body, "Brand",       p.getBrand());
        addDetailRow(body, "Price",
                String.format("$%.2f", p.getPrice()));
        addDetailRow(body, "Stock",       String.valueOf(p.getStock()));
        addDetailRow(body, "Category ID",
                p.getCategoryId() != null
                        ? p.getCategoryId().toHexString() : "—");
        addDetailRow(body, "Tags",
                productService.tagsToString(p.getTags()));
        addDetailRow(body, "Created",
                p.getCreatedAt() != null
                        ? sdf.format(p.getCreatedAt()) : "—");

        // Description block
        body.add(Box.createVerticalStrut(10));
        JLabel descLbl = UIUtils.createLabel(
                "Description:", UIConstants.FONT_BOLD, UIConstants.TEXT_SECONDARY);
        descLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(descLbl);
        body.add(Box.createVerticalStrut(4));
        JTextArea descArea = new JTextArea(p.getDescription());
        descArea.setEditable(false);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setBackground(UIConstants.TABLE_ROW_ALT);
        descArea.setFont(UIConstants.FONT_BODY);
        descArea.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        descArea.setAlignmentX(Component.LEFT_ALIGNMENT);
        descArea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        body.add(descArea);

        // Specs block
        if (p.getSpecifications() != null && !p.getSpecifications().isEmpty()) {
            body.add(Box.createVerticalStrut(10));
            JLabel specLbl = UIUtils.createLabel(
                    "Specifications:", UIConstants.FONT_BOLD,
                    UIConstants.TEXT_SECONDARY);
            specLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
            body.add(specLbl);
            body.add(Box.createVerticalStrut(4));
            JTextArea specArea = new JTextArea(
                    productService.specsToString(p.getSpecifications()));
            specArea.setEditable(false);
            specArea.setLineWrap(true);
            specArea.setWrapStyleWord(true);
            specArea.setBackground(UIConstants.TABLE_ROW_ALT);
            specArea.setFont(UIConstants.FONT_BODY);
            specArea.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
            specArea.setAlignmentX(Component.LEFT_ALIGNMENT);
            specArea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
            body.add(specArea);
        }

        JScrollPane bodyScroll = new JScrollPane(body);
        bodyScroll.setBorder(BorderFactory.createEmptyBorder());
        root.add(bodyScroll, BorderLayout.CENTER);

        // Close button
        JPanel btnP = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 10));
        btnP.setBackground(Color.WHITE);
        btnP.setBorder(BorderFactory.createMatteBorder(
                1, 0, 0, 0, UIConstants.DIVIDER));
        JButton close = UIUtils.createButton(
                "Close", UIConstants.STAT_PURPLE, Color.WHITE);
        close.addActionListener(e -> dlg.dispose());
        btnP.add(close);
        root.add(btnP, BorderLayout.SOUTH);

        dlg.setContentPane(root);
        dlg.setVisible(true);
    }

    // ─────────────────────────────────────────
    // DETAIL ROW HELPER
    // ─────────────────────────────────────────
    private void addDetailRow(JPanel parent, String label, String value) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        row.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        JLabel lbl = UIUtils.createLabel(
                label + ":", UIConstants.FONT_BOLD, UIConstants.TEXT_SECONDARY);
        lbl.setPreferredSize(new Dimension(100, 26));
        JLabel val = UIUtils.createLabel(
                value, UIConstants.FONT_BODY, UIConstants.TEXT_PRIMARY);
        val.setToolTipText(value);
        row.add(lbl, BorderLayout.WEST);
        row.add(val, BorderLayout.CENTER);
        parent.add(row);
        JSeparator sep = new JSeparator();
        sep.setForeground(UIConstants.DIVIDER);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        parent.add(sep);
    }

    // ─────────────────────────────────────────
    // COLUMN CONFIG & STOCK RENDERER
    // ─────────────────────────────────────────
    private void configureColumns() {
        int[] widths = {40, 180, 120, 120, 80, 70, 160, 110};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        // Stock column — colour by level
        table.getColumnModel().getColumn(5)
                .setCellRenderer(new StockRenderer());
    }

    // ─────────────────────────────────────────
    // STOCK LEVEL RENDERER
    // ─────────────────────────────────────────
    private static class StockRenderer
            extends JLabel implements TableCellRenderer {

        public StockRenderer() {
            setOpaque(true);
            setHorizontalAlignment(CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int col) {

            setText(value != null ? value.toString() : "0");
            setFont(UIConstants.FONT_BOLD);
            setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

            if (isSelected) {
                setBackground(UIConstants.PRIMARY_LIGHT);
                setForeground(UIConstants.TEXT_PRIMARY);
                return this;
            }

            int stock = 0;
            try { stock = Integer.parseInt(value.toString()); }
            catch (Exception ignored) {}

            if (stock == 0) {
                setBackground(new Color(254, 226, 226));
                setForeground(new Color(185, 28, 28));
            } else if (stock <= 10) {
                setBackground(new Color(254, 249, 195));
                setForeground(new Color(161, 98, 7));
            } else {
                setBackground(new Color(220, 252, 231));
                setForeground(new Color(21, 128, 61));
            }
            return this;
        }
    }
}