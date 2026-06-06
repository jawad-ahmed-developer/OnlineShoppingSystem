package com.shop.ui.dialogs;

import com.shop.model.Category;
import com.shop.model.Product;
import com.shop.service.CategoryService;
import com.shop.service.ProductService;
import com.shop.util.UIConstants;
import com.shop.util.UIUtils;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ProductDialog extends JDialog {

    private final ProductService  productService  = new ProductService();
    private final CategoryService categoryService = new CategoryService();
    private final Product         existingProduct;
    private       boolean         saved = false;

    // Form fields
    private JTextField  tfName, tfPrice, tfStock, tfBrand, tfTags;
    private JTextArea   taDescription, taSpecs;
    private JComboBox<CategoryItem> cbCategory;

    public ProductDialog(Frame parent, Product product) {
        super(parent, product == null ? "Add New Product" : "Edit Product", true);
        this.existingProduct = product;
        buildUI();
        loadCategories();
        if (product != null) populateFields(product);
        pack();
        setMinimumSize(new Dimension(520, 0));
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
        header.setBackground(UIConstants.STAT_PURPLE);
        header.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        JLabel title = new JLabel(existingProduct == null
                ? "➕  Add New Product" : "✏️  Edit Product");
        title.setFont(UIConstants.FONT_SUBTITLE);
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        root.add(header, BorderLayout.NORTH);

        // ── Scrollable form ───────────────────
        JPanel form = new JPanel();
        form.setBackground(Color.WHITE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 12, 24));

        // ── Section: Basic Info ───────────────
        form.add(sectionLabel("📦  Basic Information"));
        form.add(Box.createVerticalStrut(10));

        tfName  = styledField();
        tfBrand = styledField();
        tfPrice = styledField();
        tfStock = styledField();
        cbCategory = new JComboBox<>();
        cbCategory.setFont(UIConstants.FONT_BODY);
        cbCategory.setBackground(Color.WHITE);
        cbCategory.setPreferredSize(new Dimension(0, 34));

        form.add(formRow("Product Name *", tfName));
        form.add(Box.createVerticalStrut(10));
        form.add(formRow("Brand *",        tfBrand));
        form.add(Box.createVerticalStrut(10));
        form.add(formRow("Price ($) *",    tfPrice));
        form.add(Box.createVerticalStrut(10));
        form.add(formRow("Stock *",        tfStock));
        form.add(Box.createVerticalStrut(10));
        form.add(formRow("Category *",     cbCategory));

        form.add(Box.createVerticalStrut(16));

        // ── Section: Description ──────────────
        form.add(sectionLabel("📝  Description"));
        form.add(Box.createVerticalStrut(8));

        taDescription = styledArea(3);
        JScrollPane descScroll = areaScroll(taDescription, 80);
        form.add(descScroll);

        form.add(Box.createVerticalStrut(16));

        // ── Section: Tags & Specs ─────────────
        form.add(sectionLabel("🏷️  Tags & Specifications"));
        form.add(Box.createVerticalStrut(10));

        tfTags = styledField();
        form.add(formRow("Tags", tfTags));

        JLabel tagsHint = UIUtils.createLabel(
                "  Comma separated, e.g: mobile, android, 5G",
                UIConstants.FONT_SMALL, UIConstants.TEXT_SECONDARY);
        tagsHint.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(tagsHint);
        form.add(Box.createVerticalStrut(10));

        JLabel specLabel = UIUtils.createLabel(
                "Specifications",
                UIConstants.FONT_BOLD, UIConstants.TEXT_PRIMARY);
        specLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(specLabel);
        form.add(Box.createVerticalStrut(6));

        taSpecs = styledArea(3);
        JScrollPane specsScroll = areaScroll(taSpecs, 80);
        form.add(specsScroll);

        JLabel specsHint = UIUtils.createLabel(
                "  Format: RAM:8GB, Storage:256GB, Color:Black",
                UIConstants.FONT_SMALL, UIConstants.TEXT_SECONDARY);
        specsHint.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(specsHint);
        form.add(Box.createVerticalStrut(12));

        JScrollPane formScroll = new JScrollPane(form);
        formScroll.setBorder(BorderFactory.createEmptyBorder());
        formScroll.getVerticalScrollBar().setUnitIncrement(12);
        root.add(formScroll, BorderLayout.CENTER);

        // ── Buttons ───────────────────────────
        root.add(buildButtonPanel(), BorderLayout.SOUTH);
        setContentPane(root);
    }

    // ─────────────────────────────────────────
    // BUTTON PANEL
    // ─────────────────────────────────────────
    private JPanel buildButtonPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createMatteBorder(
                1, 0, 0, 0, UIConstants.DIVIDER));

        JButton btnCancel = UIUtils.defaultButton("Cancel");
        JButton btnSave   = UIUtils.createButton(
                existingProduct == null ? "Add Product" : "Save Changes",
                UIConstants.STAT_PURPLE, Color.WHITE);
        btnSave.setPreferredSize(new Dimension(130, 34));

        btnCancel.addActionListener(e -> dispose());
        btnSave.addActionListener(e -> onSave());

        p.add(btnCancel);
        p.add(btnSave);
        return p;
    }

    // ─────────────────────────────────────────
    // LOAD CATEGORIES INTO COMBOBOX
    // ─────────────────────────────────────────
    private void loadCategories() {
        SwingWorker<List<Category>, Void> w = new SwingWorker<>() {
            @Override protected List<Category> doInBackground() {
                return categoryService.getAllCategories();
            }
            @Override protected void done() {
                try {
                    cbCategory.removeAllItems();
                    for (Category c : get()) {
                        cbCategory.addItem(new CategoryItem(c));
                    }
                    // Re-select if editing
                    if (existingProduct != null
                            && existingProduct.getCategoryId() != null) {
                        for (int i = 0; i < cbCategory.getItemCount(); i++) {
                            CategoryItem ci = cbCategory.getItemAt(i);
                            if (ci.category.getId().equals(
                                    existingProduct.getCategoryId())) {
                                cbCategory.setSelectedIndex(i);
                                break;
                            }
                        }
                    }
                } catch (Exception ignored) {}
            }
        };
        w.execute();
    }

    // ─────────────────────────────────────────
    // SAVE LOGIC
    // ─────────────────────────────────────────
    private void onSave() {
        try {
            String name  = tfName.getText().trim();
            String brand = tfBrand.getText().trim();
            String desc  = taDescription.getText().trim();
            String tags  = tfTags.getText().trim();
            String specs = taSpecs.getText().trim();

            double price;
            int    stock;
            try {
                price = Double.parseDouble(tfPrice.getText().trim());
            } catch (NumberFormatException e) {
                UIUtils.showError(this, "Price must be a valid number.");
                return;
            }
            try {
                stock = Integer.parseInt(tfStock.getText().trim());
            } catch (NumberFormatException e) {
                UIUtils.showError(this, "Stock must be a whole number.");
                return;
            }

            CategoryItem selCat = (CategoryItem) cbCategory.getSelectedItem();
            if (selCat == null) {
                UIUtils.showError(this, "Please select a category.");
                return;
            }
            String categoryId = selCat.category.getId().toHexString();

            if (existingProduct == null) {
                productService.addProduct(
                        name, desc, price, stock,
                        categoryId, brand, tags, specs);
                UIUtils.showSuccess(this, "Product added successfully!");
            } else {
                existingProduct.setName(name);
                existingProduct.setDescription(desc);
                existingProduct.setPrice(price);
                existingProduct.setStock(stock);
                existingProduct.setCategoryId(selCat.category.getId());
                existingProduct.setBrand(brand);
                existingProduct.setTags(productService.parseTags(tags));
                existingProduct.setSpecifications(productService.parseSpecs(specs));
                productService.updateProduct(existingProduct);
                UIUtils.showSuccess(this, "Product updated successfully!");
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
    // POPULATE FIELDS FOR EDIT
    // ─────────────────────────────────────────
    private void populateFields(Product p) {
        tfName.setText(p.getName());
        tfBrand.setText(p.getBrand());
        tfPrice.setText(String.valueOf(p.getPrice()));
        tfStock.setText(String.valueOf(p.getStock()));
        taDescription.setText(p.getDescription());
        tfTags.setText(productService.tagsToString(p.getTags()));
        taSpecs.setText(productService.specsToString(p.getSpecifications()));
    }

    // ─────────────────────────────────────────
    // HELPERS
    // ─────────────────────────────────────────
    private JTextField styledField() {
        JTextField tf = new JTextField(20);
        tf.setFont(UIConstants.FONT_BODY);
        tf.setPreferredSize(new Dimension(0, 34));
        tf.setBorder(BorderFactory.createCompoundBorder(
                new UIUtils.RoundedBorder(6, UIConstants.CARD_BORDER),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));
        return tf;
    }

    private JTextArea styledArea(int rows) {
        JTextArea ta = new JTextArea(rows, 20);
        ta.setFont(UIConstants.FONT_BODY);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setBorder(BorderFactory.createCompoundBorder(
                new UIUtils.RoundedBorder(6, UIConstants.CARD_BORDER),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        return ta;
    }

    private JScrollPane areaScroll(JTextArea ta, int height) {
        JScrollPane sp = new JScrollPane(ta);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setAlignmentX(Component.LEFT_ALIGNMENT);
        sp.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        return sp;
    }

    private JPanel formRow(String labelText, JComponent input) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        JLabel label = UIUtils.createLabel(
                labelText, UIConstants.FONT_BOLD, UIConstants.TEXT_PRIMARY);
        label.setPreferredSize(new Dimension(120, 34));
        row.add(label, BorderLayout.WEST);
        row.add(input, BorderLayout.CENTER);
        return row;
    }

    private JPanel sectionLabel(String text) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        JLabel lbl = UIUtils.createLabel(
                text, UIConstants.FONT_BOLD, UIConstants.STAT_PURPLE);
        p.add(lbl, BorderLayout.WEST);
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(237, 233, 254));
        p.add(sep, BorderLayout.SOUTH);
        return p;
    }

    // ─────────────────────────────────────────
    // CATEGORY COMBOBOX ITEM WRAPPER
    // ─────────────────────────────────────────
    private static class CategoryItem {
        final Category category;
        CategoryItem(Category c) { this.category = c; }

        @Override public String toString() {
            return category.getName();
        }
    }

    public boolean isSaved() { return saved; }
}