package com.depviz.model;

import java.util.*;

/**
 * Graph data structure storing class dependencies using adjacency lists.
 */
public class DependencyGraph {
    private final HashMap<String, List<String>> adjacency;      // forward: A depends on B
    private final HashMap<String, List<String>> reverseAdj;     // reverse: B is used by A
    private final HashMap<String, NodeInfo> nodeInfoMap;

    public DependencyGraph() {
        this.adjacency = new HashMap<>();
        this.reverseAdj = new HashMap<>();
        this.nodeInfoMap = new HashMap<>();
    }

    /**
     * Add a node to the graph.
     */
    public void addNode(String name, NodeInfo info) {
        adjacency.putIfAbsent(name, new ArrayList<>());
        reverseAdj.putIfAbsent(name, new ArrayList<>());
        nodeInfoMap.put(name, info);
    }

    /**
     * Add a directed edge: 'from' depends on 'to'.
     */
    public void addEdge(String from, String to) {
        // Ensure both nodes exist
        adjacency.putIfAbsent(from, new ArrayList<>());
        adjacency.putIfAbsent(to, new ArrayList<>());
        reverseAdj.putIfAbsent(from, new ArrayList<>());
        reverseAdj.putIfAbsent(to, new ArrayList<>());

        // Only add if not duplicate and not self-loop
        if (!from.equals(to) && !adjacency.get(from).contains(to)) {
            adjacency.get(from).add(to);
            reverseAdj.get(to).add(from);
        }
    }

    /**
     * Get all classes that 'name' depends on.
     */
    public List<String> getDependencies(String name) {
        return adjacency.getOrDefault(name, Collections.emptyList());
    }

    /**
     * Get all classes that depend on 'name' (used-by).
     */
    public List<String> getDependents(String name) {
        return reverseAdj.getOrDefault(name, Collections.emptyList());
    }

    /**
     * Get all node names.
     */
    public Set<String> getAllNodes() {
        return nodeInfoMap.keySet();
    }

    /**
     * Get node info for a given name.
     */
    public NodeInfo getNodeInfo(String name) {
        return nodeInfoMap.get(name);
    }

    /**
     * Get the full adjacency map.
     */
    public HashMap<String, List<String>> getAdjacency() {
        return adjacency;
    }

    /**
     * Get all unique package names.
     */
    public Set<String> getAllPackages() {
        Set<String> packages = new TreeSet<>();
        for (NodeInfo info : nodeInfoMap.values()) {
            if (info.getPackageName() != null && !info.getPackageName().isEmpty()) {
                packages.add(info.getPackageName());
            }
        }
        return packages;
    }

    /**
     * Get nodes belonging to a specific package.
     */
    public List<String> getNodesByPackage(String packageName) {
        List<String> nodes = new ArrayList<>();
        for (Map.Entry<String, NodeInfo> entry : nodeInfoMap.entrySet()) {
            if (packageName.equals(entry.getValue().getPackageName())) {
                nodes.add(entry.getKey());
            }
        }
        return nodes;
    }

    /**
     * Topological sort using Kahn's algorithm.
     * Returns nodes in dependency order (roots first).
     */
    public List<String> topologicalSort() {
        Map<String, Integer> inDegree = new HashMap<>();
        for (String node : adjacency.keySet()) {
            inDegree.putIfAbsent(node, 0);
        }
        for (Map.Entry<String, List<String>> entry : adjacency.entrySet()) {
            for (String dep : entry.getValue()) {
                inDegree.put(dep, inDegree.getOrDefault(dep, 0) + 1);
            }
        }

        Queue<String> queue = new LinkedList<>();
        for (Map.Entry<String, Integer> entry : inDegree.entrySet()) {
            if (entry.getValue() == 0) {
                queue.add(entry.getKey());
            }
        }

        List<String> sorted = new ArrayList<>();
        while (!queue.isEmpty()) {
            String current = queue.poll();
            sorted.add(current);
            for (String dep : adjacency.getOrDefault(current, Collections.emptyList())) {
                inDegree.put(dep, inDegree.get(dep) - 1);
                if (inDegree.get(dep) == 0) {
                    queue.add(dep);
                }
            }
        }

        // Add any remaining nodes (in cycles)
        for (String node : adjacency.keySet()) {
            if (!sorted.contains(node)) {
                sorted.add(node);
            }
        }

        return sorted;
    }

    /**
     * Get total edge count.
     */
    public int getEdgeCount() {
        int count = 0;
        for (List<String> deps : adjacency.values()) {
            count += deps.size();
        }
        return count;
    }

    /**
     * Check if graph has any nodes.
     */
    public boolean isEmpty() {
        return nodeInfoMap.isEmpty();
    }

    /**
     * Clear the graph.
     */
    public void clear() {
        adjacency.clear();
        reverseAdj.clear();
        nodeInfoMap.clear();
    }
}
