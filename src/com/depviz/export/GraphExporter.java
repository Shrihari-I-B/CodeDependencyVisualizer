package com.depviz.export;

import com.depviz.layout.GraphLayoutEngine;
import com.depviz.model.DependencyGraph;
import com.depviz.model.NodeInfo;
import com.depviz.model.NodeType;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Exports the dependency graph as PNG or SVG.
 */
public class GraphExporter {

    private static final int NODE_W = GraphLayoutEngine.getNodeWidth();
    private static final int NODE_H = GraphLayoutEngine.getNodeHeight();

    /**
     * Export graph as PNG using a rendered BufferedImage.
     */
    public static void exportPNG(Component parent, BufferedImage image) {
        JFileChooser chooser = createChooser("PNG Image", "png");
        int result = chooser.showSaveDialog(parent);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".png")) {
                file = new File(file.getAbsolutePath() + ".png");
            }
            try {
                ImageIO.write(image, "PNG", file);
                JOptionPane.showMessageDialog(parent,
                    "Graph exported successfully to:\n" + file.getAbsolutePath(),
                    "Export Complete", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(parent,
                    "Failed to export: " + e.getMessage(),
                    "Export Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Export graph as SVG using hand-crafted XML.
     */
    public static void exportSVG(Component parent, DependencyGraph graph,
                                  HashMap<String, Point> positions) {
        if (graph == null || positions == null || positions.isEmpty()) {
            JOptionPane.showMessageDialog(parent, "No graph to export.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser chooser = createChooser("SVG Image", "svg");
        int result = chooser.showSaveDialog(parent);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".svg")) {
                file = new File(file.getAbsolutePath() + ".svg");
            }
            try {
                String svg = generateSVG(graph, positions);
                try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
                    writer.write(svg);
                }
                JOptionPane.showMessageDialog(parent,
                    "SVG exported successfully to:\n" + file.getAbsolutePath(),
                    "Export Complete", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(parent,
                    "Failed to export: " + e.getMessage(),
                    "Export Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private static String generateSVG(DependencyGraph graph, HashMap<String, Point> positions) {
        // Calculate SVG dimensions
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE;
        for (Point p : positions.values()) {
            minX = Math.min(minX, p.x - NODE_W / 2);
            minY = Math.min(minY, p.y - NODE_H / 2);
            maxX = Math.max(maxX, p.x + NODE_W / 2);
            maxY = Math.max(maxY, p.y + NODE_H / 2);
        }
        int width = maxX - minX + 120;
        int height = maxY - minY + 120;
        int offsetX = -minX + 60;
        int offsetY = -minY + 60;

        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        sb.append("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"").append(width)
          .append("\" height=\"").append(height).append("\">\n");

        // Background
        sb.append("  <rect width=\"100%\" height=\"100%\" fill=\"#1e1e1e\"/>\n");

        // Defs for arrowhead marker
        sb.append("  <defs>\n");
        sb.append("    <marker id=\"arrowhead\" markerWidth=\"10\" markerHeight=\"7\" refX=\"10\" refY=\"3.5\" orient=\"auto\">\n");
        sb.append("      <polygon points=\"0 0, 10 3.5, 0 7\" fill=\"#8c8c8c\"/>\n");
        sb.append("    </marker>\n");
        sb.append("  </defs>\n");

        // Draw edges
        for (String from : graph.getAllNodes()) {
            Point fp = positions.get(from);
            if (fp == null) continue;
            for (String to : graph.getDependencies(from)) {
                Point tp = positions.get(to);
                if (tp == null) continue;

                int x1 = fp.x + offsetX;
                int y1 = fp.y + offsetY;
                int x2 = tp.x + offsetX;
                int y2 = tp.y + offsetY;

                sb.append("  <line x1=\"").append(x1).append("\" y1=\"").append(y1)
                  .append("\" x2=\"").append(x2).append("\" y2=\"").append(y2)
                  .append("\" stroke=\"#555555\" stroke-width=\"1.5\" marker-end=\"url(#arrowhead)\"/>\n");
            }
        }

        // Draw nodes
        for (Map.Entry<String, Point> entry : positions.entrySet()) {
            String name = entry.getKey();
            Point pos = entry.getValue();
            int x = pos.x - NODE_W / 2 + offsetX;
            int y = pos.y - NODE_H / 2 + offsetY;

            NodeInfo info = graph.getNodeInfo(name);
            NodeType type = info != null ? info.getType() : NodeType.CLASS;
            String fill = colorToHex(type.getFillColor());
            String stroke = colorToHex(type.getHighlightColor());

            sb.append("  <rect x=\"").append(x).append("\" y=\"").append(y)
              .append("\" width=\"").append(NODE_W).append("\" height=\"").append(NODE_H)
              .append("\" rx=\"6\" ry=\"6\" fill=\"").append(fill)
              .append("\" stroke=\"").append(stroke).append("\" stroke-width=\"1.5\"/>\n");

            // Text
            sb.append("  <text x=\"").append(pos.x + offsetX).append("\" y=\"")
              .append(pos.y + offsetY + 5)
              .append("\" text-anchor=\"middle\" fill=\"#d4d4d4\" font-family=\"Segoe UI, sans-serif\" font-size=\"12\" font-weight=\"bold\">")
              .append(escapeXml(name)).append("</text>\n");
        }

        sb.append("</svg>\n");
        return sb.toString();
    }

    private static String colorToHex(Color c) {
        return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }

    private static String escapeXml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&apos;");
    }

    private static JFileChooser createChooser(String description, String extension) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Graph as " + extension.toUpperCase());
        chooser.setFileFilter(new FileNameExtensionFilter(description, extension));
        chooser.setSelectedFile(new File("dependency_graph." + extension));
        return chooser;
    }
}
