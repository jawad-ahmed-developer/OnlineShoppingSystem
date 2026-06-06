package com.shop.ui.dialogs;

import com.shop.model.Address;
import com.shop.model.User;
import com.shop.service.UserService;
import com.shop.util.UIConstants;
import com.shop.util.UIUtils;

import javax.swing.*;
import java.awt.*;

public class UserDialog extends JDialog {

    private final UserService userService = new UserService();
    private final User        existingUser;   // null = Add mode
    private       boolean     saved = false;

    // Form fields
    private JTextField  tfName, tfEmail, tfPhone, tfCity, tfStreet, tfZipCode;
    private JPasswordField pfPassword;
    private JComboBox<String> cbRole;

    public UserDialog(Frame parent, User user) {
        super(parent, user == null ? "Add New User" : "Edit User", true);
        this.existingUser = user;
        buildUI();
        if (user != null) populateFields(user);
        pack();
        setMinimumSize(new Dimension(480, 0));
        setLocationRelativeTo(parent);
    }

    // ─────────────────────────────────────────
    // BUILD UI
    // ─────────────────────────────────────────
    private void buildUI() {
        setBackground(Color.WHITE);
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(Color.WHITE);

        // ── Header ────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIConstants.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        JLabel title = new JLabel(existingUser == null
                ? "➕  Add New User" : "✏️  Edit User");
        title.setFont(UIConstants.FONT_SUBTITLE);
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        root.add(header, BorderLayout.NORTH);

        // ── Form ──────────────────────────────
        JPanel form = new JPanel();
        form.setBackground(Color.WHITE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 8, 24));

        // Section: Personal Info
        form.add(sectionLabel("Personal Information"));
        form.add(Box.createVerticalStrut(10));

        tfName  = styledField(20);
        tfEmail = styledField(20);
        pfPassword = new JPasswordField(20);
        stylePasswordField(pfPassword);
        tfPhone = styledField(20);
        cbRole  = new JComboBox<>(new String[]{"customer", "admin"});
        styleCombo(cbRole);

        form.add(formRow("Full Name *",  tfName));
        form.add(Box.createVerticalStrut(10));
        form.add(formRow("Email *",      tfEmail));
        form.add(Box.createVerticalStrut(10));
        form.add(formRow("Password *",   pfPassword));
        form.add(Box.createVerticalStrut(10));
        form.add(formRow("Phone *",      tfPhone));
        form.add(Box.createVerticalStrut(10));
        form.add(formRow("Role *",       cbRole));

        form.add(Box.createVerticalStrut(18));

        // Section: Address
        form.add(sectionLabel("Address"));
        form.add(Box.createVerticalStrut(10));

        tfCity    = styledField(20);
        tfStreet  = styledField(20);
        tfZipCode = styledField(20);

        form.add(formRow("City *",     tfCity));
        form.add(Box.createVerticalStrut(10));
        form.add(formRow("Street *",   tfStreet));
        form.add(Box.createVerticalStrut(10));
        form.add(formRow("Zip Code *", tfZipCode));

        form.add(Box.createVerticalStrut(8));
        root.add(form, BorderLayout.CENTER);

        // ── Buttons ───────────────────────────
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        btnPanel.setBackground(Color.WHITE);
        btnPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0,
                        UIConstants.DIVIDER),
                BorderFactory.createEmptyBorder(4, 0, 4, 0)));

        JButton btnCancel = UIUtils.defaultButton("Cancel");
        JButton btnSave   = UIUtils.primaryButton(
                existingUser == null ? "Add User" : "Save Changes");

        btnCancel.addActionListener(e -> dispose());
        btnSave.addActionListener(e -> onSave());

        btnPanel.add(btnCancel);
        btnPanel.add(btnSave);
        root.add(btnPanel, BorderLayout.SOUTH);

        setContentPane(root);
    }

    // ─────────────────────────────────────────
    // SAVE LOGIC
    // ─────────────────────────────────────────
    private void onSave() {
        try {
            String name     = tfName.getText().trim();
            String email    = tfEmail.getText().trim();
            String password = new String(pfPassword.getPassword()).trim();
            String phone    = tfPhone.getText().trim();
            String role     = (String) cbRole.getSelectedItem();
            String city     = tfCity.getText().trim();
            String street   = tfStreet.getText().trim();
            String zipCode  = tfZipCode.getText().trim();

            if (existingUser == null) {
                // ADD mode
                userService.addUser(name, email, password,
                        phone, role, city, street, zipCode);
                UIUtils.showSuccess(this, "User added successfully!");
            } else {
                // EDIT mode
                existingUser.setName(name);
                existingUser.setEmail(email);
                if (!password.isEmpty()) {
                    existingUser.setPassword(password);
                }
                existingUser.setPhone(phone);
                existingUser.setRole(role);
                existingUser.setAddress(new Address(city, street, zipCode));
                userService.updateUser(existingUser);
                UIUtils.showSuccess(this, "User updated successfully!");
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
    private void populateFields(User user) {
        tfName.setText(user.getName());
        tfEmail.setText(user.getEmail());
        pfPassword.setText("");   // Don't pre-fill password
        tfPhone.setText(user.getPhone());
        cbRole.setSelectedItem(user.getRole());
        if (user.getAddress() != null) {
            tfCity.setText(user.getAddress().getCity());
            tfStreet.setText(user.getAddress().getStreet());
            tfZipCode.setText(user.getAddress().getZipCode());
        }
    }

    // ─────────────────────────────────────────
    // HELPERS
    // ─────────────────────────────────────────
    private JTextField styledField(int cols) {
        JTextField tf = new JTextField(cols);
        tf.setFont(UIConstants.FONT_BODY);
        tf.setPreferredSize(new Dimension(0, 34));
        tf.setBorder(BorderFactory.createCompoundBorder(
                new UIUtils.RoundedBorder(6, UIConstants.CARD_BORDER),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));
        return tf;
    }

    private void stylePasswordField(JPasswordField pf) {
        pf.setFont(UIConstants.FONT_BODY);
        pf.setPreferredSize(new Dimension(0, 34));
        pf.setBorder(BorderFactory.createCompoundBorder(
                new UIUtils.RoundedBorder(6, UIConstants.CARD_BORDER),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));
    }

    private void styleCombo(JComboBox<?> cb) {
        cb.setFont(UIConstants.FONT_BODY);
        cb.setPreferredSize(new Dimension(0, 34));
        cb.setBackground(Color.WHITE);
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

    private JPanel sectionLabel(String text) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        JLabel lbl = UIUtils.createLabel(
                text, UIConstants.FONT_BOLD, UIConstants.PRIMARY);
        p.add(lbl, BorderLayout.WEST);
        JSeparator sep = new JSeparator();
        sep.setForeground(UIConstants.PRIMARY_LIGHT);
        p.add(sep, BorderLayout.SOUTH);
        return p;
    }

    public boolean isSaved() { return saved; }
}