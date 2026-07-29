package org.mindflow.controller;

import org.mindflow.model.*;
import java.awt.*;
import java.util.*;

public class SelectionController {

    private final Set<Node> selectedNodes;
    private final java.util.List<SelectionListener> listeners;

    public SelectionController() {
        this.selectedNodes = new LinkedHashSet<>();
        this.listeners = new ArrayList<>();
    }

    public Set<Node> getSelectedNodes() { return selectedNodes; }

    public Node getPrimarySelection() {
        return selectedNodes.isEmpty() ? null : selectedNodes.iterator().next();
    }

    public void select(Node node) {
        selectedNodes.clear();
        selectedNodes.add(node);
        fireSelectionChanged();
    }

    public void addToSelection(Node node) {
        selectedNodes.add(node);
        fireSelectionChanged();
    }

    public void removeFromSelection(Node node) {
        selectedNodes.remove(node);
        fireSelectionChanged();
    }

    public void toggleSelection(Node node) {
        if (selectedNodes.contains(node)) {
            selectedNodes.remove(node);
        } else {
            selectedNodes.add(node);
        }
        fireSelectionChanged();
    }

    public void selectAll(java.util.List<Node> nodes) {
        selectedNodes.clear();
        selectedNodes.addAll(nodes);
        fireSelectionChanged();
    }

    public void clearSelection() {
        selectedNodes.clear();
        fireSelectionChanged();
    }

    public boolean isSelected(Node node) {
        return selectedNodes.contains(node);
    }

    public int getSelectionCount() {
        return selectedNodes.size();
    }

    public void addSelectionListener(SelectionListener listener) {
        listeners.add(listener);
    }

    private void fireSelectionChanged() {
        for (SelectionListener l : listeners) {
            l.onSelectionChanged(Set.copyOf(selectedNodes));
        }
    }

    @FunctionalInterface
    public interface SelectionListener {
        void onSelectionChanged(Set<Node> selectedNodes);
    }
}
