package com.shop.util;

import java.awt.*;

public class UIConstants {

    // ─────────────────────────────────────────
    // COLOR PALETTE
    // ─────────────────────────────────────────
    public static final Color PRIMARY        = new Color(37,  99,  235); // Blue
    public static final Color PRIMARY_DARK   = new Color(29,  78,  216);
    public static final Color PRIMARY_LIGHT  = new Color(219, 234, 254);
    public static final Color SECONDARY      = new Color(15,  23,  42);  // Dark Navy
    public static final Color SIDEBAR_BG     = new Color(15,  23,  42);
    public static final Color SIDEBAR_HOVER  = new Color(30,  41,  59);
    public static final Color SIDEBAR_ACTIVE = new Color(37,  99,  235);
    public static final Color CONTENT_BG     = new Color(248, 250, 252);
    public static final Color CARD_BG        = Color.WHITE;
    public static final Color CARD_BORDER    = new Color(226, 232, 240);
    public static final Color TEXT_PRIMARY   = new Color(15,  23,  42);
    public static final Color TEXT_SECONDARY = new Color(100, 116, 139);
    public static final Color TEXT_LIGHT     = new Color(248, 250, 252);
    public static final Color SUCCESS        = new Color(34,  197, 94);
    public static final Color WARNING        = new Color(234, 179, 8);
    public static final Color DANGER         = new Color(239, 68,  68);
    public static final Color INFO           = new Color(59,  130, 246);
    public static final Color TABLE_HEADER   = new Color(241, 245, 249);
    public static final Color TABLE_ROW_ALT  = new Color(248, 250, 252);
    public static final Color DIVIDER        = new Color(226, 232, 240);

    // Stat card accent colors
    public static final Color STAT_BLUE      = new Color(37,  99,  235);
    public static final Color STAT_GREEN     = new Color(22,  163, 74);
    public static final Color STAT_PURPLE    = new Color(124, 58,  237);
    public static final Color STAT_ORANGE    = new Color(234, 88,  12);
    public static final Color STAT_PINK      = new Color(219, 39,  119);
    public static final Color STAT_TEAL      = new Color(13,  148, 136);

    // ─────────────────────────────────────────
    // FONTS
    // ─────────────────────────────────────────
    public static final Font FONT_TITLE      = new Font("Segoe UI", Font.BOLD,  22);
    public static final Font FONT_SUBTITLE   = new Font("Segoe UI", Font.BOLD,  16);
    public static final Font FONT_BODY       = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL      = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_BOLD       = new Font("Segoe UI", Font.BOLD,  13);
    public static final Font FONT_NAV        = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_NAV_BOLD   = new Font("Segoe UI", Font.BOLD,  13);
    public static final Font FONT_STAT_NUM   = new Font("Segoe UI", Font.BOLD,  28);
    public static final Font FONT_STAT_LABEL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_BUTTON     = new Font("Segoe UI", Font.BOLD,  12);
    public static final Font FONT_TABLE_HEAD = new Font("Segoe UI", Font.BOLD,  12);
    public static final Font FONT_TABLE_BODY = new Font("Segoe UI", Font.PLAIN, 12);

    // ─────────────────────────────────────────
    // DIMENSIONS
    // ─────────────────────────────────────────
    public static final int SIDEBAR_WIDTH    = 220;
    public static final int TOPBAR_HEIGHT    = 60;
    public static final int CARD_RADIUS      = 12;
    public static final int BTN_RADIUS       = 8;
    public static final int TABLE_ROW_HEIGHT = 36;

    // ─────────────────────────────────────────
    // BUTTON SIZES
    // ─────────────────────────────────────────
    public static final Dimension BTN_PRIMARY_SIZE = new Dimension(110, 34);
    public static final Dimension BTN_DANGER_SIZE  = new Dimension(90,  34);
    public static final Dimension BTN_DEFAULT_SIZE = new Dimension(100, 34);

    // Private constructor
    private UIConstants() {}
}