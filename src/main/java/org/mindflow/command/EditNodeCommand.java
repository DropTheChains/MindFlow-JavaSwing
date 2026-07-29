package org.mindflow.command;

import org.mindflow.model.MindMap;
import org.mindflow.model.Node;

public class EditNodeCommand implements Command {
    private final MindMap mindMap;
    private final Node node;
    private final String oldText;
    private final String newText;

    public EditNodeCommand(MindMap mindMap, Node node, String newText) {
        this.mindMap = mindMap;
        this.node = node;
        this.oldText = node.getText();
        this.newText = newText;
    }

    @Override
    public void execute() {
        node.setText(newText);
        mindMap.markModified();
        mindMap.fireChanged();
    }

    @Override
    public void undo() {
        node.setText(oldText);
        mindMap.markModified();
        mindMap.fireChanged();
    }

    @Override
    public void redo() {
        node.setText(newText);
        mindMap.markModified();
        mindMap.fireChanged();
    }

    @Override
    public String getDescription() {
        return "Edit Node: " + oldText + " -> " + newText;
    }
}
