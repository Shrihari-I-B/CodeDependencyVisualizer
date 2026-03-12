package com.depviz.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Pill-shaped mode toggle at the top center of the window.
 * Switches between Graph View and Sequential View.
 */
public class ModeSwitch extends JPanel {

    private boolean isGraphMode = true;
    private boolean hoverLeft = false;
    private boolean hoverRight = false;
    private ModeChangeListener listener;

    private static final int PILL_W = 300;
    private static final int PILL_H = 36;
    private static final int ARC = 36;

    public interface ModeChangeListener {
        void onModeChanged(boolean isGraphMode);
    }

    public ModeSwitch() {
        setOpaque(false);
        setPreferredSize(new Dimension(PILL_W + 20, PILL_H + 16));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int localX = e.getX() - 10;
                if (localX >= 0 && localX < PILL_W / 2) {
                    if (!isGraphMode) {
                        isGraphMode = true;
                        if (listener != null) listener.onModeChanged(true);
                        repaint();
                    }
                } else if (localX >= PILL_W / 2 && localX < PILL_W) {
                    if (isGraphMode) {
                        isGraphMode = false;
                        if (listener != null) listener.onModeChanged(false);
                        repaint();
                    }
                }
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int localX = e.getX() - 10;
                boolean newLeft = localX >= 0 && localX < PILL_W / 2;
                boolean newRight = localX >= PILL_W / 2 && localX < PILL_W;
                if (newLeft != hoverLeft || newRight != hoverRight) {
                    hoverLeft = newLeft;
                    hoverRight = newRight;
                    setCursor(hoverLeft || hoverRight ?
                        Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) :
                        Cursor.getDefaultCursor());
                    repaint();
                }
            }
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                hoverLeft = false;
                hoverRight = false;
                setCursor(Cursor.getDefaultCursor());
                repaint();
            }
        });
    }

    public void setModeChangeListener(ModeChangeListener listener) {
        this.listener = listener;
    }

    public boolean isGraphMode() { return isGraphMode; }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);

        int x = 10, y = 8;

        // Shadow
        g2.setColor(new Color(0, 0, 0, 80));
        g2.fillRoundRect(x + 1, y + 2, PILL_W, PILL_H, ARC, ARC);

        // Container background
        g2.setColor(Theme.MODE_SWITCH_BG);
        g2.fillRoundRect(x, y, PILL_W, PILL_H, ARC, ARC);

        // Border
        g2.setColor(Theme.MODE_SWITCH_BORDER);
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(x, y, PILL_W, PILL_H, ARC, ARC);

        int halfW = PILL_W / 2;
        int inset = 3;

        // Active indicator (filled rounded rect behind selected option)
        if (isGraphMode) {
            g2.setColor(Theme.MODE_SWITCH_ACTIVE);
            g2.fillRoundRect(x + inset, y + inset, halfW - inset, PILL_H - 2 * inset, ARC - 4, ARC - 4);
        } else {
            g2.setColor(Theme.MODE_SWITCH_ACTIVE);
            g2.fillRoundRect(x + halfW, y + inset, halfW - inset, PILL_H - 2 * inset, ARC - 4, ARC - 4);
        }

        // Hover effect on inactive side
        if (hoverLeft && !isGraphMode) {
            g2.setColor(Theme.MODE_SWITCH_HOVER);
            g2.fillRoundRect(x + inset, y + inset, halfW - inset, PILL_H - 2 * inset, ARC - 4, ARC - 4);
        }
        if (hoverRight && isGraphMode) {
            g2.setColor(Theme.MODE_SWITCH_HOVER);
            g2.fillRoundRect(x + halfW, y + inset, halfW - inset, PILL_H - 2 * inset, ARC - 4, ARC - 4);
        }

        // Text labels
        g2.setFont(Theme.FONT_MODE);
        FontMetrics fm = g2.getFontMetrics();

        // Left: "Graph View"
        String leftText = "Graph View";
        g2.setColor(isGraphMode ? Theme.TEXT_WHITE : Theme.TEXT_SECONDARY);
        int ltx = x + (halfW - fm.stringWidth(leftText)) / 2;
        int lty = y + (PILL_H + fm.getAscent() - fm.getDescent()) / 2;
        g2.drawString(leftText, ltx, lty);

        // Right: "Sequential View"
        String rightText = "Sequential View";
        g2.setColor(!isGraphMode ? Theme.TEXT_WHITE : Theme.TEXT_SECONDARY);
        int rtx = x + halfW + (halfW - fm.stringWidth(rightText)) / 2;
        g2.drawString(rightText, rtx, lty);

        g2.dispose();
    }
}
