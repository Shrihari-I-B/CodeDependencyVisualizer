package com.depviz.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Vertical floating toolbar with icon buttons on the left side.
 * Each button has hover highlight and tooltip.
 */
public class FloatingToolbar extends JPanel {

    private static final int BTN_SIZE = 36;
    private static final int PADDING = 6;
    private static final int GAP = 2;
    private static final int ARC = 16;

    public FloatingToolbar() {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
    }

    /**
     * Add a tool button with an icon character and tooltip.
     */
    public void addToolButton(String icon, String tooltip, ActionListener action) {
        ToolButton btn = new ToolButton(icon, tooltip);
        btn.addActionListener(action);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(btn);
        add(Box.createVerticalStrut(GAP));
    }

    /**
     * Add a visual separator line.
     */
    public void addSeparator() {
        JPanel sep = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(new Color(60, 60, 65, 120));
                g2.fillRoundRect(6, 2, getWidth() - 12, 1, 2, 2);
            }
        };
        sep.setOpaque(false);
        sep.setMaximumSize(new Dimension(BTN_SIZE, 6));
        sep.setPreferredSize(new Dimension(BTN_SIZE, 6));
        sep.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(sep);
        add(Box.createVerticalStrut(GAP));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Theme.paintFloatingPanel(g2, 0, 0, getWidth() - 1, getHeight() - 1, ARC);
        g2.dispose();
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(BTN_SIZE + 2 * PADDING, d.height);
    }

    // ===== Inner class: Individual tool button =====
    private static class ToolButton extends JButton {
        private boolean isHovered = false;
        private final String icon;

        ToolButton(String icon, String tooltip) {
            this.icon = icon;
            setToolTipText(tooltip);
            setPreferredSize(new Dimension(BTN_SIZE, BTN_SIZE));
            setMaximumSize(new Dimension(BTN_SIZE, BTN_SIZE));
            setMinimumSize(new Dimension(BTN_SIZE, BTN_SIZE));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    isHovered = true;
                    repaint();
                }
                @Override
                public void mouseExited(MouseEvent e) {
                    isHovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);

            int w = getWidth(), h = getHeight();

            if (isHovered) {
                g2.setColor(Theme.BTN_HOVER);
                g2.fillRoundRect(2, 2, w - 4, h - 4, 10, 10);
            }

            g2.setColor(isHovered ? Theme.TEXT_WHITE : Theme.TEXT_SECONDARY);
            int cx = w / 2;
            int cy = h / 2;
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            switch (icon) {
                case "open":
                    g2.drawRoundRect(cx - 7, cy - 5, 14, 10, 2, 2);
                    g2.drawLine(cx - 7, cy - 1, cx + 7, cy - 1);
                    g2.drawLine(cx - 3, cy - 5, cx - 1, cy - 1);
                    break;
                case "play":
                    int[] px = {cx - 3, cx - 3, cx + 5};
                    int[] py = {cy - 5, cy + 5, cy};
                    g2.fillPolygon(px, py, 3);
                    break;
                case "grid":
                    g2.drawRect(cx - 6, cy - 6, 4, 4);
                    g2.drawRect(cx + 2, cy - 6, 4, 4);
                    g2.drawRect(cx - 6, cy + 2, 4, 4);
                    g2.drawRect(cx + 2, cy + 2, 4, 4);
                    break;
                case "focus":
                    g2.drawOval(cx - 5, cy - 5, 10, 10);
                    g2.drawLine(cx, cy - 1, cx, cy + 1);
                    g2.drawLine(cx - 1, cy, cx + 1, cy);
                    g2.drawLine(cx, cy - 7, cx, cy - 5);
                    g2.drawLine(cx, cy + 5, cx, cy + 7);
                    g2.drawLine(cx - 7, cy, cx - 5, cy);
                    g2.drawLine(cx + 5, cy, cx + 7, cy);
                    break;
                case "reset":
                    g2.drawArc(cx - 6, cy - 6, 12, 12, 45, 270);
                    int[] ax = {cx + 2, cx + 6, cx + 6};
                    int[] ay = {cy - 6, cy - 6, cy - 2};
                    g2.drawPolyline(ax, ay, 3);
                    break;
                case "fit":
                    g2.drawLine(cx - 6, cy - 2, cx - 6, cy - 6);
                    g2.drawLine(cx - 6, cy - 6, cx - 2, cy - 6);
                    g2.drawLine(cx + 6, cy - 2, cx + 6, cy - 6);
                    g2.drawLine(cx + 6, cy - 6, cx + 2, cy - 6);
                    g2.drawLine(cx - 6, cy + 2, cx - 6, cy + 6);
                    g2.drawLine(cx - 6, cy + 6, cx - 2, cy + 6);
                    g2.drawLine(cx + 6, cy + 2, cx + 6, cy + 6);
                    g2.drawLine(cx + 6, cy + 6, cx + 2, cy + 6);
                    break;
                case "png":
                case "svg":
                default:
                    g2.setFont(Theme.FONT_SMALL.deriveFont(Font.BOLD, 10f));
                    FontMetrics fm = g2.getFontMetrics();
                    String text = icon.equals("png") || icon.equals("svg") ? icon.toUpperCase() : "?";
                    int tx = (w - fm.stringWidth(text)) / 2;
                    int ty = (h + fm.getAscent() - fm.getDescent()) / 2;
                    g2.drawString(text, tx, ty);
                    break;
            }

            g2.dispose();
        }
    }
}
