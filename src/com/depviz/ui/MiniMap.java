package com.depviz.ui;

import com.depviz.model.DependencyGraph;
import com.depviz.layout.GraphLayoutEngine;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.HashMap;

/**
 * Bottom-right minimap showing a bird's eye view of the graph.
 * Includes a draggable viewport rectangle for navigation.
 */
public class MiniMap extends JPanel {

    private static final int MAP_W = 180;
    private static final int MAP_H = 120;
    private static final int ARC = 12;

    private DependencyGraph graph;
    private HashMap<String, Point> nodePositions;
    private boolean isGraphMode = true;

    // Viewport info from the main panel
    private double viewZoom = 1.0;
    private double viewPanX = 0, viewPanY = 0;
    private int viewWidth = 900, viewHeight = 600;

    // Graph bounds
    private int graphMinX, graphMinY, graphMaxX, graphMaxY;
    private double scale = 1.0;
    private int offsetX, offsetY;

    private ViewportChangeListener vpListener;
    private boolean isDragging = false;

    public interface ViewportChangeListener {
        void onViewportChanged(double panX, double panY);
    }

    public MiniMap() {
        setOpaque(false);
        setPreferredSize(new Dimension(MAP_W + 16, MAP_H + 16));

        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                handleDrag(e.getPoint());
                isDragging = true;
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                isDragging = false;
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (isDragging) handleDrag(e.getPoint());
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    public void setViewportChangeListener(ViewportChangeListener l) {
        this.vpListener = l;
    }

    public void updateData(DependencyGraph graph, HashMap<String, Point> positions, boolean isGraphMode) {
        this.graph = graph;
        this.isGraphMode = isGraphMode;
        if (!isGraphMode && graph != null) {
            this.nodePositions = new HashMap<>();
            java.util.List<String> ordered = graph.topologicalSort();
            for (int i = 0; i < ordered.size(); i++) {
                this.nodePositions.put(ordered.get(i), new Point(i * 220 + 60 + 80, 60)); 
            }
        } else {
            this.nodePositions = positions;
        }
        computeBounds();
        repaint();
    }

    public void updateViewport(double zoom, double panX, double panY, int w, int h) {
        this.viewZoom = zoom;
        this.viewPanX = panX;
        this.viewPanY = panY;
        this.viewWidth = w;
        this.viewHeight = h;
        repaint();
    }

    private void computeBounds() {
        if (nodePositions == null || nodePositions.isEmpty()) return;

        int nw = GraphLayoutEngine.getNodeWidth();
        int nh = GraphLayoutEngine.getNodeHeight();
        graphMinX = Integer.MAX_VALUE;
        graphMinY = Integer.MAX_VALUE;
        graphMaxX = Integer.MIN_VALUE;
        graphMaxY = Integer.MIN_VALUE;

        for (Point p : nodePositions.values()) {
            graphMinX = Math.min(graphMinX, p.x - nw / 2);
            graphMinY = Math.min(graphMinY, p.y - nh / 2);
            graphMaxX = Math.max(graphMaxX, p.x + nw / 2);
            graphMaxY = Math.max(graphMaxY, p.y + nh / 2);
        }

        if (!isGraphMode && graph != null) {
            int totalArrows = 0;
            for (String node : graph.getAllNodes()) totalArrows += graph.getDependencies(node).size();
            graphMaxY = Math.max(graphMaxY, 60 + 46 + 50 + Math.max(totalArrows, 5) * 55 + 50);
        }

        int pad = 60;
        graphMinX -= pad;
        graphMinY -= pad;
        graphMaxX += pad;
        graphMaxY += pad;

        int gw = graphMaxX - graphMinX;
        int gh = graphMaxY - graphMinY;

        double sx = (double)(MAP_W - 16) / gw;
        double sy = (double)(MAP_H - 16) / gh;
        scale = Math.min(sx, sy);

        offsetX = 8 + (int)((MAP_W - 16 - gw * scale) / 2);
        offsetY = 8 + (int)((MAP_H - 16 - gh * scale) / 2);
    }

    private void handleDrag(Point p) {
        if (nodePositions == null || nodePositions.isEmpty() || vpListener == null) return;

        // Convert minimap click to graph world coordinates
        int mx = p.x - 8 - offsetX;
        int my = p.y - 8 - offsetY;

        double worldX = mx / scale + graphMinX;
        double worldY = my / scale + graphMinY;

        // Set pan so this world point is at center of viewport
        double newPanX = viewWidth / 2.0 - worldX * viewZoom;
        double newPanY = viewHeight / 2.0 - worldY * viewZoom;

        vpListener.onViewportChanged(newPanX, newPanY);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int px = 8, py = 8;

        // Panel background
        Theme.paintFloatingPanel(g2, px, py, MAP_W, MAP_H, ARC);

        if (nodePositions == null || nodePositions.isEmpty()) {
            g2.setFont(Theme.FONT_TINY);
            g2.setColor(Theme.TEXT_DIM);
            g2.drawString("No graph", px + MAP_W / 2 - 20, py + MAP_H / 2);
            g2.dispose();
            return;
        }

        // Clip to rounded rect
        g2.setClip(new java.awt.geom.RoundRectangle2D.Float(px + 1, py + 1, MAP_W - 2, MAP_H - 2, ARC, ARC));

        // Draw edges
        g2.setColor(new Color(80, 80, 85, 60));
        g2.setStroke(new BasicStroke(0.5f));
        if (graph != null) {
            if (isGraphMode) {
                for (String from : graph.getAllNodes()) {
                    Point fp = nodePositions.get(from);
                    if (fp == null) continue;
                    for (String to : graph.getDependencies(from)) {
                        Point tp = nodePositions.get(to);
                        if (tp == null) continue;
                        int x1 = px + offsetX + (int)((fp.x - graphMinX) * scale);
                        int y1 = py + offsetY + (int)((fp.y - graphMinY) * scale);
                        int x2 = px + offsetX + (int)((tp.x - graphMinX) * scale);
                        int y2 = py + offsetY + (int)((tp.y - graphMinY) * scale);
                        g2.drawLine(x1, y1, x2, y2);
                    }
                }
            } else {
                // Sequence View Lines
                int arrowY = py + offsetY + (int)((60 + 46 + 50 - graphMinY) * scale);
                for (String from : graph.topologicalSort()) {
                    for (String to : graph.getDependencies(from)) {
                        Point fp = nodePositions.get(from);
                        Point tp = nodePositions.get(to);
                        if (fp == null || tp == null) continue;
                        int x1 = px + offsetX + (int)((fp.x - graphMinX) * scale);
                        int x2 = px + offsetX + (int)((tp.x - graphMinX) * scale);
                        g2.drawLine(x1, arrowY, x2, arrowY);
                        arrowY += (int)(55 * scale);
                    }
                }
            }
        }

        // Draw nodes as small dots or lifelines
        g2.setColor(Theme.MINIMAP_NODE);
        if (isGraphMode) {
            for (Point p : nodePositions.values()) {
                int nx = px + offsetX + (int)((p.x - graphMinX) * scale);
                int ny = py + offsetY + (int)((p.y - graphMinY) * scale);
                g2.fillOval(nx - 2, ny - 2, 4, 4);
            }
        } else {
             for (Point p : nodePositions.values()) {
                int nx = px + offsetX + (int)((p.x - graphMinX) * scale);
                int ny1 = py + offsetY + (int)((p.y - graphMinY) * scale);
                int ny2 = py + offsetY + (int)((graphMaxY - 60 - graphMinY) * scale);
                g2.fillOval(nx - 2, ny1 - 2, 4, 4);
                g2.drawLine(nx, ny1 + 2, nx, ny2);
             }
        }

        // Draw viewport rectangle
        if (viewZoom > 0) {
            double vpWorldX = (0 - viewPanX) / viewZoom;
            double vpWorldY = (0 - viewPanY) / viewZoom;
            double vpWorldW = viewWidth / viewZoom;
            double vpWorldH = viewHeight / viewZoom;

            int rx = px + offsetX + (int)((vpWorldX - graphMinX) * scale);
            int ry = py + offsetY + (int)((vpWorldY - graphMinY) * scale);
            int rw = (int)(vpWorldW * scale);
            int rh = (int)(vpWorldH * scale);

            g2.setColor(Theme.MINIMAP_VIEWPORT);
            g2.fillRect(rx, ry, rw, rh);
            g2.setColor(Theme.MINIMAP_VIEWPORT_BORDER);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRect(rx, ry, rw, rh);
        }

        g2.setClip(null);
        g2.dispose();
    }
}
