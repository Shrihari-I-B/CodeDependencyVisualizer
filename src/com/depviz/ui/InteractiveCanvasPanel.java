package com.depviz.ui;

import javax.swing.*;
import java.awt.*;

/**
 * Base class for interactive graph visualization canvases.
 * Handles common functionality like zoom, pan, animation, grid drawing, and export.
 */
public abstract class InteractiveCanvasPanel extends JPanel {
    
    protected double zoom = 1.0;
    protected double panX = 0, panY = 0;
    protected Point lastPanPoint;
    protected boolean isPanning = false;

    protected boolean showGrid = true;
    protected String hoveredNode = null;
    protected String selectedNode = null;

    protected float animationProgress = 0f;
    protected Timer animTimer;

    protected NodeSelectionListener selectionListener;
    protected ViewChangeListener viewChangeListener;

    public interface NodeSelectionListener { void onNodeSelected(String nodeName); }
    public interface ViewChangeListener { void onViewChanged(double zoom, double panX, double panY, int w, int h); }

    public InteractiveCanvasPanel() {
        setBackground(Theme.BG_CANVAS);
        
        addMouseWheelListener(e -> {
            double oldZoom = zoom;
            zoom = e.getWheelRotation() < 0 ? Math.min(zoom * 1.12, 5.0) : Math.max(zoom / 1.12, 0.15);
            Point mouse = e.getPoint();
            panX = mouse.x - (mouse.x - panX) * (zoom / oldZoom);
            panY = mouse.y - (mouse.y - panY) * (zoom / oldZoom);
            fireViewChanged();
            repaint();
        });
    }

    protected void startAnimation() {
        animationProgress = 0f;
        if (animTimer != null) animTimer.stop();
        animTimer = new Timer(16, e -> {
            animationProgress += 0.035f;
            if (animationProgress >= 1.0f) { 
                animationProgress = 1.0f; 
                ((Timer) e.getSource()).stop(); 
            }
            repaint();
        });
        animTimer.start();
    }

    public void setSelectionListener(NodeSelectionListener l) { this.selectionListener = l; }
    public void setViewChangeListener(ViewChangeListener l) { this.viewChangeListener = l; }

    protected void fireViewChanged() {
        if (viewChangeListener != null) viewChangeListener.onViewChanged(zoom, panX, panY, getWidth(), getHeight());
    }

    // ===== Public API =====
    public void zoomIn() {
        double oldZoom = zoom; zoom = Math.min(zoom * 1.3, 5.0);
        panX = getWidth() / 2.0 - (getWidth() / 2.0 - panX) * (zoom / oldZoom);
        panY = getHeight() / 2.0 - (getHeight() / 2.0 - panY) * (zoom / oldZoom);
        fireViewChanged(); repaint();
    }

    public void zoomOut() {
        double oldZoom = zoom; zoom = Math.max(zoom / 1.3, 0.15);
        panX = getWidth() / 2.0 - (getWidth() / 2.0 - panX) * (zoom / oldZoom);
        panY = getHeight() / 2.0 - (getHeight() / 2.0 - panY) * (zoom / oldZoom);
        fireViewChanged(); repaint();
    }

    public void resetZoom() { zoom = 1.0; panX = 0; panY = 0; fireViewChanged(); repaint(); }
    public abstract void zoomToFit();
    public void toggleGrid() { showGrid = !showGrid; repaint(); }
    public abstract void focusNode();
    public abstract void resetLayout();
    
    public void selectNode(String name) { this.selectedNode = name; repaint(); }

    protected Point screenToWorld(Point screen) {
        return new Point((int) ((screen.x - panX) / zoom), (int) ((screen.y - panY) / zoom));
    }

    protected abstract String getNodeAt(Point wp);

    protected void drawDottedGrid(Graphics2D g2) {
        int w = getWidth(), h = getHeight(), spacing = 24;
        g2.setColor(Theme.GRID_DOT);
        for (int x = 0; x < w; x += spacing) {
            for (int y = 0; y < h; y += spacing) g2.fillOval(x, y, 2, 2);
        }
    }

    protected void drawEmptyState(Graphics2D g2, String msg, String subMsg) {
        g2.setFont(Theme.FONT_TITLE);
        g2.setColor(Theme.TEXT_DIM);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(msg, (getWidth() - fm.stringWidth(msg)) / 2, getHeight() / 2 - (subMsg != null ? 10 : 0));
        if (subMsg != null) {
            g2.setFont(Theme.FONT_SMALL);
            fm = g2.getFontMetrics();
            g2.drawString(subMsg, (getWidth() - fm.stringWidth(subMsg)) / 2, getHeight() / 2 + 15);
        }
    }

    protected float easeOutCubic(float x) { return 1 - (float) Math.pow(1 - x, 3); }

    public double getZoom() { return zoom; }
    public double getPanX() { return panX; }
    public double getPanY() { return panY; }
    public void setPanPosition(double px, double py) { this.panX = px; this.panY = py; fireViewChanged(); repaint(); }

    public java.awt.image.BufferedImage renderToImage(int w, int h) {
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(w, h, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
        g2.setColor(Theme.BG_CANVAS);
        g2.fillRect(0, 0, w, h);
        if (showGrid) drawDottedGrid(g2);
        
        double oz = zoom, opx = panX, opy = panY;
        prepareImageExportParams();
        
        g2.translate(panX, panY);
        g2.scale(zoom, zoom);
        drawExportContent(g2);
        
        zoom = oz; panX = opx; panY = opy;
        g2.dispose();
        return img;
    }

    protected abstract void prepareImageExportParams();
    protected abstract void drawExportContent(Graphics2D g2);
}
