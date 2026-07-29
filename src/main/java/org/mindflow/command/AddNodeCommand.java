package org.mindflow.command;

import org.mindflow.model.MindMap;
import org.mindflow.model.Node;

public class AddNodeCommand implements Command {
    private final MindMap mindMap;
    private final Node parent;
    private final Node newNode;
    private final int index;
    private String nodeId;

    public AddNodeCommand(MindMap mindMap, Node parent, Node newNode, int index) {
        this.mindMap = mindMap;
        this.parent = parent;
        this.newNode = newNode;
        this.index = index;
    }

    @Override
    public void execute() {
        int idx = index >= 0 ? index : parent.getChildren().size();
        parent.addChild(idx, newNode);
        nodeId = newNode.getId();
        mindMap.markModified();
        mindMap.fireChanged();
    }

    @Override
    public void undo() {
        Node node = findNode();
        if (node != null) {
            node.getParent().removeChild(node);
            mindMap.markModified();
            mindMap.fireChanged();
        }
    }

    @Override
    public void redo() {
        execute();
    }

    @Override
    public String getDescription() {
        return "Add Node: " + newNode.getText();
    }

    private Node findNode() {
        return mindMap.getAllNodes().stream()
            .filter(n -> n.getId().equals(nodeId))
            .findFirst().orElse(null);
    }
}
