package org.mindflow.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Node {
    private final String id;
    private String text;
    private int x;
    private int y;
    private int width;
    private int height;
    private NodeStyle style;
    private Node parent;
    private final List<Node> children;
    private boolean collapsed;
    private int depth;

    public Node(String text) {
        this.id = UUID.randomUUID().toString();
        this.text = text;
        this.x = 0;
        this.y = 0;
        this.width = 120;
        this.height = 40;
        this.style = new NodeStyle();
        this.children = new ArrayList<>();
        this.collapsed = false;
        this.depth = 0;
    }

    public String getId() { return id; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public int getX() { return x; }
    public void setX(int x) { this.x = x; }

    public int getY() { return y; }
    public void setY(int y) { this.y = y; }

    public int getWidth() { return width; }
    public void setWidth(int w) { this.width = w; }

    public int getHeight() { return height; }
    public void setHeight(int h) { this.height = h; }

    public int getCenterX() { return x + width / 2; }
    public int getCenterY() { return y + height / 2; }

    public NodeStyle getStyle() { return style; }
    public void setStyle(NodeStyle style) { this.style = style; }

    public Node getParent() { return parent; }
    public void setParent(Node parent) { this.parent = parent; }

    public List<Node> getChildren() { return children; }

    public void addChild(Node child) {
        children.add(child);
        child.parent = this;
        child.depth = this.depth + 1;
    }

    public void addChild(int index, Node child) {
        children.add(index, child);
        child.parent = this;
        child.depth = this.depth + 1;
    }

    public void removeChild(Node child) {
        children.remove(child);
        child.parent = null;
    }

    public boolean isCollapsed() { return collapsed; }
    public void setCollapsed(boolean collapsed) { this.collapsed = collapsed; }

    public int getDepth() { return depth; }
    public void setDepth(int depth) { this.depth = depth; }

    public boolean isLeaf() { return children.isEmpty(); }

    public boolean isRoot() { return parent == null; }

    public boolean containsPoint(int px, int py) {
        return px >= x && px <= x + width && py >= y && py <= y + height;
    }

    public Node deepCopy() {
        Node copy = new Node(this.text);
        copy.x = this.x;
        copy.y = this.y;
        copy.width = this.width;
        copy.height = this.height;
        copy.style = this.style.clone();
        copy.collapsed = this.collapsed;
        copy.depth = this.depth;
        for (Node child : this.children) {
            Node childCopy = child.deepCopy();
            copy.addChild(childCopy);
        }
        return copy;
    }

    @Override
    public String toString() {
        return text;
    }
}
