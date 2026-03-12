package com.depviz.model;

import java.util.ArrayList;
import java.util.List;

/**
 * POJO storing metadata about a single Java class/interface/file node.
 */
public class NodeInfo {
    private String name;
    private NodeType type;
    private String filePath;
    private String packageName;
    private List<String> methods;
    private List<String> fields;
    private boolean isAbstract;

    public NodeInfo(String name, NodeType type, String filePath) {
        this.name = name;
        this.type = type;
        this.filePath = filePath;
        this.packageName = "";
        this.methods = new ArrayList<>();
        this.fields = new ArrayList<>();
        this.isAbstract = false;
    }

    // Getters and setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public NodeType getType() { return type; }
    public void setType(NodeType type) { this.type = type; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public String getPackageName() { return packageName; }
    public void setPackageName(String packageName) { this.packageName = packageName; }

    public List<String> getMethods() { return methods; }
    public void setMethods(List<String> methods) { this.methods = methods; }

    public List<String> getFields() { return fields; }
    public void setFields(List<String> fields) { this.fields = fields; }

    public boolean isAbstract() { return isAbstract; }
    public void setAbstract(boolean isAbstract) { this.isAbstract = isAbstract; }

    public void addMethod(String method) { this.methods.add(method); }
    public void addField(String field) { this.fields.add(field); }

    @Override
    public String toString() {
        return "[" + type.getLabel() + "] " + name;
    }
}
