package org.mindflow.controller;

import org.mindflow.command.*;
import org.mindflow.model.*;

import java.awt.*;
import java.util.*;

public class DragController {

    private final MindMap mindMap;
    private final CommandManager commandManager;
    private boolean dragging;
    private final Map<Node, Point> originalPositions;

    public DragController(MindMap mindMap, CommandManager commandManager) {
        this.mindMap = mindMap;
        this.commandManager = commandManager;
        this.originalPositions = new HashMap<>();
    }

    public boolean isDragging() { return dragging; }

    public void startDrag(Collection<Node> nodes) {
        dragging = true;
        originalPositions.clear();
        for (Node n : nodes) {
            originalPositions.put(n, new Point(n.getX(), n.getY()));
        }
    }

    public void drag(Collection<Node> nodes, int dx, int dy) {
        for (Node n : nodes) {
            Point orig = originalPositions.get(n);
            if (orig != null) {
                n.setX(orig.x + dx);
                n.setY(orig.y + dy);
            }
        }
        mindMap.fireChanged();
    }

    public void endDrag() {
        if (!dragging) return;

        for (var entry : originalPositions.entrySet()) {
            Node node = entry.getKey();
            Point orig = entry.getValue();
            if (node.getX() != orig.x || node.getY() != orig.y) {
                commandManager.execute(new MoveNodeCommand(mindMap, node, node.getX(), node.getY()));
            }
        }

        dragging = false;
        originalPositions.clear();
    }

    public void cancelDrag() {
        for (var entry : originalPositions.entrySet()) {
            Node node = entry.getKey();
            Point orig = entry.getValue();
            node.setX(orig.x);
            node.setY(orig.y);
        }
        dragging = false;
        originalPositions.clear();
        mindMap.fireChanged();
    }
}
