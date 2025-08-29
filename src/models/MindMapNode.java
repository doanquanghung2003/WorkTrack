package models;

import java.util.ArrayList;
import java.util.List;

public class MindMapNode {
    private String text;
    private MindMapNode parent;
    private List<MindMapNode> children = new ArrayList<>();
    private boolean expanded = true;

    public MindMapNode(String text) {
        this.text = text;
    }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public MindMapNode getParent() { return parent; }
    public void setParent(MindMapNode parent) { this.parent = parent; }

    public List<MindMapNode> getChildren() { return children; }

    public void addChild(MindMapNode child) {
        child.setParent(this);
        children.add(child);
    }

    public void removeChild(MindMapNode child) {
        children.remove(child);
    }

    public boolean isExpanded() { return expanded; }
    public void setExpanded(boolean expanded) { this.expanded = expanded; }
}