package com.shop.ui.dialogs;

import com.shop.model.Category;
import com.shop.service.CategoryService;
import com.shop.util.UIConstants;
import com.shop.util.UIUtils;

import javax.swing.*;
import java.awt.*;

public class CategoryDialog extends JDialog {

    private final CategoryService categoryService = new CategoryService();
    private final Category        existingCategory;
    private       boolean         saved = false;

    private JTextField tfName;
    private JTextArea  taDescription;

    public CategoryDialog(Frame parent, Category category) {
        super(parent, category == null ? "Add New Category" : "Edit Category", true);
        this.existingCategory = category;
        buildUI();
        if (category != null) populateFields(category);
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

        // ── Header ────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIConstants.STAT_GREEN);
        header.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        JLabel title = new JLabel(existingCategory == null
                ? "➕  Add New Category" : "✏️  Edit Category");
        title.setFont(UIConstants.FONT_SUBTITLE);
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        root.add(header, BorderLayout.NORTH);

        // ── Form ──────────────────────────────
        JPanel form = new JPanel();
        form.setBackground(Color.WHITE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(24, 24, 12, 24));

        tfName = styledField();
        form.add(formRow("Category Name *", tfName));
        form.add(Box.createVerticalStrut(14));

        // Description — multiline
        JLabel descLabel = UIUtils.createLabel(
                "Description *", UIConstants.FONT_BOLD, UIConstants.TEXT_PRIMARY);
        descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(descLabel);
        form.add(Box.createVerticalStrut(6));

        taDescription = new JTextArea(4, 20);
        taDescription.setFont(UIConstants.FONT_BODY);
        taDescription.setLineWrap(true);
        taDescription.setWrapStyleWord(true);
        taDescription.setBorder(BorderFactory.createCompoundBorder(
                new UIUtils.RoundedBorder(6, UIConstants.CARD_BORDER),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        JScrollPane descScroll = new JScrollPane(taDescription);
        descScroll.setBorder(BorderFactory.createEmptyBorder());
        descScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        descScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        form.add(descScroll);
        form.add(Box.createVerticalStrut(8));

        root.add(form, BorderLayout.CENTER);

        // ── Buttons ───────────────────────────
        JPanel btnPanel = buildButtonPanel();
        root.add(btnPanel, BorderLayout.SOUTH);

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
                existingCategory == null ? "Add Category" : "Save Changes",
                UIConstants.STAT_GREEN, Color.WHITE);
        btnSave.setPreferredSize(new Dimension(130, 34));

        btnCancel.addActionListener(e -> dispose());
        btnSave.addActionListener(e -> onSave());

        p.add(btnCancel);
        p.add(btnSave);
        return p;
    }

    // ─────────────────────────────────────────
    // SAVE LOGIC
    // ─────────────────────────────────────────
    private void onSave() {
        try {
            String name = tfName.getText().trim();
            String desc = taDescription.getText().trim();

            if (existingCategory == null) {
                categoryService.addCategory(name, desc);
                UIUtils.showSuccess(this, "Category added successfully!");
            } else {
                existingCategory.setName(name);
                existingCategory.setDescription(desc);
                categoryService.updateCategory(existingCategory);
                UIUtils.showSuccess(this, "Category updated successfully!");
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
    private void populateFields(Category c) {
        tfName.setText(c.getName());
        taDescription.setText(c.getDescription());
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

    private JPanel formRow(String labelText, JComponent input) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        JLabel label = UIUtils.createLabel(
                labelText, UIConstants.FONT_BOLD, UIConstants.TEXT_PRIMARY);
        label.setPreferredSize(new Dimension(130, 34));
        row.add(label, BorderLayout.WEST);
        row.add(input, BorderLayout.CENTER);
        return row;
    }

    public boolean isSaved() { return saved; }
}