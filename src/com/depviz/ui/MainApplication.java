package com.depviz.ui;

import com.depviz.export.GraphExporter;
import com.depviz.model.DependencyGraph;
import com.depviz.parser.DependencyParser;
import com.depviz.parser.ProjectScanner;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.List;

/**
 * Main application window for the Code Dependency Visualizer.
 * Redesigned to use a full-bleed canvas with floating widgets (JLayeredPane).
 */
public class MainApplication extends JFrame {

    private final JLayeredPane rootPane;
    private final GraphPanel graphPanel;
    private final SequencePanel sequencePanel;
    private final JPanel cards;
    private final CardLayout cardLayout;

    private final ModeSwitch modeSwitch;
    private final FloatingToolbar toolbar;
    private final MiniMap miniMap;
    private final ZoomControls zoomControls;
    private final DetailPanel detailPanel;

    private File selectedProjectDir;
    private DependencyGraph currentGraph;
    private boolean isGraphMode = true;

    public MainApplication() {
        setTitle("Code Dependency Visualizer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(1000, 700));
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BG_CANVAS);

        rootPane = new JLayeredPane();
        rootPane.setBackground(Theme.BG_CANVAS);
        rootPane.setOpaque(true);

        // ===== 1. Base Layer: Canvas Cards =====
        cardLayout = new CardLayout();
        cards = new JPanel(cardLayout);
        cards.setBackground(Theme.BG_CANVAS);

        graphPanel = new GraphPanel();
        sequencePanel = new SequencePanel();
        cards.add(graphPanel, "GRAPH");
        cards.add(sequencePanel, "SEQUENCE");

        rootPane.add(cards, Integer.valueOf(0)); // Base layer

        // ===== 2. Floating Layer: Widgets =====
        modeSwitch = new ModeSwitch();
        modeSwitch.setModeChangeListener(this::switchMode);
        rootPane.add(modeSwitch, Integer.valueOf(1));

        toolbar = new FloatingToolbar();
        setupToolbarButtons();
        rootPane.add(toolbar, Integer.valueOf(1));

        miniMap = new MiniMap();
        rootPane.add(miniMap, Integer.valueOf(1));

        zoomControls = new ZoomControls();
        rootPane.add(zoomControls, Integer.valueOf(1));

        detailPanel = new DetailPanel();
        rootPane.add(detailPanel, Integer.valueOf(2)); // Higher z-index for popup

        setContentPane(rootPane);

        // Make tooltips appear instantly and stay longer
        ToolTipManager.sharedInstance().setInitialDelay(150);
        ToolTipManager.sharedInstance().setDismissDelay(15000);

        // Layout manager for the layered pane to position floating widgets
        rootPane.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int w = rootPane.getWidth(), h = rootPane.getHeight();
                cards.setBounds(0, 0, w, h);

                Dimension pSize = modeSwitch.getPreferredSize();
                modeSwitch.setBounds((w - pSize.width) / 2, 20, pSize.width, pSize.height);

                Dimension tSize = toolbar.getPreferredSize();
                toolbar.setBounds(20, (h - tSize.height) / 2, tSize.width, tSize.height);

                Dimension mSize = miniMap.getPreferredSize();
                miniMap.setBounds(w - mSize.width - 20, h - mSize.height - 20, mSize.width, mSize.height);

                Dimension zSize = zoomControls.getPreferredSize();
                zoomControls.setBounds(w - zSize.width - 20 - mSize.width / 2 + zSize.width / 2,
                                       h - mSize.height - zSize.height - 30, zSize.width, zSize.height);

                // Initial position for detail panel if it's visible but out of bounds
                if (!detailPanel.isVisible()) {
                    detailPanel.setLocation(w - 360, 20); // default position top right
                }
            }
        });

        setupInteractionWiring();
        setupKeyboardShortcuts();
    }

    private void setupToolbarButtons() {
        toolbar.addToolButton("open", "Open Project (Ctrl+O)", e -> selectProject());
        toolbar.addToolButton("play", "Analyze Dependencies", e -> analyzeDependencies());
        toolbar.addSeparator();
        toolbar.addToolButton("grid", "Toggle Grid", e -> {
            graphPanel.toggleGrid();
            sequencePanel.toggleGrid();
        });
        toolbar.addToolButton("focus", "Focus Selected Node", e -> {
            if (isGraphMode) graphPanel.focusNode();
            else sequencePanel.focusNode();
        });
        toolbar.addToolButton("reset", "Reset Layout", e -> {
            if (isGraphMode) graphPanel.resetLayout();
            else sequencePanel.resetLayout();
        });
        toolbar.addToolButton("fit", "Zoom to Fit", e -> {
            if (isGraphMode) graphPanel.zoomToFit();
            else sequencePanel.zoomToFit();
        });
        toolbar.addSeparator();
        toolbar.addToolButton("png", "Export as PNG", e -> exportPNG());
        toolbar.addToolButton("svg", "Export as SVG", e -> exportSVG());
    }

    private void setupInteractionWiring() {
        graphPanel.setSelectionListener(nodeName -> {
            detailPanel.showNodeDetails(nodeName);
            // Sync selection across views
            if (isGraphMode) sequencePanel.selectNode(nodeName);
            else graphPanel.selectNode(nodeName);
        });
        
        sequencePanel.setSelectionListener(nodeName -> {
            detailPanel.showNodeDetails(nodeName);
            // Sync selection across views
            if (isGraphMode) sequencePanel.selectNode(nodeName);
            else graphPanel.selectNode(nodeName);
        });

        detailPanel.setNodeClickListener(nodeName -> {
            graphPanel.selectNode(nodeName);
            sequencePanel.selectNode(nodeName);
            detailPanel.showNodeDetails(nodeName);
            if (isGraphMode) graphPanel.focusNode();
            else sequencePanel.focusNode();
        });

        // Zoom controls
        zoomControls.setActions(
            e -> { if (isGraphMode) graphPanel.zoomIn(); else sequencePanel.zoomIn(); },
            e -> { if (isGraphMode) graphPanel.zoomOut(); else sequencePanel.zoomOut(); },
            e -> { if (isGraphMode) graphPanel.resetZoom(); else sequencePanel.resetZoom(); }
        );

        // Map updates
        graphPanel.setViewChangeListener((z, px, py, w, h) -> {
            if (isGraphMode) miniMap.updateViewport(z, px, py, w, h);
        });
        sequencePanel.setViewChangeListener((z, px, py, w, h) -> {
            if (!isGraphMode) miniMap.updateViewport(z, px, py, w, h);
        });

        miniMap.setViewportChangeListener((px, py) -> {
            if (isGraphMode) graphPanel.setPanPosition(px, py);
            else sequencePanel.setPanPosition(px, py);
        });
    }

    private void setupKeyboardShortcuts() {
        JRootPane root = getRootPane();
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK), "open_project");
        root.getActionMap().put("open_project", new AbstractAction() {
            public void actionPerformed(ActionEvent e) { selectProject(); }
        });
    }

    private void switchMode(boolean graphMode) {
        this.isGraphMode = graphMode;
        cardLayout.show(cards, isGraphMode ? "GRAPH" : "SEQUENCE");
        if (currentGraph != null) {
            if (isGraphMode) miniMap.updateData(currentGraph, graphPanel.getNodePositions(), true);
            else miniMap.updateData(currentGraph, null, false);
            
            InteractiveCanvasPanel active = isGraphMode ? graphPanel : sequencePanel;
            miniMap.updateViewport(active.getZoom(), active.getPanX(), active.getPanY(), active.getWidth(), active.getHeight());
        }
    }

    private void selectProject() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setDialogTitle("Select Java Project Folder");
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            selectedProjectDir = chooser.getSelectedFile();
            analyzeDependencies();
        }
    }

    private void analyzeDependencies() {
        if (selectedProjectDir == null) return;

        // Visual loading indicator could be added here
        rootPane.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                ProjectScanner scanner = new ProjectScanner();
                List<File> files = scanner.scanProjectFolder(selectedProjectDir);
                DependencyParser parser = new DependencyParser();
                currentGraph = parser.parse(files);
                return null;
            }

            @Override
            protected void done() {
                rootPane.setCursor(Cursor.getDefaultCursor());
                try {
                    get();
                    graphPanel.setGraphData(currentGraph, null); // layout engine will run inside GraphPanel via resetLayout
                    graphPanel.resetLayout();
                    sequencePanel.setGraphData(currentGraph);
                    detailPanel.setGraph(currentGraph);
                    detailPanel.setVisible(false);

                    if (isGraphMode) {
                        miniMap.updateData(currentGraph, graphPanel.getNodePositions(), true);
                    } else {
                        miniMap.updateData(currentGraph, null, false);
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(MainApplication.this, "Error analyzing project: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void exportPNG() {
        if (currentGraph == null || currentGraph.isEmpty()) return;
        java.awt.image.BufferedImage img = isGraphMode ? graphPanel.renderToImage(1920, 1080) : sequencePanel.renderToImage(1920, 1080);
        GraphExporter.exportPNG(this, img);
    }

    private void exportSVG() {
        if (currentGraph == null || currentGraph.isEmpty()) return;
        GraphExporter.exportSVG(this, currentGraph, graphPanel.getNodePositions());
    }
}
