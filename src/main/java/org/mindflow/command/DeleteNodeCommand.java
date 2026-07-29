package org.mindflow.command;

import org.mindflow.model.MindMap;
import org.mindflow.model.Node;
import java.util.ArrayList;
import java.util.List;

public class DeleteNodeCommand implements Command {
    private final MindMap mindMap;
    private final List<Node> nodesToDelete;
    private final Node parent;
    private final int[] indices;
    private final List<Node> backupNodes;

    public DeleteNodeCommand(MindMap mindMap, Node node) {
        this.mindMap = mindMap;
        this.nodesToDelete = List.of(node);
        this.parent = node.getParent();
        this.indices = new int[]{parent.getChildren().indexOf(node)};
        this.backupNodes = List.of(node.deepCopy());
    }

    public DeleteNodeCommand(MindMap mindMap, List<Node> nodes) {
        this.mindMap = mindMap;
        this.nodesToDelete = new ArrayList<>(nodes);
        this.parent = nodes.get(0).getParent();
        this.indices = new int[nodes.size()];
        this.backupNodes = new ArrayList<>();
        for (int i = 0; i < nodes.size(); i++) {
            indices[i] = parent.getChildren().indexOf(nodes.get(i));
            backupNodes.add(nodes.get(i).deepCopy());
        }
    }

    @Override
    public void execute() {
        for (Node node : nodesToDelete) {
            node.getParent().removeChild(node);
        }
        mindMap.markModified();
        mindMap.fireChanged();
    }

    @Override
    public void undo() {
        for (int i = 0; i < backupNodes.size(); i++) {
            Node restored = backupNodes.get(i).deepCopy();
            int idx = Math.min(indices[i], parent.getChildren().size());
            parent.addChild(idx, restored);
        }
        mindMap.markModified();
        mindMap.fireChanged();
    }

    @Override
    public void redo() {
        execute();
    }

    @Override
    public String getDescription() {
        return "Delete Node" + (nodesToDelete.size() > 1 ? "s (" + nodesToDelete.size() + ")" : "");
    }
}
