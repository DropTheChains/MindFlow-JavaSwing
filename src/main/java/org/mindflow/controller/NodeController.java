package org.mindflow.controller;

import org.mindflow.command.*;
import org.mindflow.model.*;

import java.util.*;

public class NodeController {

    private final MindMap mindMap;
    private final CommandManager commandManager;

    public NodeController(MindMap mindMap, CommandManager commandManager) {
        this.mindMap = mindMap;
        this.commandManager = commandManager;
    }

    public Node createNode(String text, Node parent) {
        return createNode(text, parent, -1);
    }

    public Node createNode(String text, Node parent, int index) {
        Node node = new Node(text);
        node.setStyle(getDefaultStyle(parent.getDepth() + 1));
        commandManager.execute(new AddNodeCommand(mindMap, parent, node, index));
        return node;
    }

    public void deleteNode(Node node) {
        if (node.isRoot()) return;
        commandManager.execute(new DeleteNodeCommand(mindMap, node));
    }

    public void deleteNodes(Collection<Node> nodes) {
        List<Node> validNodes = nodes.stream()
            .filter(n -> !n.isRoot())
            .toList();
        if (!validNodes.isEmpty()) {
            commandManager.execute(new DeleteNodeCommand(mindMap, validNodes));
        }
    }

    public void renameNode(Node node, String newText) {
        if (newText != null && !newText.trim().isEmpty()) {
            commandManager.execute(new EditNodeCommand(mindMap, node, newText.trim()));
        }
    }

    public void moveNode(Node node, int x, int y) {
        commandManager.execute(new MoveNodeCommand(mindMap, node, x, y));
    }

    public void toggleCollapse(Node node) {
        node.setCollapsed(!node.isCollapsed());
        mindMap.markModified();
        mindMap.fireChanged();
    }

    private NodeStyle getDefaultStyle(int depth) {
        NodeStyle style = new NodeStyle();
        style.setBackgroundColor(mindMap.getTheme().getNodeColor(depth));
        return style;
    }
}
