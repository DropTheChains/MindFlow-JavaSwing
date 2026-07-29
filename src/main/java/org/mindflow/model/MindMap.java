package org.mindflow.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MindMap {
    private String title;
    private Node root;
    private MapTheme theme;
    private Connection defaultConnection;
    private LocalDateTime created;
    private LocalDateTime modified;
    private final List<MindMapChangeListener> listeners;

    public MindMap(String title) {
        this.title = title;
        this.root = new Node("Central Topic");
        this.theme = MapTheme.createDefaultDark();
        this.defaultConnection = new Connection();
        this.created = LocalDateTime.now();
        this.modified = LocalDateTime.now();
        this.listeners = new ArrayList<>();
    }

    public String getTitle() { return title; }
    public void setTitle(String title) {
        this.title = title;
        markModified();
    }

    public Node getRoot() { return root; }
    public void setRoot(Node root) {
        this.root = root;
        markModified();
        fireChanged();
    }

    public MapTheme getTheme() { return theme; }
    public void setTheme(MapTheme theme) {
        this.theme = theme;
        markModified();
        fireChanged();
    }

    public Connection getDefaultConnection() { return defaultConnection; }

    public LocalDateTime getCreated() { return created; }
    public LocalDateTime getModified() { return modified; }

    public void markModified() {
        this.modified = LocalDateTime.now();
    }

    public void addChangeListener(MindMapChangeListener listener) {
        listeners.add(listener);
    }

    public void removeChangeListener(MindMapChangeListener listener) {
        listeners.remove(listener);
    }

    public void fireChanged() {
        for (MindMapChangeListener l : listeners) {
            l.onChanged(this);
        }
    }

    public List<Node> getAllNodes() {
        List<Node> all = new ArrayList<>();
        collectNodes(root, all);
        return all;
    }

    private void collectNodes(Node node, List<Node> list) {
        list.add(node);
        if (!node.isCollapsed()) {
            for (Node child : node.getChildren()) {
                collectNodes(child, list);
            }
        }
    }

    @FunctionalInterface
    public interface MindMapChangeListener {
        void onChanged(MindMap map);
    }
}
