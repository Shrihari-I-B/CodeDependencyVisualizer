package com.depviz.layout;

import com.depviz.model.DependencyGraph;

import java.awt.Point;
import java.util.*;

/**
 * Computes node positions for both graph and sequence diagram views
 * using a hierarchical layered layout (Sugiyama-inspired).
 */
public class GraphLayoutEngine {

    private static final int NODE_WIDTH = 160;
    private static final int NODE_HEIGHT = 45;
    private static final int H_SPACING = 60;
    private static final int V_SPACING = 90;
    private static final int PADDING = 80;

    /**
     * Compute hierarchical graph layout positions.
     * Returns a map of node name → center position (x, y).
     */
    public HashMap<String, Point> computeGraphLayout(DependencyGraph graph) {
        HashMap<String, Point> positions = new HashMap<>();
        if (graph.isEmpty()) return positions;

        // Step 1: Assign layers using modified topological sort
        Map<String, Integer> layerMap = assignLayers(graph);

        // Step 2: Group nodes by layer
        Map<Integer, List<String>> layers = new TreeMap<>();
        for (Map.Entry<String, Integer> entry : layerMap.entrySet()) {
            layers.computeIfAbsent(entry.getValue(), k -> new ArrayList<>()).add(entry.getKey());
        }

        // Step 3: Order nodes within layers to minimize crossings
        orderNodesInLayers(layers, graph);

        // Step 4: Assign positions
        int maxNodesInLayer = 0;
        for (List<String> layerNodes : layers.values()) {
            maxNodesInLayer = Math.max(maxNodesInLayer, layerNodes.size());
        }

        int y = PADDING;
        for (Map.Entry<Integer, List<String>> entry : layers.entrySet()) {
            List<String> layerNodes = entry.getValue();
            int layerWidth = layerNodes.size() * (NODE_WIDTH + H_SPACING) - H_SPACING;
            int totalWidth = maxNodesInLayer * (NODE_WIDTH + H_SPACING) - H_SPACING;
            int startX = PADDING + (totalWidth - layerWidth) / 2;

            for (int i = 0; i < layerNodes.size(); i++) {
                int x = startX + i * (NODE_WIDTH + H_SPACING) + NODE_WIDTH / 2;
                positions.put(layerNodes.get(i), new Point(x, y + NODE_HEIGHT / 2));
            }
            y += NODE_HEIGHT + V_SPACING;
        }

        return positions;
    }

    /**
     * Assign layers to nodes. Root nodes (no incoming edges from known nodes) get layer 0.
     */
    private Map<String, Integer> assignLayers(DependencyGraph graph) {
        Map<String, Integer> layerMap = new HashMap<>();
        Set<String> allNodes = graph.getAllNodes();

        // Find root nodes (not depended upon by anyone, or depended upon by fewer)
        Set<String> roots = new HashSet<>();
        for (String node : allNodes) {
            List<String> dependents = graph.getDependents(node);
            boolean hasInternalDependent = false;
            for (String dep : dependents) {
                if (allNodes.contains(dep)) {
                    hasInternalDependent = true;
                    break;
                }
            }
            if (!hasInternalDependent) {
                roots.add(node);
            }
        }

        // If no roots found (cyclic graph), pick nodes with fewest incoming edges
        if (roots.isEmpty()) {
            int minIncoming = Integer.MAX_VALUE;
            for (String node : allNodes) {
                int incoming = graph.getDependents(node).size();
                minIncoming = Math.min(minIncoming, incoming);
            }
            for (String node : allNodes) {
                if (graph.getDependents(node).size() == minIncoming) {
                    roots.add(node);
                }
            }
        }

        // BFS from roots to assign layers
        Queue<String> queue = new LinkedList<>(roots);
        for (String root : roots) {
            layerMap.put(root, 0);
        }

        while (!queue.isEmpty()) {
            String current = queue.poll();
            int currentLayer = layerMap.get(current);

            for (String dep : graph.getDependencies(current)) {
                if (!allNodes.contains(dep)) continue;
                int newLayer = currentLayer + 1;
                if (!layerMap.containsKey(dep) || layerMap.get(dep) < newLayer) {
                    layerMap.put(dep, newLayer);
                    queue.add(dep);
                }
            }
        }

        // Handle any unvisited nodes
        for (String node : allNodes) {
            if (!layerMap.containsKey(node)) {
                layerMap.put(node, 0);
            }
        }

        return layerMap;
    }

    /**
     * Simple node ordering within layers to reduce edge crossings.
     * Uses barycenter heuristic.
     */
    private void orderNodesInLayers(Map<Integer, List<String>> layers, DependencyGraph graph) {
        List<Integer> layerKeys = new ArrayList<>(layers.keySet());
        Collections.sort(layerKeys);

        if (layerKeys.size() <= 1) return;

        // Forward pass: order by average position of dependencies in previous layer
        for (int i = 1; i < layerKeys.size(); i++) {
            List<String> prevLayer = layers.get(layerKeys.get(i - 1));
            List<String> currentLayer = layers.get(layerKeys.get(i));

            Map<String, Double> barycenters = new HashMap<>();
            for (String node : currentLayer) {
                List<String> dependents = graph.getDependents(node);
                double sum = 0;
                int count = 0;
                for (String dep : dependents) {
                    int idx = prevLayer.indexOf(dep);
                    if (idx >= 0) {
                        sum += idx;
                        count++;
                    }
                }
                barycenters.put(node, count > 0 ? sum / count : prevLayer.size() / 2.0);
            }

            currentLayer.sort(Comparator.comparingDouble(n -> barycenters.getOrDefault(n, 0.0)));
        }
    }

    /**
     * Compute sequence diagram layout (vertical chain).
     */
    public HashMap<String, Point> computeSequenceLayout(DependencyGraph graph) {
        HashMap<String, Point> positions = new HashMap<>();
        if (graph.isEmpty()) return positions;

        List<String> sorted = graph.topologicalSort();

        int x = PADDING + NODE_WIDTH / 2 + 100;
        int y = PADDING + NODE_HEIGHT / 2;

        for (String node : sorted) {
            positions.put(node, new Point(x, y));
            y += NODE_HEIGHT + V_SPACING;
        }

        return positions;
    }

    public static int getNodeWidth() { return NODE_WIDTH; }
    public static int getNodeHeight() { return NODE_HEIGHT; }
}
