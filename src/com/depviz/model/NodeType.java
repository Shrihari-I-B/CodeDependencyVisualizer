package com.depviz.model;

import java.awt.Color;

/**
 * Enum representing the type of a node in the dependency graph.
 */
public enum NodeType {
    CLASS(new Color(38, 79, 120), new Color(55, 110, 170), "Class"),
    INTERFACE(new Color(104, 33, 122), new Color(140, 60, 170), "Interface"),
    FILE(new Color(30, 113, 69), new Color(50, 150, 90), "File");

    private final Color fillColor;
    private final Color highlightColor;
    private final String label;

    NodeType(Color fillColor, Color highlightColor, String label) {
        this.fillColor = fillColor;
        this.highlightColor = highlightColor;
        this.label = label;
    }

    public Color getFillColor() { return fillColor; }
    public Color getHighlightColor() { return highlightColor; }
    public String getLabel() { return label; }
}
