package com.shop.ui;

import com.shop.service.ReportService;
import com.shop.util.UIConstants;
import com.shop.util.UIUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import org.bson.Document;

public class ReportPanel extends JPanel {

    private final ReportService reportService = new ReportService();

    // Table models for each report
    private DefaultTableModel revenueModel;
    private DefaultTableModel ordersPerUserModel;
    private DefaultTableModel ratingsModel;
    private DefaultTableModel topProductsModel;
    private DefaultTableModel ordersWithUserModel;
    private DefaultTableModel reviewsDetailModel;

    // Summary labels
    private JLabel lblTotalRevenue;
    private JLabel lblTotalOrders;
    private JLabel lblAvgRating;
    private JLabel lblTopProduct;

    public ReportPanel() {
        setBackground(UIConstants.CONTENT_BG);
        setLayout(new BorderLayout());
        build();
        loadAllReports();
    }

    // ─────────────────────────────────────────
    // BUILD
    // ─────────────────────────────────────────
    private void build() {
        add(buildTopBar(),    BorderLayout.NORTH);
        add(buildContent(),   BorderLayout.CENTER);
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
                "📊  Reports & Analytics",
                UIConstants.FONT_TITLE, UIConstants.TEXT_PRIMARY);
        bar.add(title, BorderLayout.WEST);

        JButton btnRefresh = UIUtils.primaryButton("⟳  Refresh All");
        btnRefresh.addActionListener(e -> loadAllReports());
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        right.add(btnRefresh);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    // ─────────────────────────────────────────
    // MAIN CONTENT — tabbed pane
    // ─────────────────────────────────────────
    private JPanel buildContent() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UIConstants.CONTENT_BG);
        wrapper.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UIConstants.FONT_BOLD);
        tabs.setBackground(Color.WHITE);

        // ── Tab 1: Summary KPIs ───────────────
        tabs.addTab("📈  Summary",      buildSummaryTab());

        // ── Tab 2: Total Revenue ──────────────
        tabs.addTab("💰  Revenue",       buildRevenueTab());

        // ── Tab 3: Orders Per User ────────────
        tabs.addTab("👤  Orders/User",   buildOrdersPerUserTab());

        // ── Tab 4: Product Ratings ────────────
        tabs.addTab("⭐  Ratings",       buildRatingsTab());

        // ── Tab 5: Top Products ───────────────
        tabs.addTab("🏆  Top Products",  buildTopProductsTab());

        // ── Tab 6: Orders with User Info ──────
        tabs.addTab("📋  Order Details", buildOrdersWithUserTab());

        // ── Tab 7: Reviews with Details ───────
        tabs.addTab("💬  Review Details",buildReviewsDetailTab());

        wrapper.add(tabs, BorderLayout.CENTER);
        return wrapper;
    }

    // ─────────────────────────────────────────
    // TAB 1 — SUMMARY KPI CARDS
    // ─────────────────────────────────────────
    private JPanel buildSummaryTab() {
        JPanel tab = new JPanel(new BorderLayout());
        tab.setBackground(UIConstants.CONTENT_BG);
        tab.setBorder(BorderFactory.createEmptyBorder(24, 16, 16, 16));

        // KPI cards row
        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 16, 0));
        kpiRow.setOpaque(false);
        kpiRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        lblTotalRevenue = kpiLabel("$0.00");
        lblTotalOrders  = kpiLabel("0");
        lblAvgRating    = kpiLabel("0.0 ★");
        lblTopProduct   = kpiLabel("—");

        kpiRow.add(buildKpiCard("💰  Total Revenue",
                lblTotalRevenue, UIConstants.STAT_GREEN));
        kpiRow.add(buildKpiCard("📋  Total Orders",
                lblTotalOrders,  UIConstants.STAT_BLUE));
        kpiRow.add(buildKpiCard("⭐  Avg Rating",
                lblAvgRating,    UIConstants.WARNING));
        kpiRow.add(buildKpiCard("🏆  Top Product",
                lblTopProduct,   UIConstants.STAT_PURPLE));

        tab.add(kpiRow, BorderLayout.NORTH);

        // Hint text
        JPanel hint = new JPanel(new BorderLayout());
        hint.setOpaque(false);
        hint.setBorder(BorderFactory.createEmptyBorder(24, 4, 0, 4));
        JLabel hintLbl = UIUtils.createLabel(
                "Use the tabs above to explore detailed reports — " +
                        "Revenue, Orders, Ratings, Top Products, and more.",
                UIConstants.FONT_BODY, UIConstants.TEXT_SECONDARY);
        hint.add(hintLbl, BorderLayout.CENTER);
        tab.add(hint, BorderLayout.CENTER);

        return tab;
    }

    private JLabel kpiLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UIConstants.FONT_STAT_NUM);
        lbl.setForeground(UIConstants.TEXT_PRIMARY);
        return lbl;
    }

    private JPanel buildKpiCard(String title, JLabel valueLabel, Color accent) {
        UIUtils.RoundedPanel card =
                new UIUtils.RoundedPanel(UIConstants.CARD_RADIUS, Color.WHITE);
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                new UIUtils.RoundedBorder(UIConstants.CARD_RADIUS,
                        UIConstants.CARD_BORDER),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)));

        // Accent top bar
        JPanel accentBar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(accent);
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 4, 4);
            }
        };
        accentBar.setPreferredSize(new Dimension(0, 4));
        accentBar.setOpaque(false);
        card.add(accentBar, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.add(valueLabel);
        body.add(Box.createVerticalStrut(6));
        JLabel titleLbl = UIUtils.createLabel(
                title, UIConstants.FONT_STAT_LABEL,
                UIConstants.TEXT_SECONDARY);
        body.add(titleLbl);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    // ─────────────────────────────────────────
    // TAB 2 — TOTAL REVENUE BY STATUS
    // ─────────────────────────────────────────
    private JPanel buildRevenueTab() {
        revenueModel = UIUtils.createTableModel(new String[]{
                "Order Status", "Order Count", "Total Revenue"
        });
        return buildReportTab(
                "💰  Revenue by Order Status",
                "Groups all orders by status using $group aggregation " +
                        "and sums the totalAmount for each status.",
                revenueModel,
                new int[]{200, 140, 180}
        );
    }

    // ─────────────────────────────────────────
    // TAB 3 — ORDERS PER USER
    // ─────────────────────────────────────────
    private JPanel buildOrdersPerUserTab() {
        ordersPerUserModel = UIUtils.createTableModel(new String[]{
                "Customer Name", "Email", "Order Count", "Total Spent"
        });
        return buildReportTab(
                "👤  Orders Per Customer",
                "Uses $group + $lookup to join orders with users, " +
                        "showing how much each customer has spent.",
                ordersPerUserModel,
                new int[]{180, 200, 120, 140}
        );
    }

    // ─────────────────────────────────────────
    // TAB 4 — AVERAGE PRODUCT RATINGS
    // ─────────────────────────────────────────
    private JPanel buildRatingsTab() {
        ratingsModel = UIUtils.createTableModel(new String[]{
                "Product Name", "Brand", "Avg Rating", "Total Reviews"
        });
        return buildReportTab(
                "⭐  Average Product Ratings",
                "Uses $group on reviews + $lookup to products. " +
                        "Shows average rating and review count per product.",
                ratingsModel,
                new int[]{220, 140, 120, 130}
        );
    }

    // ─────────────────────────────────────────
    // TAB 5 — TOP SELLING PRODUCTS
    // ─────────────────────────────────────────
    private JPanel buildTopProductsTab() {
        topProductsModel = UIUtils.createTableModel(new String[]{
                "Product Name", "Units Sold", "Total Revenue"
        });
        return buildReportTab(
                "🏆  Top 10 Selling Products",
                "Uses $match (Delivered) + $unwind + $group + $sort + $limit. " +
                        "Shows top 10 products by units sold from delivered orders.",
                topProductsModel,
                new int[]{260, 130, 160}
        );
    }

    // ─────────────────────────────────────────
    // TAB 6 — ORDERS WITH USER INFO
    // ─────────────────────────────────────────
    private JPanel buildOrdersWithUserTab() {
        ordersWithUserModel = UIUtils.createTableModel(new String[]{
                "Customer Name", "Email", "Status", "Total", "Ordered At"
        });
        return buildReportTab(
                "📋  All Orders with Customer Info",
                "Uses $lookup (users) + $unwind + $project. " +
                        "Joins every order with its customer information.",
                ordersWithUserModel,
                new int[]{160, 200, 110, 100, 130}
        );
    }

    // ─────────────────────────────────────────
    // TAB 7 — REVIEWS WITH DETAILS
    // ─────────────────────────────────────────
    private JPanel buildReviewsDetailTab() {
        reviewsDetailModel = UIUtils.createTableModel(new String[]{
                "Customer", "Product", "Rating", "Comment", "Date"
        });
        return buildReportTab(
                "💬  Product Reviews with Customer & Product Info",
                "Uses double $lookup — joins reviews with users AND products. " +
                        "Shows reviewer name, product name, rating, and comment.",
                reviewsDetailModel,
                new int[]{140, 180, 80, 240, 120}
        );
    }

    // ─────────────────────────────────────────
    // GENERIC REPORT TAB BUILDER
    // ─────────────────────────────────────────
    private JPanel buildReportTab(String heading, String description,
                                  DefaultTableModel model, int[] colWidths) {
        JPanel tab = new JPanel(new BorderLayout(0, 12));
        tab.setBackground(UIConstants.CONTENT_BG);
        tab.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // Info header
        JPanel info = new JPanel(new BorderLayout(0, 4));
        info.setOpaque(false);
        JLabel headLbl = UIUtils.createLabel(
                heading, UIConstants.FONT_SUBTITLE, UIConstants.TEXT_PRIMARY);
        JLabel descLbl = UIUtils.createLabel(
                description, UIConstants.FONT_SMALL,
                UIConstants.TEXT_SECONDARY);
        info.add(headLbl, BorderLayout.NORTH);
        info.add(descLbl, BorderLayout.CENTER);
        tab.add(info, BorderLayout.NORTH);

        // Table card
        UIUtils.RoundedPanel card =
                new UIUtils.RoundedPanel(UIConstants.CARD_RADIUS, Color.WHITE);
        card.setLayout(new BorderLayout());
        card.setBorder(new UIUtils.RoundedBorder(
                UIConstants.CARD_RADIUS, UIConstants.CARD_BORDER));

        JTable table = new JTable(model);
        UIUtils.styleTable(table);

        // Apply column widths
        for (int i = 0; i < colWidths.length
                && i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i)
                    .setPreferredWidth(colWidths[i]);
        }

        // Star renderer for rating column in reviews tab
        if (model == ratingsModel) {
            table.getColumnModel().getColumn(2)
                    .setCellRenderer(new AvgRatingRenderer());
        }
        if (model == reviewsDetailModel) {
            table.getColumnModel().getColumn(2)
                    .setCellRenderer(new AvgRatingRenderer());
        }

        card.add(UIUtils.scrollPane(table), BorderLayout.CENTER);
        tab.add(card, BorderLayout.CENTER);

        return tab;
    }

    // ─────────────────────────────────────────
    // LOAD ALL REPORTS
    // ─────────────────────────────────────────
    public void loadAllReports() {
        SwingWorker<Void, Void> w = new SwingWorker<>() {

            List<Document> revenue, ordersPerUser, ratings,
                    topProducts, ordersWithUser, reviewsDetail;

            @Override
            protected Void doInBackground() {
                try {
                    revenue        = reportService.getTotalRevenue();
                    ordersPerUser  = reportService.getOrdersPerUser();
                    ratings        = reportService.getAverageProductRatings();
                    topProducts    = reportService.getTopSellingProducts();
                    ordersWithUser = reportService.getOrdersWithUserInfo();
                    reviewsDetail  = reportService.getReviewsWithDetails();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return null;
            }

            @Override
            protected void done() {
                populateRevenue(revenue);
                populateOrdersPerUser(ordersPerUser);
                populateRatings(ratings);
                populateTopProducts(topProducts);
                populateOrdersWithUser(ordersWithUser);
                populateReviewsDetail(reviewsDetail);
                updateKpis(revenue, ordersPerUser,
                        ratings, topProducts);
            }
        };
        w.execute();
    }

    // ─────────────────────────────────────────
    // POPULATE — Revenue
    // ─────────────────────────────────────────
    private void populateRevenue(List<Document> docs) {
        revenueModel.setRowCount(0);
        if (docs == null) return;
        for (Document d : docs) {
            revenueModel.addRow(new Object[]{
                    d.getString("_id"),
                    d.getInteger("orderCount",   0),
                    String.format("$%.2f",
                            safeDouble(d, "totalRevenue"))
            });
        }
    }

    // ─────────────────────────────────────────
    // POPULATE — Orders Per User
    // ─────────────────────────────────────────
    private void populateOrdersPerUser(List<Document> docs) {
        ordersPerUserModel.setRowCount(0);
        if (docs == null) return;
        for (Document d : docs) {
            ordersPerUserModel.addRow(new Object[]{
                    d.getString("userName"),
                    d.getString("email"),
                    d.getInteger("orderCount", 0),
                    String.format("$%.2f",
                            safeDouble(d, "totalSpent"))
            });
        }
    }

    // ─────────────────────────────────────────
    // POPULATE — Average Ratings
    // ─────────────────────────────────────────
    private void populateRatings(List<Document> docs) {
        ratingsModel.setRowCount(0);
        if (docs == null) return;
        for (Document d : docs) {
            ratingsModel.addRow(new Object[]{
                    d.getString("productName"),
                    d.getString("brand"),
                    safeDouble(d, "avgRating"),
                    d.getInteger("totalReviews", 0)
            });
        }
    }

    // ─────────────────────────────────────────
    // POPULATE — Top Selling Products
    // ─────────────────────────────────────────
    private void populateTopProducts(List<Document> docs) {
        topProductsModel.setRowCount(0);
        if (docs == null) return;
        for (Document d : docs) {
            topProductsModel.addRow(new Object[]{
                    d.getString("productName"),
                    d.getInteger("totalSold", 0),
                    String.format("$%.2f",
                            safeDouble(d, "totalRevenue"))
            });
        }
    }

    // ─────────────────────────────────────────
    // POPULATE — Orders with User Info
    // ─────────────────────────────────────────
    private void populateOrdersWithUser(List<Document> docs) {
        ordersWithUserModel.setRowCount(0);
        if (docs == null) return;
        java.text.SimpleDateFormat sdf =
                new java.text.SimpleDateFormat("MMM dd, yyyy");
        for (Document d : docs) {
            ordersWithUserModel.addRow(new Object[]{
                    d.getString("userName"),
                    d.getString("userEmail"),
                    d.getString("status"),
                    String.format("$%.2f",
                            safeDouble(d, "totalAmount")),
                    d.getDate("orderedAt") != null
                            ? sdf.format(d.getDate("orderedAt")) : "—"
            });
        }
    }

    // ─────────────────────────────────────────
    // POPULATE — Reviews Detail
    // ─────────────────────────────────────────
    private void populateReviewsDetail(List<Document> docs) {
        reviewsDetailModel.setRowCount(0);
        if (docs == null) return;
        java.text.SimpleDateFormat sdf =
                new java.text.SimpleDateFormat("MMM dd, yyyy");
        for (Document d : docs) {
            reviewsDetailModel.addRow(new Object[]{
                    d.getString("userName"),
                    d.getString("productName"),
                    d.getInteger("rating", 0),
                    d.getString("comment"),
                    d.getDate("createdAt") != null
                            ? sdf.format(d.getDate("createdAt")) : "—"
            });
        }
    }

    // ─────────────────────────────────────────
    // UPDATE KPI CARDS
    // ─────────────────────────────────────────
    private void updateKpis(List<Document> revenue,
                            List<Document> ordersPerUser,
                            List<Document> ratings,
                            List<Document> topProducts) {
        // Total revenue across all statuses
        if (revenue != null) {
            double total = revenue.stream()
                    .mapToDouble(d -> safeDouble(d, "totalRevenue"))
                    .sum();
            int orderCount = revenue.stream()
                    .mapToInt(d -> d.getInteger("orderCount", 0))
                    .sum();
            lblTotalRevenue.setText(String.format("$%.2f", total));
            lblTotalOrders.setText(String.valueOf(orderCount));
        }

        // Average rating across all products
        if (ratings != null && !ratings.isEmpty()) {
            double avgAll = ratings.stream()
                    .mapToDouble(d -> safeDouble(d, "avgRating"))
                    .average()
                    .orElse(0.0);
            lblAvgRating.setText(
                    String.format("%.1f ★", avgAll));
        }

        // Top product by units sold
        if (topProducts != null && !topProducts.isEmpty()) {
            String top = topProducts.get(0).getString("productName");
            // Truncate if too long
            if (top != null && top.length() > 14) {
                top = top.substring(0, 14) + "...";
            }
            lblTopProduct.setText(top != null ? top : "—");
        }
    }

    // ─────────────────────────────────────────
    // NULL-SAFE DOUBLE GETTER
    // ─────────────────────────────────────────
    private double safeDouble(Document doc, String key) {
        Object val = doc.get(key);
        if (val == null)               return 0.0;
        if (val instanceof Double d)   return d;
        if (val instanceof Integer i)  return i.doubleValue();
        if (val instanceof Long l)     return l.doubleValue();
        try { return Double.parseDouble(val.toString()); }
        catch (Exception e) { return 0.0; }
    }

    // ─────────────────────────────────────────
    // AVG RATING RENDERER (colour by score)
    // ─────────────────────────────────────────
    private static class AvgRatingRenderer
            extends JLabel
            implements javax.swing.table.TableCellRenderer {

        public AvgRatingRenderer() {
            setOpaque(true);
            setHorizontalAlignment(CENTER);
            setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int col) {

            double rating = 0;
            try { rating = Double.parseDouble(value.toString()); }
            catch (Exception ignored) {}

            // Build star display
            StringBuilder stars = new StringBuilder();
            int filled = (int) Math.round(rating);
            for (int i = 0; i < 5; i++) {
                stars.append(i < filled ? "★" : "☆");
            }
            setText(String.format("%.1f  %s", rating, stars));

            if (isSelected) {
                setBackground(UIConstants.PRIMARY_LIGHT);
                setForeground(UIConstants.TEXT_PRIMARY);
                return this;
            }

            // Colour by rating
            if (rating >= 4.0) {
                setForeground(new Color(21,  128, 61));
                setBackground(new Color(220, 252, 231));
            } else if (rating >= 3.0) {
                setForeground(new Color(161, 98,  7));
                setBackground(new Color(254, 249, 195));
            } else {
                setForeground(new Color(185, 28,  28));
                setBackground(new Color(254, 226, 226));
            }
            return this;
        }
    }
}