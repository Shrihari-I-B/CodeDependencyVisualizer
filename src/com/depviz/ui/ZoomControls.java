package com.depviz.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Floating zoom control buttons: +, −, and reset.
 */
public class ZoomControls extends JPanel {

    private static final int BTN_SIZE = 32;
    private static final int ARC = 12;

    public ZoomControls() {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
    }

    public void setActions(ActionListener zoomIn, ActionListener zoomOut, ActionListener reset) {
        removeAll();

        addZoomButton("+", "Zoom In", zoomIn);
        add(Box.createVerticalStrut(1));
        addZoomButton("\u2212", "Zoom Out", zoomOut);
        add(Box.createVerticalStrut(1));
        addZoomButton("\u25CB", "Reset Zoom", reset);

        revalidate();
    }

    private void addZoomButton(String icon, String tooltip, ActionListener action) {
        JButton btn = new JButton() {
            boolean hovered = false;
            {
                setPreferredSize(new Dimension(BTN_SIZE, BTN_SIZE));
                setMaximumSize(new Dimension(BTN_SIZE, BTN_SIZE));
                setContentAreaFilled(false);
                setBorderPainted(false);
                setFocusPainted(false);
                setOpaque(false);
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                setToolTipText(tooltip);

                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                    public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);

                if (hovered) {
                    g2.setColor(Theme.BTN_HOVER);
                    g2.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 8, 8);
                }

                g2.setFont(Theme.FONT_BOLD);
                g2.setColor(hovered ? Theme.TEXT_WHITE : Theme.TEXT_SECONDARY);
                FontMetrics fm = g2.getFontMetrics();
                int tx = (getWidth() - fm.stringWidth(icon)) / 2;
                int ty = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(icon, tx, ty);

                g2.dispose();
            }
        };
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.addActionListener(action);
        add(btn);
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
        return new Dimension(BTN_SIZE + 10, 3 * BTN_SIZE + 12);
    }
}
