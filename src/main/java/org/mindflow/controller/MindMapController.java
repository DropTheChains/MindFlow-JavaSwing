package org.mindflow.controller;

import org.mindflow.command.*;
import org.mindflow.model.*;
import org.mindflow.service.*;
import org.mindflow.view.*;

import javax.swing.*;
import java.awt.event.*;
import java.io.File;

public class MindMapController {

    private MindMap mindMap;
    private final CommandManager commandManager;
    private MindMapPanel mindMapPanel;
    private MainFrame mainFrame;

    private final FileService fileService;
    private final ExportService exportService;

    private File currentFile;

    public MindMapController(MindMap mindMap) {
        this.mindMap = mindMap;
        this.commandManager = new CommandManager();
        this.fileService = new FileService();
        this.exportService = new ExportService();
    }

    public void setMindMapPanel(MindMapPanel panel) { this.mindMapPanel = panel; }
    public void setMainFrame(MainFrame frame) { this.mainFrame = frame; }

    public MindMap getMindMap() { return mindMap; }
    public CommandManager getCommandManager() { return commandManager; }

    // ---- Node Operations ----

    public void addChild(Node parent) {
        Node child = new Node("New Topic");
        NodeStyle style = new NodeStyle();
        style.setBackgroundColor(mindMap.getTheme().getNodeColor(parent.getDepth() + 1));
        child.setStyle(style);
        commandManager.execute(new AddNodeCommand(mindMap, parent, child, -1));
        if (mindMapPanel != null) mindMapPanel.autoLayout();
    }

    public void addSibling(Node node) {
        if (node.isRoot()) {
            addChild(node);
            return;
        }
        Node parent = node.getParent();
        int idx = parent.getChildren().indexOf(node) + 1;
        Node sibling = new Node("New Topic");
        commandManager.execute(new AddNodeCommand(mindMap, parent, sibling, idx));
        if (mindMapPanel != null) mindMapPanel.autoLayout();
    }

    public void deleteNode(Node node) {
        if (node.isRoot()) return;
        commandManager.execute(new DeleteNodeCommand(mindMap, node));
        if (mindMapPanel != null) mindMapPanel.autoLayout();
    }

    public void editNode(Node node, String newText) {
        if (!newText.isEmpty() && !newText.equals(node.getText())) {
            commandManager.execute(new EditNodeCommand(mindMap, node, newText));
        }
    }

    public void toggleCollapse(Node node) {
        node.setCollapsed(!node.isCollapsed());
        mindMap.fireChanged();
        if (mindMapPanel != null) mindMapPanel.autoLayout();
    }

    // ---- File Operations ----

    public void newMap() {
        mindMap = new MindMap("Untitled");
        commandManager.clear();
        currentFile = null;
        if (mindMapPanel != null) {
            mindMapPanel.setMindMap(mindMap);
            mindMapPanel.autoLayout();
        }
    }

    public void save(File file) throws Exception {
        fileService.save(mindMap, file);
        commandManager.markClean();
        currentFile = file;
    }

    public void load(File file) throws Exception {
        MindMap loaded = fileService.load(file);
        mindMap = loaded;
        commandManager.clear();
        currentFile = file;
        if (mindMapPanel != null) {
            mindMapPanel.setMindMap(mindMap);
            mindMapPanel.autoLayout();
        }
    }

    public File getCurrentFile() { return currentFile; }

    public ExportService getExportService() { return exportService; }
}
