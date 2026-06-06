package com.shop.ui;
import com.shop.ui.UserPanel;
import com.shop.util.UIConstants;
import com.shop.ui.CategoryPanel;
import com.shop.ui.ProductPanel;
import com.shop.ui.CartPanel;
import com.shop.ui.OrderPanel;
import com.shop.ui.PaymentPanel;
import com.shop.ui.ReviewPanel;
import com.shop.ui.ReportPanel;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private final CardLayout  cardLayout  = new CardLayout();
    private final JPanel      contentPane = new JPanel(cardLayout);
    private Sidebar     sidebar;

    // Panels — lazily referenced
    private DashboardPanel dashboardPanel;

    public MainFrame() {
        setTitle("Online Shopping Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 680));
        setPreferredSize(new Dimension(1280, 760));
        setLocationRelativeTo(null);

        buildUI();
        pack();
        setLocationRelativeTo(null); // re-center after pack
    }

    private void buildUI() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(UIConstants.CONTENT_BG);

        // ── Sidebar ───────────────────────────
        sidebar = new Sidebar(this::navigate);
        add(sidebar, BorderLayout.WEST);

        // ── Content pane (CardLayout) ─────────
        contentPane.setBackground(UIConstants.CONTENT_BG);
        add(contentPane, BorderLayout.CENTER);

        // ── Register panels ───────────────────
        dashboardPanel = new DashboardPanel();
        contentPane.add(dashboardPanel, "DASHBOARD");

        // Placeholder panels for other modules
        // (will be replaced in later phases)
        UserPanel userPanel = new UserPanel();
        contentPane.add(userPanel, "USERS");

        CategoryPanel categoryPanel = new CategoryPanel();
        contentPane.add(categoryPanel, "CATEGORIES");

        ProductPanel productPanel = new ProductPanel();
        contentPane.add(productPanel, "PRODUCTS");

        CartPanel cartPanel = new CartPanel();
        contentPane.add(cartPanel, "CARTS");

        OrderPanel orderPanel = new OrderPanel();
        contentPane.add(orderPanel, "ORDERS");

        contentPane.add(new ReviewPanel(), "REVIEWS");

        PaymentPanel paymentPanel = new PaymentPanel();
        contentPane.add(paymentPanel, "PAYMENTS");

        contentPane.add(new ReportPanel(), "REPORTS");

        // Show dashboard first
        cardLayout.show(contentPane, "DASHBOARD");
    }

    // ─────────────────────────────────────────
    // NAVIGATE between panels
    // ─────────────────────────────────────────
    private void navigate(String key) {
        // Refresh dashboard data when revisiting
        if ("DASHBOARD".equals(key)) {
            dashboardPanel.loadData();
        }
        cardLayout.show(contentPane, key);
        sidebar.setActive(key);
    }

    // ─────────────────────────────────────────
    // Register a real panel later (called by
    // other phases when panels are built)
    // ─────────────────────────────────────────
    public void registerPanel(JPanel panel, String key) {
        contentPane.add(panel, key);
    }

    // ─────────────────────────────────────────
    // PLACEHOLDER panel (temporary)
    // ─────────────────────────────────────────
    private JPanel placeholder(String name) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(UIConstants.CONTENT_BG);
        JLabel lbl = new JLabel(name + "  —  Coming in next phase");
        lbl.setFont(UIConstants.FONT_TITLE);
        lbl.setForeground(UIConstants.TEXT_SECONDARY);
        p.add(lbl);
        return p;
    }
}