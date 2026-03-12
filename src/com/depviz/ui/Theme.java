package com.depviz.ui;

import java.awt.*;

/**
 * Modern dark theme constants for the entire application.
 * Inspired by professional architecture graph viewers.
 */
public class Theme {

    // ===== Core Background =====
    public static final Color BG_CANVAS = new Color(15, 15, 15);       // #0f0f0f
    public static final Color BG_DARK = new Color(15, 15, 15);
    public static final Color BG_PANEL = new Color(20, 20, 22);
    public static final Color BG_TOOLBAR = new Color(26, 26, 26);      // #1a1a1a
    public static final Color BG_SIDEBAR = new Color(20, 20, 22);
    public static final Color BG_STATUS = new Color(26, 26, 26);

    // ===== Floating widget backgrounds =====
    public static final Color FLOATING_BG = new Color(26, 26, 28, 230);
    public static final Color FLOATING_BORDER = new Color(50, 50, 54, 180);
    public static final Color FLOATING_SHADOW = new Color(0, 0, 0, 120);

    // ===== Text colors =====
    public static final Color TEXT_PRIMARY = new Color(220, 220, 220);
    public static final Color TEXT_SECONDARY = new Color(120, 120, 125);
    public static final Color TEXT_WHITE = new Color(255, 255, 255);
    public static final Color TEXT_ACCENT = new Color(100, 170, 255);
    public static final Color TEXT_DIM = new Color(80, 80, 85);

    // ===== Node colors (with glow) =====
    public static final Color NODE_CLASS = new Color(30, 55, 90);
    public static final Color NODE_CLASS_BORDER = new Color(60, 130, 220);
    public static final Color NODE_INTERFACE = new Color(70, 25, 90);
    public static final Color NODE_INTERFACE_BORDER = new Color(160, 80, 210);
    public static final Color NODE_FILE = new Color(25, 75, 50);
    public static final Color NODE_FILE_BORDER = new Color(60, 190, 120);

    // ===== Edge colors =====
    public static final Color EDGE_DEFAULT = new Color(170, 170, 170, 100);  // #aaaaaa
    public static final Color EDGE_HIGHLIGHT = new Color(100, 180, 255, 200);
    public static final Color EDGE_ARROW = new Color(170, 170, 170);

    // ===== Accent / interactive =====
    public static final Color ACCENT = new Color(70, 150, 255);
    public static final Color HOVER_GLOW = new Color(70, 150, 255, 50);
    public static final Color SELECTION = new Color(70, 150, 255, 80);
    public static final Color NODE_SHADOW = new Color(0, 0, 0, 100);

    // ===== Mode switch =====
    public static final Color MODE_SWITCH_BG = new Color(32, 32, 35, 230);
    public static final Color MODE_SWITCH_ACTIVE = new Color(55, 55, 60);
    public static final Color MODE_SWITCH_HOVER = new Color(45, 45, 50);
    public static final Color MODE_SWITCH_BORDER = new Color(60, 60, 65, 200);

    // ===== Cluster colors (vibrant) =====
    public static final Color[] CLUSTER_COLORS = {
        new Color(40, 60, 140, 35),    // Blue
        new Color(140, 40, 40, 35),    // Red
        new Color(30, 120, 70, 35),    // Green
        new Color(40, 110, 140, 35),   // Teal
        new Color(150, 100, 30, 35),   // Orange
        new Color(100, 40, 130, 35),   // Purple
        new Color(130, 120, 30, 35),   // Yellow
        new Color(150, 50, 80, 35),    // Pink
    };

    public static final Color[] CLUSTER_BORDERS = {
        new Color(60, 100, 220, 60),
        new Color(220, 70, 70, 60),
        new Color(50, 200, 110, 60),
        new Color(60, 180, 220, 60),
        new Color(220, 160, 50, 60),
        new Color(160, 80, 220, 60),
        new Color(200, 190, 50, 60),
        new Color(220, 80, 120, 60),
    };

    // ===== Button colors =====
    public static final Color BTN_BG = new Color(38, 38, 42);
    public static final Color BTN_HOVER = new Color(50, 50, 56);
    public static final Color BTN_ACTIVE = new Color(55, 55, 62);

    // ===== Grid =====
    public static final Color GRID_DOT = new Color(30, 30, 32);       // #1e1e1e dots
    public static final Color GRID_LINE = new Color(30, 30, 32);

    // ===== Minimap =====
    public static final Color MINIMAP_BG = new Color(20, 20, 22, 220);
    public static final Color MINIMAP_VIEWPORT = new Color(70, 150, 255, 60);
    public static final Color MINIMAP_VIEWPORT_BORDER = new Color(70, 150, 255, 150);
    public static final Color MINIMAP_NODE = new Color(100, 170, 255, 150);

    // ===== Fonts =====
    public static final Font FONT_MAIN = createFont("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD = createFont("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL = createFont("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_TINY = createFont("Segoe UI", Font.PLAIN, 10);
    public static final Font FONT_TITLE = createFont("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_NODE = createFont("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_NODE_SUB = createFont("Segoe UI", Font.PLAIN, 10);
    public static final Font FONT_STATUS = createFont("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_MODE = createFont("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_ICON = createFont("Segoe UI", Font.PLAIN, 16);

    private static Font createFont(String name, int style, int size) {
        Font font = new Font(name, style, size);
        if (!font.getFamily().equalsIgnoreCase(name)) {
            font = new Font("SansSerif", style, size);
        }
        return font;
    }

    /**
     * Draw a rounded floating panel background with shadow.
     */
    public static void paintFloatingPanel(Graphics2D g2, int x, int y, int w, int h, int arc) {
        // Shadow
        g2.setColor(FLOATING_SHADOW);
        g2.fillRoundRect(x + 2, y + 2, w, h, arc, arc);
        // Background
        g2.setColor(FLOATING_BG);
        g2.fillRoundRect(x, y, w, h, arc, arc);
        // Border
        g2.setColor(FLOATING_BORDER);
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(x, y, w, h, arc, arc);
    }
}
