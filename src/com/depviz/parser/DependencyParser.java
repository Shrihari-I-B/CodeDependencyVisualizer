package com.depviz.parser;

import com.depviz.model.DependencyGraph;
import com.depviz.model.NodeInfo;
import com.depviz.model.NodeType;

import java.io.*;
import java.util.*;

/**
 * Parses Java source files to extract class/interface declarations
 * and dependencies (imports, new, extends, implements).
 */
public class DependencyParser {

    /**
     * Parse all given Java files and build a DependencyGraph.
     */
    public DependencyGraph parse(List<File> javaFiles) {
        DependencyGraph graph = new DependencyGraph();

        // First pass: register all class/interface names
        Map<String, File> classToFile = new HashMap<>();
        Map<String, String> classToPackage = new HashMap<>();
        Map<String, NodeType> classToType = new HashMap<>();

        for (File file : javaFiles) {
            parseDeclarations(file, classToFile, classToPackage, classToType);
        }

        // Create nodes for all discovered classes
        for (Map.Entry<String, File> entry : classToFile.entrySet()) {
            String className = entry.getKey();
            NodeType type = classToType.getOrDefault(className, NodeType.CLASS);
            NodeInfo info = new NodeInfo(className, type, entry.getValue().getAbsolutePath());
            info.setPackageName(classToPackage.getOrDefault(className, ""));
            graph.addNode(className, info);
        }

        // Second pass: extract dependencies
        for (File file : javaFiles) {
            parseDependencies(file, graph, classToFile.keySet());
        }

        return graph;
    }

    /**
     * First pass: find class/interface declarations and package names.
     */
    private void parseDeclarations(File file, Map<String, File> classToFile,
                                   Map<String, String> classToPackage,
                                   Map<String, NodeType> classToType) {
        String packageName = "";
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();

                // Skip comments
                if (trimmed.startsWith("//") || trimmed.startsWith("*") || trimmed.startsWith("/*")) {
                    continue;
                }

                // Detect package
                if (trimmed.startsWith("package ")) {
                    packageName = trimmed.substring(8).replace(";", "").trim();
                }

                // Detect class declaration
                if (containsDeclaration(trimmed, "class")) {
                    String className = extractDeclarationName(trimmed, "class");
                    if (className != null && !className.isEmpty()) {
                        classToFile.put(className, file);
                        classToPackage.put(className, packageName);
                        classToType.put(className, NodeType.CLASS);
                    }
                }

                // Detect interface declaration
                if (containsDeclaration(trimmed, "interface")) {
                    String interfaceName = extractDeclarationName(trimmed, "interface");
                    if (interfaceName != null && !interfaceName.isEmpty()) {
                        classToFile.put(interfaceName, file);
                        classToPackage.put(interfaceName, packageName);
                        classToType.put(interfaceName, NodeType.INTERFACE);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading file: " + file.getAbsolutePath());
        }
    }

    /**
     * Check if a line contains a class/interface declaration keyword properly.
     */
    private boolean containsDeclaration(String line, String keyword) {
        // Must contain the keyword as a separate word
        int idx = line.indexOf(keyword + " ");
        if (idx < 0) return false;
        // Check it's preceded by space, start of line, or access modifier
        if (idx > 0) {
            char before = line.charAt(idx - 1);
            return before == ' ' || before == '\t';
        }
        return true;
    }

    /**
     * Extract the class/interface name from a declaration line.
     */
    private String extractDeclarationName(String line, String keyword) {
        int idx = line.indexOf(keyword + " ");
        if (idx < 0) return null;

        String after = line.substring(idx + keyword.length() + 1).trim();
        // Name ends at space, {, <, or end of string
        StringBuilder name = new StringBuilder();
        for (char c : after.toCharArray()) {
            if (Character.isLetterOrDigit(c) || c == '_') {
                name.append(c);
            } else {
                break;
            }
        }
        return name.toString();
    }

    /**
     * Second pass: extract dependencies for each file's declared classes.
     */
    private void parseDependencies(File file, DependencyGraph graph, Set<String> knownClasses) {
        String currentClass = null;
        List<String> importedClasses = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();

                // Skip comments
                if (trimmed.startsWith("//") || trimmed.startsWith("*") || trimmed.startsWith("/*")) {
                    continue;
                }

                // Detect current class
                if (containsDeclaration(trimmed, "class")) {
                    currentClass = extractDeclarationName(trimmed, "class");
                } else if (containsDeclaration(trimmed, "interface")) {
                    currentClass = extractDeclarationName(trimmed, "interface");
                }

                // 1. Import statements
                if (trimmed.startsWith("import ")) {
                    String importLine = trimmed.substring(7).replace(";", "").trim();
                    // Extract class name (last segment)
                    int lastDot = importLine.lastIndexOf('.');
                    String importedName = (lastDot >= 0) ? importLine.substring(lastDot + 1) : importLine;
                    if (!importedName.equals("*")) {
                        importedClasses.add(importedName);
                    }
                }

                // Only process dependencies if we know the current class
                if (currentClass == null) continue;

                // 2. Extends
                if (trimmed.contains(" extends ")) {
                    String afterExtends = trimmed.substring(trimmed.indexOf(" extends ") + 9).trim();
                    String parentName = extractFirstIdentifier(afterExtends);
                    if (parentName != null && knownClasses.contains(parentName)) {
                        graph.addEdge(currentClass, parentName);
                    }
                }

                // 3. Implements
                if (trimmed.contains(" implements ")) {
                    String afterImpl = trimmed.substring(trimmed.indexOf(" implements ") + 12).trim();
                    // May implement multiple interfaces separated by commas
                    // Remove everything after '{'
                    int braceIdx = afterImpl.indexOf('{');
                    if (braceIdx >= 0) {
                        afterImpl = afterImpl.substring(0, braceIdx);
                    }
                    String[] interfaces = afterImpl.split(",");
                    for (String iface : interfaces) {
                        String ifaceName = iface.trim().split("[<\\s]")[0];
                        if (!ifaceName.isEmpty() && knownClasses.contains(ifaceName)) {
                            graph.addEdge(currentClass, ifaceName);
                        }
                    }
                }

                // 4. Object creation: new ClassName(
                if (trimmed.contains("new ")) {
                    int searchFrom = 0;
                    while (true) {
                        int newIdx = trimmed.indexOf("new ", searchFrom);
                        if (newIdx < 0) break;
                        String afterNew = trimmed.substring(newIdx + 4).trim();
                        String createdName = extractFirstIdentifier(afterNew);
                        if (createdName != null && knownClasses.contains(createdName)) {
                            graph.addEdge(currentClass, createdName);
                        }
                        searchFrom = newIdx + 4;
                    }
                }
            }

            // Add import-based edges
            if (currentClass != null) {
                // Find all classes declared in this file
                // Re-scan briefly for all class names in this file
                List<String> fileClasses = getClassesInFile(file);
                for (String cls : fileClasses) {
                    for (String imported : importedClasses) {
                        if (knownClasses.contains(imported)) {
                            graph.addEdge(cls, imported);
                        }
                    }
                }
            }

        } catch (IOException e) {
            System.err.println("Error parsing file: " + file.getAbsolutePath());
        }
    }

    /**
     * Extract the first Java identifier from a string.
     */
    private String extractFirstIdentifier(String text) {
        StringBuilder sb = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (Character.isLetterOrDigit(c) || c == '_') {
                sb.append(c);
            } else {
                break;
            }
        }
        return sb.length() > 0 ? sb.toString() : null;
    }

    /**
     * Get all class/interface names declared in a file (quick scan).
     */
    private List<String> getClassesInFile(File file) {
        List<String> classes = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.startsWith("//") || trimmed.startsWith("*")) continue;
                if (containsDeclaration(trimmed, "class")) {
                    String name = extractDeclarationName(trimmed, "class");
                    if (name != null) classes.add(name);
                }
                if (containsDeclaration(trimmed, "interface")) {
                    String name = extractDeclarationName(trimmed, "interface");
                    if (name != null) classes.add(name);
                }
            }
        } catch (IOException e) {
            // ignore
        }
        return classes;
    }
}
