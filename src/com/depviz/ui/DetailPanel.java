package com.depviz.ui;

import com.depviz.model.DependencyGraph;
import com.depviz.model.NodeInfo;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * Floating panel showing details about the currently selected class node.
 * Uses Theme's floating panel styling with close button.
 */
public class DetailPanel extends JPanel {

    private final JLabel titleLabel;
    private final JLabel typeLabel;
    private final JLabel packageLabel;
    private final JLabel fileLabel;
    private final JPanel dependsOnPanel;
    private final JPanel usedByPanel;
    private DependencyGraph graph;
    private NodeClickListener nodeClickListener;

    private static final int PANEL_W = 320;
    private static final int ARC = 16;
    private static final int MAX_H = 600;

    public interface NodeClickListener {
        void onNodeClicked(String nodeName);
    }

    public DetailPanel() {
        setOpaque(false);
        setLayout(new BorderLayout());
        setVisible(false); // Hidden by default until a node is clicked

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(16, 16, 16, 16));

        // Header with close button
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        
        JLabel headerLabel = new JLabel("Class Details");
        headerLabel.setFont(Theme.FONT_TITLE);
        headerLabel.setForeground(Theme.TEXT_PRIMARY);
        headerPanel.add(headerLabel, BorderLayout.WEST);

        JButton closeBtn = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getForeground());
                g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int cx = getWidth() / 2;
                int cy = getHeight() / 2;
                g2.drawLine(cx - 4, cy - 4, cx + 4, cy + 4);
                g2.drawLine(cx + 4, cy - 4, cx - 4, cy + 4);
                g2.dispose();
            }
        };
        closeBtn.setPreferredSize(new Dimension(20, 20));
        closeBtn.setMinimumSize(new Dimension(20, 20));
        closeBtn.setMaximumSize(new Dimension(20, 20));
        closeBtn.setForeground(Theme.TEXT_SECONDARY);
        closeBtn.setContentAreaFilled(false);
        closeBtn.setBorderPainted(false);
        closeBtn.setFocusPainted(false);
        closeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        closeBtn.setMargin(new Insets(0, 0, 0, 0));
        closeBtn.addActionListener(e -> setVisible(false));
        closeBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { closeBtn.setForeground(Theme.TEXT_WHITE); }
            @Override
            public void mouseExited(MouseEvent e) { closeBtn.setForeground(Theme.TEXT_SECONDARY); }
        });
        headerPanel.add(closeBtn, BorderLayout.EAST);

        headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(headerPanel);
        content.add(Box.createVerticalStrut(12));

        content.add(createSeparator());
        content.add(Box.createVerticalStrut(12));

        // Class Name
        titleLabel = new JLabel("No class selected");
        titleLabel.setFont(Theme.FONT_BOLD);
        titleLabel.setForeground(Theme.TEXT_WHITE);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(titleLabel);
        content.add(Box.createVerticalStrut(4));

        typeLabel = new JLabel("");
        typeLabel.setFont(Theme.FONT_SMALL);
        typeLabel.setForeground(Theme.TEXT_ACCENT);
        typeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(typeLabel);
        content.add(Box.createVerticalStrut(4));

        packageLabel = new JLabel("");
        packageLabel.setFont(Theme.FONT_SMALL);
        packageLabel.setForeground(Theme.TEXT_SECONDARY);
        packageLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(packageLabel);
        content.add(Box.createVerticalStrut(4));

        fileLabel = new JLabel("");
        fileLabel.setFont(Theme.FONT_SMALL);
        fileLabel.setForeground(Theme.TEXT_DIM);
        fileLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(fileLabel);
        content.add(Box.createVerticalStrut(16));

        content.add(createSeparator());
        content.add(Box.createVerticalStrut(12));

        // Depends On
        JLabel dependsLabel = new JLabel("Depends On");
        dependsLabel.setFont(Theme.FONT_BOLD);
        dependsLabel.setForeground(new Color(114, 214, 142));
        dependsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(dependsLabel);
        content.add(Box.createVerticalStrut(6));

        dependsOnPanel = new JPanel();
        dependsOnPanel.setOpaque(false);
        dependsOnPanel.setLayout(new BoxLayout(dependsOnPanel, BoxLayout.Y_AXIS));
        dependsOnPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(dependsOnPanel);
        content.add(Box.createVerticalStrut(16));

        content.add(createSeparator());
        content.add(Box.createVerticalStrut(12));

        // Used By
        JLabel usedByLabel = new JLabel("Used By");
        usedByLabel.setFont(Theme.FONT_BOLD);
        usedByLabel.setForeground(new Color(255, 180, 100));
        usedByLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(usedByLabel);
        content.add(Box.createVerticalStrut(6));

        usedByPanel = new JPanel();
        usedByPanel.setOpaque(false);
        usedByPanel.setLayout(new BoxLayout(usedByPanel, BoxLayout.Y_AXIS));
        usedByPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(usedByPanel);

        content.add(Box.createVerticalGlue());

        JScrollPane scroll = new JScrollPane(content);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(6, 0));
        scroll.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = new Color(80, 80, 85);
                this.trackColor = new Color(0, 0, 0, 0);
            }
            @Override
            protected JButton createDecreaseButton(int orientation) { return createZeroButton(); }
            @Override
            protected JButton createIncreaseButton(int orientation) { return createZeroButton(); }
            private JButton createZeroButton() {
                JButton jb = new JButton();
                jb.setPreferredSize(new Dimension(0, 0));
                jb.setMinimumSize(new Dimension(0, 0));
                jb.setMaximumSize(new Dimension(0, 0));
                return jb;
            }
        });

        add(scroll, BorderLayout.CENTER);

        // Make the panel itself draggable
        MouseAdapter dragAdapter = new MouseAdapter() {
            Point clickPoint;
            @Override
            public void mousePressed(MouseEvent e) {
                clickPoint = e.getPoint();
            }
            @Override
            public void mouseDragged(MouseEvent e) {
                if (clickPoint == null) return;
                Point p = getLocation();
                int nx = p.x + e.getX() - clickPoint.x;
                int ny = p.y + e.getY() - clickPoint.y;
                setLocation(nx, ny);
            }
        };
        addMouseListener(dragAdapter);
        addMouseMotionListener(dragAdapter);
    }

    private JPanel createSeparator() {
        JPanel sep = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(new Color(60, 60, 62, 120));
                g.drawLine(0, 0, getWidth(), 0);
            }
        };
        sep.setOpaque(false);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setPreferredSize(new Dimension(0, 1));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);
        return sep;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Theme.paintFloatingPanel(g2, 0, 0, getWidth() - 1, getHeight() - 1, ARC);
        g2.dispose();
    }

    public void setGraph(DependencyGraph graph) { this.graph = graph; }
    public void setNodeClickListener(NodeClickListener listener) { this.nodeClickListener = listener; }

    public void showNodeDetails(String nodeName) {
        if (graph == null || nodeName == null) {
            setVisible(false);
            return;
        }

        NodeInfo info = graph.getNodeInfo(nodeName);
        if (info == null) {
            setVisible(false);
            return;
        }

        titleLabel.setText(info.getName());
        typeLabel.setText("\u25CF " + info.getType().getLabel());
        typeLabel.setForeground(info.getType().getFillColor().brighter().brighter());
        packageLabel.setText(info.getPackageName().isEmpty() ? "(default package)" : "pkg: " + info.getPackageName());

        String path = info.getFilePath();
        if (path.length() > 38) path = "..." + path.substring(path.length() - 35);
        fileLabel.setText(path);

        dependsOnPanel.removeAll();
        List<String> deps = graph.getDependencies(nodeName);
        if (deps.isEmpty()) addEntryLabel(dependsOnPanel, "  (none)", Theme.TEXT_DIM, false);
        else for (String dep : deps) addEntryLabel(dependsOnPanel, "  \u2192 " + dep, new Color(114, 214, 142), true);

        usedByPanel.removeAll();
        List<String> usedBy = graph.getDependents(nodeName);
        if (usedBy.isEmpty()) addEntryLabel(usedByPanel, "  (none)", Theme.TEXT_DIM, false);
        else for (String user : usedBy) addEntryLabel(usedByPanel, "  \u2190 " + user, new Color(255, 180, 100), true);

        setVisible(true);
        revalidate();
        
        // Adjust height dynamically up to MAX_H
        int prefH = getLayout().preferredLayoutSize(this).height;
        setSize(PANEL_W, Math.min(prefH, MAX_H));
        repaint();
    }

    private void addEntryLabel(JPanel panel, String text, Color color, boolean clickable) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.FONT_SMALL);
        label.setForeground(color);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setCursor(clickable ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());

        if (clickable && nodeClickListener != null) {
            String nodeName = text.replaceAll("[^a-zA-Z0-9_]", "").trim();
            label.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) { nodeClickListener.onNodeClicked(nodeName); }
                @Override
                public void mouseEntered(MouseEvent e) { label.setForeground(color.brighter()); }
                @Override
                public void mouseExited(MouseEvent e) { label.setForeground(color); }
            });
        }
        panel.add(label);
        panel.add(Box.createVerticalStrut(3));
    }
}
