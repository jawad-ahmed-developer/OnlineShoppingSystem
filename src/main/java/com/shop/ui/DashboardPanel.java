package com.shop.ui;

import com.shop.service.*;
import com.shop.util.UIConstants;
import com.shop.util.UIUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import org.bson.Document;

public class DashboardPanel extends JPanel {

    private final UserService     userService     = new UserService();
    private final CategoryService categoryService = new CategoryService();
    private final ProductService  productService  = new ProductService();
    private final OrderService    orderService    = new OrderService();
    private final PaymentService  paymentService  = new PaymentService();
    private final ReviewService   reviewService   = new ReviewService();
    private final ReportService   reportService   = new ReportService();

    // Stat labels — updated on refresh
    private JLabel lblUsers, lblCategories, lblProducts;
    private JLabel lblOrders, lblPayments, lblReviews;

    // Recent orders table
    private DefaultTableModel recentOrdersModel;
    private DefaultTableModel topProductsModel;

    public DashboardPanel() {
        setBackground(UIConstants.CONTENT_BG);
        setLayout(new BorderLayout(0, 0));
        build();
        loadData();
    }

    // ─────────────────────────────────────────
    // BUILD LAYOUT
    // ─────────────────────────────────────────
    private void build() {
        // ── Top bar ───────────────────────────
        JPanel topBar = buildTopBar();
        add(topBar, BorderLayout.NORTH);

        // ── Scrollable content ────────────────
        JPanel content = new JPanel();
        content.setBackground(UIConstants.CONTENT_BG);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        // Stat cards row
        content.add(buildStatCardsRow());
        content.add(Box.createVerticalStrut(28));

        // Two-column: recent orders + top products
        content.add(buildBottomSection());
        content.add(Box.createVerticalStrut(20));

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        add(scroll, BorderLayout.CENTER);
    }

    // ─────────────────────────────────────────
    // TOP BAR
    // ─────────────────────────────────────────
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Color.WHITE);
        bar.setPreferredSize(
                new Dimension(0, UIConstants.TOPBAR_HEIGHT));
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0,
                        UIConstants.DIVIDER),
                BorderFactory.createEmptyBorder(0, 28, 0, 28)
        ));

        JLabel title = UIUtils.createLabel(
                "Dashboard", UIConstants.FONT_TITLE, UIConstants.TEXT_PRIMARY);
        bar.add(title, BorderLayout.WEST);

        JButton btnRefresh = UIUtils.primaryButton("⟳  Refresh");
        btnRefresh.addActionListener(e -> loadData());
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        right.add(btnRefresh);
        bar.add(right, BorderLayout.EAST);

        return bar;
    }

    // ─────────────────────────────────────────
    // STAT CARDS ROW
    // ─────────────────────────────────────────
    private JPanel buildStatCardsRow() {
        JPanel row = new JPanel(new GridLayout(1, 6, 16, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        lblUsers      = new JLabel("...");
        lblCategories = new JLabel("...");
        lblProducts   = new JLabel("...");
        lblOrders     = new JLabel("...");
        lblPayments   = new JLabel("...");
        lblReviews    = new JLabel("...");

        row.add(buildStatCard("Total Users",      lblUsers,
                "👤", UIConstants.STAT_BLUE));
        row.add(buildStatCard("Categories",       lblCategories,
                "📂", UIConstants.STAT_GREEN));
        row.add(buildStatCard("Products",         lblProducts,
                "📦", UIConstants.STAT_PURPLE));
        row.add(buildStatCard("Orders",           lblOrders,
                "📋", UIConstants.STAT_ORANGE));
        row.add(buildStatCard("Payments",         lblPayments,
                "💳", UIConstants.STAT_PINK));
        row.add(buildStatCard("Reviews",          lblReviews,
                "⭐", UIConstants.STAT_TEAL));

        return row;
    }

    // ─────────────────────────────────────────
    // SINGLE STAT CARD
    // ─────────────────────────────────────────
    private JPanel buildStatCard(String title, JLabel valueLabel,
                                 String icon, Color accent) {
        UIUtils.RoundedPanel card =
                new UIUtils.RoundedPanel(UIConstants.CARD_RADIUS, Color.WHITE);
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                new UIUtils.RoundedBorder(UIConstants.CARD_RADIUS,
                        UIConstants.CARD_BORDER),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)
        ));

        // Top: icon + accent bar
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));

        // Accent dot
        JPanel dot = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(accent);
                g2.fillOval(0, 0, 10, 10);
                g2.dispose();
            }
        };
        dot.setPreferredSize(new Dimension(10, 10));
        dot.setOpaque(false);

        top.add(iconLabel, BorderLayout.WEST);
        top.add(dot,       BorderLayout.EAST);

        // Value
        valueLabel.setFont(UIConstants.FONT_STAT_NUM);
        valueLabel.setForeground(UIConstants.TEXT_PRIMARY);

        // Title
        JLabel titleLabel = UIUtils.createLabel(
                title, UIConstants.FONT_STAT_LABEL, UIConstants.TEXT_SECONDARY);

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.add(valueLabel);
        bottom.add(Box.createVerticalStrut(4));
        bottom.add(titleLabel);

        card.add(top,    BorderLayout.NORTH);
        card.add(bottom, BorderLayout.CENTER);

        return card;
    }

    // ─────────────────────────────────────────
    // BOTTOM SECTION — 2 columns
    // ─────────────────────────────────────────
    private JPanel buildBottomSection() {
        JPanel section = new JPanel(new GridLayout(1, 2, 20, 0));
        section.setOpaque(false);
        section.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 340));

        section.add(buildRecentOrdersCard());
        section.add(buildTopProductsCard());

        return section;
    }

    // ─────────────────────────────────────────
    // RECENT ORDERS CARD
    // ─────────────────────────────────────────
    private JPanel buildRecentOrdersCard() {
        UIUtils.RoundedPanel card =
                new UIUtils.RoundedPanel(UIConstants.CARD_RADIUS, Color.WHITE);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(BorderFactory.createCompoundBorder(
                new UIUtils.RoundedBorder(UIConstants.CARD_RADIUS,
                        UIConstants.CARD_BORDER),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));

        // Header
        JLabel header = UIUtils.createLabel(
                "📋  Recent Orders",
                UIConstants.FONT_SUBTITLE,
                UIConstants.TEXT_PRIMARY);
        card.add(header, BorderLayout.NORTH);

        // Table
        String[] cols = {"User", "Amount", "Status", "Date"};
        recentOrdersModel = UIUtils.createTableModel(cols);
        JTable table = new JTable(recentOrdersModel);
        UIUtils.styleTable(table);

        // Status column coloured renderer
        table.getColumnModel().getColumn(2)
                .setCellRenderer(new StatusRenderer());

        card.add(UIUtils.scrollPane(table), BorderLayout.CENTER);
        return card;
    }

    // ─────────────────────────────────────────
    // TOP PRODUCTS CARD
    // ─────────────────────────────────────────
    private JPanel buildTopProductsCard() {
        UIUtils.RoundedPanel card =
                new UIUtils.RoundedPanel(UIConstants.CARD_RADIUS, Color.WHITE);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(BorderFactory.createCompoundBorder(
                new UIUtils.RoundedBorder(UIConstants.CARD_RADIUS,
                        UIConstants.CARD_BORDER),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));

        JLabel header = UIUtils.createLabel(
                "🏆  Top Selling Products",
                UIConstants.FONT_SUBTITLE,
                UIConstants.TEXT_PRIMARY);
        card.add(header, BorderLayout.NORTH);

        String[] cols = {"Product", "Units Sold", "Revenue"};
        topProductsModel = UIUtils.createTableModel(cols);
        JTable table = new JTable(topProductsModel);
        UIUtils.styleTable(table);

        card.add(UIUtils.scrollPane(table), BorderLayout.CENTER);
        return card;
    }

    // ─────────────────────────────────────────
    // LOAD DATA FROM SERVICES
    // ─────────────────────────────────────────
    public void loadData() {
        // Run DB calls on background thread
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            long users, cats, prods, orders, payments, reviews;
            List<Document> recentOrders, topProducts;

            @Override
            protected Void doInBackground() {
                try {
                    users    = userService.getTotalUsers();
                    cats     = categoryService.getTotalCategories();
                    prods    = productService.getTotalProducts();
                    orders   = orderService.getTotalOrders();
                    payments = paymentService.getTotalPayments();
                    reviews  = reviewService.getTotalReviews();

                    recentOrders = reportService.getOrdersWithUserInfo();
                    topProducts  = reportService.getTopSellingProducts();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return null;
            }

            @Override
            protected void done() {
                // Update stat cards
                lblUsers.setText(String.valueOf(users));
                lblCategories.setText(String.valueOf(cats));
                lblProducts.setText(String.valueOf(prods));
                lblOrders.setText(String.valueOf(orders));
                lblPayments.setText(String.valueOf(payments));
                lblReviews.setText(String.valueOf(reviews));

                // Update recent orders table (last 8)
                recentOrdersModel.setRowCount(0);
                if (recentOrders != null) {
                    int limit = Math.min(8, recentOrders.size());
                    for (int i = 0; i < limit; i++) {
                        Document doc = recentOrders.get(i);
                        recentOrdersModel.addRow(new Object[]{
                                doc.getString("userName") != null
                                        ? doc.getString("userName") : "Unknown",
                                String.format("$%.2f",
                                        doc.getDouble("totalAmount") != null
                                                ? doc.getDouble("totalAmount") : 0.0),
                                doc.getString("status"),
                                doc.getDate("orderedAt") != null
                                        ? new java.text.SimpleDateFormat("MMM dd, yyyy")
                                        .format(doc.getDate("orderedAt"))
                                        : "—"
                        });
                    }
                }

                // Update top products table
                topProductsModel.setRowCount(0);
                if (topProducts != null) {
                    for (Document doc : topProducts) {
                        topProductsModel.addRow(new Object[]{
                                doc.getString("productName"),
                                doc.getInteger("totalSold") != null
                                        ? doc.getInteger("totalSold") : 0,
                                String.format("$%.2f",
                                        doc.getDouble("totalRevenue") != null
                                                ? doc.getDouble("totalRevenue") : 0.0)
                        });
                    }
                }
            }
        };
        worker.execute();
    }

    // ─────────────────────────────────────────
    // STATUS CELL RENDERER (coloured badges)
    // ─────────────────────────────────────────
    private static class StatusRenderer extends JLabel
            implements javax.swing.table.TableCellRenderer {

        public StatusRenderer() {
            setOpaque(true);
            setHorizontalAlignment(CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {

            String status = value != null ? value.toString() : "";
            setText(status);
            setFont(UIConstants.FONT_SMALL);
            setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

            if (isSelected) {
                setBackground(UIConstants.PRIMARY_LIGHT);
                setForeground(UIConstants.TEXT_PRIMARY);
                return this;
            }

            switch (status) {
                case "Delivered"  -> {
                    setBackground(new Color(220, 252, 231));
                    setForeground(new Color(21, 128, 61)); }
                case "Pending"    -> {
                    setBackground(new Color(254, 249, 195));
                    setForeground(new Color(161, 98, 7)); }
                case "Processing" -> {
                    setBackground(new Color(219, 234, 254));
                    setForeground(new Color(29, 78, 216)); }
                case "Shipped"    -> {
                    setBackground(new Color(237, 233, 254));
                    setForeground(new Color(109, 40, 217)); }
                case "Cancelled"  -> {
                    setBackground(new Color(254, 226, 226));
                    setForeground(new Color(185, 28, 28)); }
                default           -> {
                    setBackground(row % 2 == 0
                            ? Color.WHITE : UIConstants.TABLE_ROW_ALT);
                    setForeground(UIConstants.TEXT_PRIMARY); }
            }
            return this;
        }
    }
}