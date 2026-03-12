package com.depviz.parser;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Recursively scans a directory for .java source files.
 */
public class ProjectScanner {

    /**
     * Scan a project folder and return all .java files found.
     */
    public List<File> scanProjectFolder(File rootDir) {
        List<File> javaFiles = new ArrayList<>();
        if (rootDir == null || !rootDir.exists() || !rootDir.isDirectory()) {
            return javaFiles;
        }
        scanRecursive(rootDir, javaFiles);
        return javaFiles;
    }

    private void scanRecursive(File dir, List<File> result) {
        File[] children = dir.listFiles();
        if (children == null) return;

        for (File child : children) {
            if (child.isDirectory()) {
                // Skip common non-source directories
                String name = child.getName();
                if (!name.equals(".git") && !name.equals(".idea") && !name.equals("node_modules")
                        && !name.equals("build") && !name.equals("out") && !name.equals("bin")
                        && !name.equals("target") && !name.equals(".gradle")) {
                    scanRecursive(child, result);
                }
            } else if (child.getName().endsWith(".java")) {
                result.add(child);
            }
        }
    }
}
