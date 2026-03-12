package com.depviz.ui;

import com.depviz.layout.GraphLayoutEngine;
import com.depviz.model.DependencyGraph;
import com.depviz.model.NodeInfo;
import com.depviz.model.NodeType;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.*;
import java.util.List;

/**
 * Custom JPanel for rendering the interactive dependency graph.
 * Supports hover, click, drag, zoom, pan, dotted grid, glow nodes.
 */
public class GraphPanel extends InteractiveCanvasPanel {

    private DependencyGraph graph;
    private HashMap<String, Point> nodePositions;
    private HashMap<String, Rectangle> nodeBounds;
    private String draggedNode = null;
    private Point dragOffset;

    private static final int NODE_W = 170;
    private static final int NODE_H = 58;
    private static final int ARC = 14;

    public GraphPanel() {
        super();
        nodePositions = new HashMap<>();
        nodeBounds = new HashMap<>();

        MouseAdapter mouseHandler = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                Point worldPoint = screenToWorld(e.getPoint());
                String clicked = getNodeAt(worldPoint);
                if (clicked != null && SwingUtilities.isLeftMouseButton(e)) {
                    draggedNode = clicked;
                    Point nodePos = nodePositions.get(clicked);
                    dragOffset = new Point(worldPoint.x - nodePos.x, worldPoint.y - nodePos.y);
                    selectedNode = clicked;
                    if (selectionListener != null) selectionListener.onNodeSelected(clicked);
                    repaint();
                } else {
                    selectedNode = null;
                    if (selectionListener != null) selectionListener.onNodeSelected(null);
                    if (SwingUtilities.isLeftMouseButton(e)) {
                        isPanning = true;
                        lastPanPoint = e.getPoint();
                    }
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                draggedNode = null;
                isPanning = false;
                lastPanPoint = null;
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    Point worldPoint = screenToWorld(e.getPoint());
                    String clicked = getNodeAt(worldPoint);
                    if (clicked != null && graph != null) {
                        NodeInfo info = graph.getNodeInfo(clicked);
                        if (info != null && info.getFilePath() != null) {
                            try { Desktop.getDesktop().open(new java.io.File(info.getFilePath())); }
                            catch (Exception ex) { /* ignore */ }
                        }
                    }
                }
            }
        };

        addMouseListener(mouseHandler);

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                Point worldPoint = screenToWorld(e.getPoint());
                String newHover = getNodeAt(worldPoint);
                if (!Objects.equals(newHover, hoveredNode)) {
                    hoveredNode = newHover;
                    setCursor(hoveredNode != null ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
                    repaint();
                }
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (isPanning && lastPanPoint != null) {
                    panX += e.getPoint().x - lastPanPoint.x;
                    panY += e.getPoint().y - lastPanPoint.y;
                    lastPanPoint = e.getPoint();
                    fireViewChanged();
                    repaint();
                } else if (draggedNode != null) {
                    Point worldPoint = screenToWorld(e.getPoint());
                    nodePositions.put(draggedNode, new Point(worldPoint.x - dragOffset.x, worldPoint.y - dragOffset.y));
                    repaint();
                }
            }
        });
    }

    @Override
    public void zoomToFit() { autoFit(); fireViewChanged(); repaint(); }

    @Override
    public void focusNode() {
        if (selectedNode != null && nodePositions.containsKey(selectedNode)) {
            Point p = nodePositions.get(selectedNode);
            panX = getWidth() / 2.0 - p.x * zoom;
            panY = getHeight() / 2.0 - p.y * zoom;
            fireViewChanged(); repaint();
        }
    }

    @Override
    public void resetLayout() {
        if (graph != null && !graph.isEmpty()) {
            GraphLayoutEngine engine = new GraphLayoutEngine();
            nodePositions = engine.computeGraphLayout(graph);
            autoFit(); fireViewChanged(); repaint();
        }
    }

    public void setGraphData(DependencyGraph graph, HashMap<String, Point> positions) {
        this.graph = graph;
        this.nodePositions = positions != null ? positions : new HashMap<>();
        this.nodeBounds.clear();
        this.selectedNode = null;
        this.hoveredNode = null;
        this.zoom = 1.0;
        this.panX = 0;
        this.panY = 0;
        autoFit();

        startAnimation();
        fireViewChanged();
        repaint();
    }

    private void autoFit() {
        if (nodePositions.isEmpty()) return;
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE;
        for (Point p : nodePositions.values()) {
            minX = Math.min(minX, p.x - NODE_W / 2);
            minY = Math.min(minY, p.y - NODE_H / 2);
            maxX = Math.max(maxX, p.x + NODE_W / 2);
            maxY = Math.max(maxY, p.y + NODE_H / 2);
        }
        int gw = maxX - minX + 120;
        int gh = maxY - minY + 120;
        int pw = getWidth() > 0 ? getWidth() : 1000;
        int ph = getHeight() > 0 ? getHeight() : 700;
        zoom = Math.min(Math.min((double) pw / gw, (double) ph / gh), 1.5);
        zoom = Math.max(zoom, 0.2);
        panX = (pw - gw * zoom) / 2 - minX * zoom + 60;
        panY = (ph - gh * zoom) / 2 - minY * zoom + 60;
    }

    @Override
    protected String getNodeAt(Point wp) {
        for (Map.Entry<String, Point> entry : nodePositions.entrySet()) {
            Point pos = entry.getValue();
            int x = pos.x - NODE_W / 2, y = pos.y - NODE_H / 2;
            if (wp.x >= x && wp.x <= x + NODE_W && wp.y >= y && wp.y <= y + NODE_H) return entry.getKey();
        }
        return null;
    }

    // ===== Painting =====
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        if (showGrid) drawDottedGrid(g2);

        if (graph == null || graph.isEmpty() || nodePositions.isEmpty()) {
            drawEmptyState(g2, "Select a project and analyze dependencies", "Use the toolbar on the left to get started"); 
            g2.dispose(); return;
        }

        g2.translate(panX, panY);
        g2.scale(zoom, zoom);
        float alpha = easeOutCubic(animationProgress);

        drawClusters(g2, alpha);
        drawEdges(g2, alpha);
        drawNodes(g2, alpha);

        g2.dispose();
    }

    private void drawClusters(Graphics2D g2, float alpha) {
        if (graph == null) return;
        Set<String> packages = graph.getAllPackages();
        int ci = 0;
        for (String pkg : packages) {
            List<String> nodes = graph.getNodesByPackage(pkg);
            if (nodes.size() < 2) { ci++; continue; }
            int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE;
            for (String n : nodes) {
                Point p = nodePositions.get(n);
                if (p == null) continue;
                minX = Math.min(minX, p.x - NODE_W / 2); minY = Math.min(minY, p.y - NODE_H / 2);
                maxX = Math.max(maxX, p.x + NODE_W / 2); maxY = Math.max(maxY, p.y + NODE_H / 2);
            }
            if (minX == Integer.MAX_VALUE) { ci++; continue; }

            int pad = 24, idx = ci % Theme.CLUSTER_COLORS.length;
            Composite oc = g2.getComposite();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.9f));
            g2.setColor(Theme.CLUSTER_COLORS[idx]);
            g2.fillRoundRect(minX - pad, minY - pad - 22, maxX - minX + 2 * pad, maxY - minY + 2 * pad + 22, 18, 18);
            g2.setColor(Theme.CLUSTER_BORDERS[idx]);
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(minX - pad, minY - pad - 22, maxX - minX + 2 * pad, maxY - minY + 2 * pad + 22, 18, 18);
            g2.setFont(Theme.FONT_TINY);
            g2.setColor(Theme.TEXT_DIM);
            g2.drawString(pkg, minX - pad + 10, minY - pad - 7);
            g2.setComposite(oc);
            ci++;
        }
    }

    private void drawEdges(Graphics2D g2, float alpha) {
        if (graph == null) return;
        Composite oc = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        for (String from : graph.getAllNodes()) {
            Point fp = nodePositions.get(from);
            if (fp == null) continue;
            for (String to : graph.getDependencies(from)) {
                Point tp = nodePositions.get(to);
                if (tp == null) continue;
                boolean hl = from.equals(selectedNode) || to.equals(selectedNode) || from.equals(hoveredNode) || to.equals(hoveredNode);
                Color ec = hl ? Theme.EDGE_HIGHLIGHT : Theme.EDGE_DEFAULT;
                float sw = hl ? 2.0f : 1.2f;
                g2.setColor(ec);
                g2.setStroke(new BasicStroke(sw, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                Point start = getEdgePoint(fp, tp);
                Point end = getEdgePoint(tp, fp);

                // Cubic curve for smoother arcs
                double dx = end.x - start.x, dy = end.y - start.y;
                double off = Math.min(Math.abs(dx) * 0.12, 25);
                double cx1 = start.x + dx * 0.25 + (dy > 0 ? off : -off) * 0.2;
                double cy1 = start.y + dy * 0.25;
                double cx2 = start.x + dx * 0.75 + (dy > 0 ? off : -off) * 0.2;
                double cy2 = start.y + dy * 0.75;

                CubicCurve2D curve = new CubicCurve2D.Double(start.x, start.y, cx1, cy1, cx2, cy2, end.x, end.y);
                g2.draw(curve);

                // Arrowhead
                double angle = Math.atan2(end.y - cy2, end.x - cx2);
                int sz = hl ? 9 : 7;
                int[] xp = {(int)end.x, (int)(end.x - sz * Math.cos(angle - Math.PI / 7)), (int)(end.x - sz * Math.cos(angle + Math.PI / 7))};
                int[] yp = {(int)end.y, (int)(end.y - sz * Math.sin(angle - Math.PI / 7)), (int)(end.y - sz * Math.sin(angle + Math.PI / 7))};
                g2.fillPolygon(xp, yp, 3);
            }
        }
        g2.setComposite(oc);
    }

    private Point getEdgePoint(Point from, Point to) {
        double dx = to.x - from.x, dy = to.y - from.y;
        int hw = NODE_W / 2, hh = NODE_H / 2;
        double tanA = Math.abs(dy / (dx == 0 ? 0.001 : dx));
        int px, py;
        if (tanA * hw <= hh) {
            px = from.x + (dx > 0 ? hw : -hw);
            py = from.y + (int)(hw * (dy / (dx == 0 ? 0.001 : Math.abs(dx))) * (dx > 0 ? 1 : -1));
        } else {
            py = from.y + (dy > 0 ? hh : -hh);
            px = from.x + (int)(hh * (dx / (dy == 0 ? 0.001 : Math.abs(dy))) * (dy > 0 ? 1 : -1));
        }
        return new Point(px, py);
    }

    private void drawNodes(Graphics2D g2, float alpha) {
        for (Map.Entry<String, Point> entry : nodePositions.entrySet()) {
            String name = entry.getKey();
            Point pos = entry.getValue();
            int x = pos.x - NODE_W / 2, y = pos.y - NODE_H / 2;
            boolean isH = name.equals(hoveredNode), isS = name.equals(selectedNode);
            NodeInfo info = graph != null ? graph.getNodeInfo(name) : null;
            NodeType type = info != null ? info.getType() : NodeType.CLASS;
            int depCount = graph != null ? graph.getDependencies(name).size() : 0;

            Composite oc = g2.getComposite();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

            // Glow effect behind node
            if (isH || isS) {
                Color glowC = isS ? new Color(Theme.ACCENT.getRed(), Theme.ACCENT.getGreen(), Theme.ACCENT.getBlue(), 40)
                                  : new Color(type.getHighlightColor().getRed(), type.getHighlightColor().getGreen(), type.getHighlightColor().getBlue(), 30);
                g2.setColor(glowC);
                g2.fillRoundRect(x - 6, y - 6, NODE_W + 12, NODE_H + 12, ARC + 8, ARC + 8);
            }

            // Shadow
            g2.setColor(Theme.NODE_SHADOW);
            g2.fillRoundRect(x + 2, y + 2, NODE_W, NODE_H, ARC, ARC);

            // Fill
            Color fill = type.getFillColor();
            if (isH) fill = fill.brighter();
            g2.setColor(fill);
            g2.fillRoundRect(x, y, NODE_W, NODE_H, ARC, ARC);

            // Soft glow border
            Color borderC = isS ? Theme.ACCENT : type.getHighlightColor();
            if (isH) borderC = borderC.brighter();
            g2.setColor(borderC);
            g2.setStroke(new BasicStroke(isS ? 2.5f : isH ? 2.0f : 1.3f));
            g2.drawRoundRect(x, y, NODE_W, NODE_H, ARC, ARC);

            // Type indicator dot
            g2.setColor(borderC);
            g2.fillOval(x + 10, y + 12, 8, 8);

            // Class name
            g2.setFont(Theme.FONT_NODE);
            g2.setColor(Theme.TEXT_WHITE);
            FontMetrics fm = g2.getFontMetrics();
            String display = name;
            int maxTW = NODE_W - 32;
            if (fm.stringWidth(display) > maxTW) {
                while (fm.stringWidth(display + "...") > maxTW && display.length() > 3)
                    display = display.substring(0, display.length() - 1);
                display += "...";
            }
            int tx = x + 24 + (maxTW - fm.stringWidth(display)) / 2;
            int ty = y + 20;
            g2.drawString(display, tx, ty);

            // Deps count
            g2.setFont(Theme.FONT_NODE_SUB);
            g2.setColor(Theme.TEXT_SECONDARY);
            String depStr = "deps: " + depCount;
            fm = g2.getFontMetrics();
            tx = x + 24 + (maxTW - fm.stringWidth(depStr)) / 2;
            g2.drawString(depStr, tx, y + 38);

            g2.setComposite(oc);
            nodeBounds.put(name, new Rectangle(x, y, NODE_W, NODE_H));
        }
    }

    @Override
    protected void prepareImageExportParams() {
        autoFit();
    }

    @Override
    protected void drawExportContent(Graphics2D g2) {
        drawClusters(g2, 1.0f);
        drawEdges(g2, 1.0f);
        drawNodes(g2, 1.0f);
    }

    public DependencyGraph getGraph() { return graph; }
    public HashMap<String, Point> getNodePositions() { return nodePositions; }
}
