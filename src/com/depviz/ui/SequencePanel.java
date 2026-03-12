package com.depviz.ui;

import com.depviz.model.DependencyGraph;
import com.depviz.model.NodeInfo;
import com.depviz.model.NodeType;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

/**
 * Sequence diagram visualization panel with modern dark theme and glow nodes.
 */
public class SequencePanel extends InteractiveCanvasPanel {

    private DependencyGraph graph;
    private List<String> orderedNodes;

    private static final int BOX_W = 160;
    private static final int BOX_H = 46;
    private static final int H_GAP = 60;
    private static final int TOP_MARGIN = 60;
    private static final int ARROW_GAP = 55;
    private static final int ARC = 12;

    public SequencePanel() {
        super();
        orderedNodes = new ArrayList<>();

        MouseAdapter mouseHandler = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                Point wp = screenToWorld(e.getPoint());
                String clicked = getNodeAt(wp);
                if (clicked != null && SwingUtilities.isLeftMouseButton(e)) {
                    selectedNode = clicked;
                    if (selectionListener != null) selectionListener.onNodeSelected(clicked);
                } else {
                    selectedNode = null;
                    if (selectionListener != null) selectionListener.onNodeSelected(null);
                    if (SwingUtilities.isLeftMouseButton(e)) {
                        isPanning = true;
                        lastPanPoint = e.getPoint();
                    }
                }
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                isPanning = false;
                lastPanPoint = null;
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    Point wp = screenToWorld(e.getPoint());
                    String clicked = getNodeAt(wp);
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
                Point wp = screenToWorld(e.getPoint());
                String newHover = getNodeAt(wp);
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
                }
            }
        });
    }

    @Override
    public void zoomToFit() { autoFit(); fireViewChanged(); repaint(); }

    @Override
    public void focusNode() {
        if (selectedNode != null && orderedNodes.contains(selectedNode)) {
            int i = orderedNodes.indexOf(selectedNode);
            int cx = i * (BOX_W + H_GAP) + 60 + BOX_W / 2;
            panX = getWidth() / 2.0 - cx * zoom;
            panY = getHeight() / 2.0 - TOP_MARGIN * zoom;
            fireViewChanged(); repaint();
        }
    }
    @Override
    public void resetLayout() { autoFit(); fireViewChanged(); repaint(); }

    public void setGraphData(DependencyGraph graph) {
        this.graph = graph;
        this.orderedNodes = graph != null ? graph.topologicalSort() : new ArrayList<>();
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
        if (orderedNodes.isEmpty()) return;
        int totalW = orderedNodes.size() * (BOX_W + H_GAP) + 120;
        int pw = getWidth() > 0 ? getWidth() : 1000;
        zoom = Math.min((double) pw / totalW, 1.2);
        zoom = Math.max(zoom, 0.3);
        panX = (pw - totalW * zoom) / 2;
        panY = 60;
    }

    @Override
    protected String getNodeAt(Point wp) {
        for (int i = 0; i < orderedNodes.size(); i++) {
            int x = i * (BOX_W + H_GAP) + 60;
            int y = TOP_MARGIN;
            if (wp.x >= x && wp.x <= x + BOX_W && wp.y >= y && wp.y <= y + BOX_H) return orderedNodes.get(i);
        }
        return null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        if (showGrid) drawDottedGrid(g2);

        if (graph == null || graph.isEmpty()) {
            drawEmptyState(g2, "Analyze a project to see the sequence diagram", null); 
            g2.dispose(); return;
        }

        g2.translate(panX, panY);
        g2.scale(zoom, zoom);
        float alpha = easeOutCubic(animationProgress);
        drawSequence(g2, alpha);
        g2.dispose();
    }

    private void drawSequence(Graphics2D g2, float alpha) {
        Map<String, Integer> nodeXCenter = new HashMap<>();
        for (int i = 0; i < orderedNodes.size(); i++) {
            nodeXCenter.put(orderedNodes.get(i), i * (BOX_W + H_GAP) + 60 + BOX_W / 2);
        }

        int totalArrows = 0;
        for (String node : orderedNodes) totalArrows += graph.getDependencies(node).size();
        int lifelineBottom = TOP_MARGIN + BOX_H + 50 + Math.max(totalArrows, 5) * ARROW_GAP + 50;

        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // Lifelines
        g2.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{4f, 6f}, 0f));
        for (String node : orderedNodes) {
            int cx = nodeXCenter.get(node);
            boolean hl = node.equals(hoveredNode) || node.equals(selectedNode);
            g2.setColor(hl ? Theme.EDGE_HIGHLIGHT : new Color(60, 60, 65));
            g2.drawLine(cx, TOP_MARGIN + BOX_H + 10, cx, lifelineBottom);
        }

        // Dependency arrows
        g2.setStroke(new BasicStroke(1.5f));
        int arrowY = TOP_MARGIN + BOX_H + 50;
        for (String from : orderedNodes) {
            for (String to : graph.getDependencies(from)) {
                if (!nodeXCenter.containsKey(to)) continue;
                int fx = nodeXCenter.get(from), tx = nodeXCenter.get(to);
                boolean hl = from.equals(selectedNode) || to.equals(selectedNode) || from.equals(hoveredNode) || to.equals(hoveredNode);
                g2.setColor(hl ? Theme.EDGE_HIGHLIGHT : Theme.EDGE_DEFAULT);
                g2.setStroke(new BasicStroke(hl ? 2.2f : 1.2f));

                g2.drawLine(fx, arrowY, tx, arrowY);

                int dir = tx > fx ? -1 : 1;
                int sz = hl ? 8 : 6;
                int[] xp = {tx, tx + dir * sz, tx + dir * sz};
                int[] yp = {arrowY, arrowY - (sz-2), arrowY + (sz-2)};
                g2.fillPolygon(xp, yp, 3);

                g2.setFont(Theme.FONT_TINY);
                g2.setColor(hl ? Theme.TEXT_WHITE : Theme.TEXT_SECONDARY);
                String label = from + " \u2192 " + to;
                FontMetrics fm = g2.getFontMetrics();
                int lx = Math.min(fx, tx) + Math.abs(tx - fx) / 2 - fm.stringWidth(label) / 2;
                g2.drawString(label, lx, arrowY - 6);

                // Activation box
                Color boxFill = hl ? new Color(Theme.ACCENT.getRed(), Theme.ACCENT.getGreen(), Theme.ACCENT.getBlue(), 60) : Theme.BG_TOOLBAR;
                g2.setColor(boxFill);
                g2.fillRoundRect(tx - 6, arrowY - 4, 12, 18, 4, 4);
                g2.setColor(hl ? Theme.EDGE_HIGHLIGHT : new Color(80, 80, 85));
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(tx - 6, arrowY - 4, 12, 18, 4, 4);

                arrowY += ARROW_GAP;
            }
        }

        // Class boxes
        for (int i = 0; i < orderedNodes.size(); i++) {
            String name = orderedNodes.get(i);
            int x = i * (BOX_W + H_GAP) + 60, y = TOP_MARGIN;
            boolean isH = name.equals(hoveredNode), isS = name.equals(selectedNode);
            NodeInfo info = graph.getNodeInfo(name);
            NodeType type = info != null ? info.getType() : NodeType.CLASS;

            if (isH || isS) {
                Color glowC = isS ? new Color(Theme.ACCENT.getRed(), Theme.ACCENT.getGreen(), Theme.ACCENT.getBlue(), 40)
                                  : new Color(type.getHighlightColor().getRed(), type.getHighlightColor().getGreen(), type.getHighlightColor().getBlue(), 30);
                g2.setColor(glowC);
                g2.fillRoundRect(x - 6, y - 6, BOX_W + 12, BOX_H + 12, ARC + 8, ARC + 8);
            }

            g2.setColor(Theme.NODE_SHADOW);
            g2.fillRoundRect(x + 2, y + 2, BOX_W, BOX_H, ARC, ARC);

            Color fill = type.getFillColor();
            if (isH) fill = fill.brighter();
            g2.setColor(fill);
            g2.fillRoundRect(x, y, BOX_W, BOX_H, ARC, ARC);

            Color borderC = isS ? Theme.ACCENT : type.getHighlightColor();
            if (isH) borderC = borderC.brighter();
            g2.setColor(borderC);
            g2.setStroke(new BasicStroke(isS ? 2.5f : isH ? 2.0f : 1.3f));
            g2.drawRoundRect(x, y, BOX_W, BOX_H, ARC, ARC);

            g2.setColor(borderC);
            g2.fillOval(x + 8, y + 18, 6, 6);

            g2.setFont(Theme.FONT_NODE);
            g2.setColor(Theme.TEXT_WHITE);
            FontMetrics fm = g2.getFontMetrics();
            String display = name;
            if (fm.stringWidth(display) > BOX_W - 24) {
                while (fm.stringWidth(display + "...") > BOX_W - 24 && display.length() > 3)
                    display = display.substring(0, display.length() - 1);
                display += "...";
            }
            int tx = x + 20 + (BOX_W - 20 - fm.stringWidth(display)) / 2;
            int ty = y + (BOX_H + fm.getAscent() - fm.getDescent()) / 2;
            g2.drawString(display, tx, ty);
        }
    }

    @Override
    protected void prepareImageExportParams() {
        zoom = 1.0;
        panX = 40;
        panY = 40;
    }

    @Override
    protected void drawExportContent(Graphics2D g2) {
        drawSequence(g2, 1.0f);
    }

    public DependencyGraph getGraph() { return graph; }
}
