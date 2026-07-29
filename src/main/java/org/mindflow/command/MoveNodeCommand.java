package org.mindflow.command;

import org.mindflow.model.MindMap;
import org.mindflow.model.Node;

public class MoveNodeCommand implements Command {
    private final MindMap mindMap;
    private final Node node;
    private final int oldX, oldY;
    private final int newX, newY;
    private final Node oldParent;
    private final int oldIndex;

    public MoveNodeCommand(MindMap mindMap, Node node, int newX, int newY) {
        this.mindMap = mindMap;
        this.node = node;
        this.oldX = node.getX();
        this.oldY = node.getY();
        this.newX = newX;
        this.newY = newY;
        this.oldParent = node.getParent();
        this.oldIndex = oldParent != null ? oldParent.getChildren().indexOf(node) : -1;
    }

    @Override
    public void execute() {
        node.setX(newX);
        node.setY(newY);
        mindMap.markModified();
        mindMap.fireChanged();
    }

    @Override
    public void undo() {
        node.setX(oldX);
        node.setY(oldY);
        mindMap.markModified();
        mindMap.fireChanged();
    }

    @Override
    public void redo() {
        execute();
    }

    @Override
    public String getDescription() {
        return "Move Node";
    }
}
