package org.mindflow.view;

import org.mindflow.command.*;
import org.mindflow.controller.*;
import org.mindflow.model.*;
import org.mindflow.service.*;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.*;
import java.io.File;

public class MainFrame extends JFrame {

    private MindMap mindMap;
    private CommandManager commandManager;
    private MindMapPanel mindMapPanel;
    private SidePanel sidePanel;
    private JLabel statusLabel;
    private JLabel zoomLabel;

    private FileService fileService;
    private ExportService exportService;

    private File currentFile;

    public MainFrame() {
        this.mindMap = new MindMap("Untitled");
        this.commandManager = new CommandManager();

        initServices();
        initUI();
        initMenuBar();
        initToolbar();
        initStatusBar();

        setTitle("MindFlow - " + mindMap.getTitle());
        setSize(1280, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        mindMapPanel.autoLayout();
        mindMapPanel.zoomToFit();
    }

    private void initServices() {
        fileService = new FileService();
        exportService = new ExportService();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        mindMapPanel = new MindMapPanel(mindMap, commandManager);
        JScrollPane scrollPane = new JScrollPane(mindMapPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(20);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(20);

        sidePanel = new SidePanel(mindMapPanel);

        mindMapPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                SwingUtilities.invokeLater(() -> {
                    var sel = mindMapPanel.getSelectedNodes();
                    if (!sel.isEmpty()) {
                        sidePanel.updateForSelection(sel.iterator().next());
                    } else {
                        sidePanel.clearSelection();
                    }
                });
            }
        });

        add(scrollPane, BorderLayout.CENTER);
        add(sidePanel, BorderLayout.EAST);
    }

    private void initMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // File menu
        JMenu fileMenu = new JMenu("File");
        fileMenu.add(menuItem("New", "control N", e -> newMap()));
        fileMenu.add(menuItem("Open...", "control O", e -> openFile()));
        fileMenu.add(menuItem("Save", "control S", e -> saveFile()));
        fileMenu.add(menuItem("Save As...", "control shift S", e -> saveFileAs()));
        fileMenu.addSeparator();

        JMenu exportMenu = new JMenu("Export");
        exportMenu.add(menuItem("PNG Image...", null, e -> exportPNG()));
        exportMenu.add(menuItem("SVG Image...", null, e -> exportSVG()));
        exportMenu.add(menuItem("PDF Document...", null, e -> exportPDF()));
        exportMenu.add(menuItem("JSON File...", null, e -> exportJSON()));
        exportMenu.add(menuItem("XML File...", null, e -> exportXML()));
        exportMenu.add(menuItem("Markdown...", null, e -> exportMarkdown()));
        fileMenu.add(exportMenu);

        fileMenu.addSeparator();
        fileMenu.add(menuItem("Exit", null, e -> dispose()));

        // Edit menu
        JMenu editMenu = new JMenu("Edit");
        editMenu.add(menuItem("Undo", "control Z", e -> {
            commandManager.undo();
            mindMapPanel.repaint();
            updateStatus();
        }));
        editMenu.add(menuItem("Redo", "control Y", e -> {
            commandManager.redo();
            mindMapPanel.repaint();
            updateStatus();
        }));
        editMenu.addSeparator();
        editMenu.add(menuItem("Add Child", "TAB", e -> mindMapPanel.addChildToSelected()));
        editMenu.add(menuItem("Add Sibling", "ENTER", e -> mindMapPanel.addSiblingToSelected()));
        editMenu.add(menuItem("Delete Node", "DELETE", e -> mindMapPanel.deleteSelected()));
        editMenu.addSeparator();
        editMenu.add(menuItem("Rename", "F2", e -> {
            var sel = mindMapPanel.getSelectedNodes();
            if (!sel.isEmpty()) {
                // Editing will be triggered by the panel's internal handler
            }
        }));

        // View menu
        JMenu viewMenu = new JMenu("View");
        viewMenu.add(menuItem("Zoom In", "control PLUS", e -> mindMapPanel.zoomIn()));
        viewMenu.add(menuItem("Zoom Out", "control MINUS", e -> mindMapPanel.zoomOut()));
        viewMenu.add(menuItem("Fit to Window", "control 0", e -> mindMapPanel.zoomToFit()));
        viewMenu.addSeparator();
        viewMenu.add(menuItem("Auto Layout", null, e -> mindMapPanel.autoLayout()));

        // Theme menu
        JMenu themeMenu = new JMenu("Theme");
        themeMenu.add(menuItem("Dark (Default)", null, e -> {
            mindMap.setTheme(MapTheme.createDefaultDark());
            mindMapPanel.updateTheme();
        }));
        themeMenu.add(menuItem("Light", null, e -> {
            mindMap.setTheme(MapTheme.createDefaultLight());
            mindMapPanel.updateTheme();
        }));

        // Help menu
        JMenu helpMenu = new JMenu("Help");
        helpMenu.add(menuItem("Shortcuts", null, e -> showShortcutsDialog()));

        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        menuBar.add(viewMenu);
        menuBar.add(themeMenu);
        menuBar.add(helpMenu);

        setJMenuBar(menuBar);
    }

    private JMenuItem menuItem(String text, String shortcut, ActionListener action) {
        JMenuItem item = new JMenuItem(text);
        if (shortcut != null) {
            item.setAccelerator(KeyStroke.getKeyStroke(shortcut));
        }
        item.addActionListener(action);
        return item;
    }

    private void initToolbar() {
        JToolBar toolbar = new JToolBar();
        toolbar.setFloatable(false);

        toolbar.add(toolButton("New", e -> newMap()));
        toolbar.add(toolButton("Open", e -> openFile()));
        toolbar.add(toolButton("Save", e -> saveFile()));
        toolbar.addSeparator();
        toolbar.add(toolButton("Undo", e -> { commandManager.undo(); mindMapPanel.repaint(); updateStatus(); }));
        toolbar.add(toolButton("Redo", e -> { commandManager.redo(); mindMapPanel.repaint(); updateStatus(); }));
        toolbar.addSeparator();
        toolbar.add(toolButton("+ Child", e -> mindMapPanel.addChildToSelected()));
        toolbar.add(toolButton("+ Sibling", e -> mindMapPanel.addSiblingToSelected()));
        toolbar.add(toolButton("Delete", e -> mindMapPanel.deleteSelected()));
        toolbar.addSeparator();
        toolbar.add(toolButton("Zoom +", e -> mindMapPanel.zoomIn()));
        toolbar.add(toolButton("Zoom -", e -> mindMapPanel.zoomOut()));
        toolbar.add(toolButton("Fit", e -> mindMapPanel.zoomToFit()));

        add(toolbar, BorderLayout.NORTH);
    }

    private JButton toolButton(String text, ActionListener action) {
        JButton btn = new JButton(text);
        btn.setFocusable(false);
        btn.addActionListener(action);
        return btn;
    }

    private void initStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));

        statusLabel = new JLabel("Ready");
        zoomLabel = new JLabel("100%");

        statusBar.add(statusLabel, BorderLayout.WEST);
        statusBar.add(zoomLabel, BorderLayout.EAST);

        add(statusBar, BorderLayout.SOUTH);

        mindMap.addChangeListener(m -> updateStatus());
    }

    private void updateStatus() {
        int nodeCount = mindMap.getAllNodes().size();
        String undoText = commandManager.getUndoDescription();
        String dirty = commandManager.isDirty() ? " *" : "";
        statusLabel.setText("Nodes: " + nodeCount + (undoText.isEmpty() ? "" : " | Last: " + undoText) + dirty);

        int pct = (int) (mindMapPanel.getScale() * 100);
        zoomLabel.setText(pct + "%");
    }

    // ---- File Operations ----

    private void newMap() {
        if (commandManager.isDirty()) {
            int r = JOptionPane.showConfirmDialog(this, "Save changes?", "New", JOptionPane.YES_NO_CANCEL_OPTION);
            if (r == JOptionPane.YES_OPTION) saveFile();
            if (r == JOptionPane.CANCEL_OPTION) return;
        }
        mindMap = new MindMap("Untitled");
        commandManager.clear();
        mindMapPanel.setMindMap(mindMap);
        currentFile = null;
        setTitle("MindFlow - Untitled");
        mindMapPanel.autoLayout();
    }

    private void openFile() {
        if (commandManager.isDirty()) {
            int r = JOptionPane.showConfirmDialog(this, "Save changes?", "Open", JOptionPane.YES_NO_CANCEL_OPTION);
            if (r == JOptionPane.YES_OPTION) saveFile();
            if (r == JOptionPane.CANCEL_OPTION) return;
        }

        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("MindFlow Files (*.json, *.xml)", "json", "xml"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                MindMap loaded = fileService.load(fc.getSelectedFile());
                mindMap = loaded;
                commandManager.clear();
                mindMapPanel.setMindMap(mindMap);
                currentFile = fc.getSelectedFile();
                setTitle("MindFlow - " + mindMap.getTitle());
                mindMapPanel.autoLayout();
                statusLabel.setText("Opened: " + currentFile.getName());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error opening file: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void saveFile() {
        if (currentFile == null) {
            saveFileAs();
            return;
        }
        try {
            fileService.save(mindMap, currentFile);
            commandManager.markClean();
            setTitle("MindFlow - " + mindMap.getTitle());
            statusLabel.setText("Saved: " + currentFile.getName());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error saving: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveFileAs() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("JSON (*.json)", "json"));
        fc.addChoosableFileFilter(new FileNameExtensionFilter("XML (*.xml)", "xml"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            currentFile = fc.getSelectedFile();
            if (!currentFile.getName().contains(".")) {
                currentFile = new File(currentFile.getAbsolutePath() + ".json");
            }
            saveFile();
        }
    }

    // ---- Export Operations ----

    @FunctionalInterface
    private interface ThrowingConsumer<T> {
        void accept(T t) throws Exception;
    }

    private void exportPNG() { exportWithExt("PNG", "png", f -> exportService.exportPNG(mindMap, f)); }
    private void exportSVG() { exportWithExt("SVG", "svg", f -> exportService.exportSVG(mindMap, f)); }
    private void exportPDF() { exportWithExt("PDF", "pdf", f -> exportService.exportPDF(mindMap, f)); }
    private void exportJSON() { exportWithExt("JSON", "json", f -> fileService.save(mindMap, f)); }
    private void exportXML() { exportWithExt("XML", "xml", f -> fileService.saveAsXML(mindMap, f)); }
    private void exportMarkdown() { exportWithExt("Markdown", "md", f -> exportService.exportMarkdown(mindMap, f)); }

    private void exportWithExt(String name, String ext, ThrowingConsumer<File> exporter) {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter(name + " (*." + ext + ")", ext));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = fc.getSelectedFile();
            if (!f.getName().contains(".")) f = new File(f.getAbsolutePath() + "." + ext);
            try {
                exporter.accept(f);
                statusLabel.setText("Exported: " + f.getName());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Export error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showShortcutsDialog() {
        String msg = """
            Keyboard Shortcuts:

            Ctrl+N      - New
            Ctrl+O      - Open
            Ctrl+S      - Save
            Ctrl+Z      - Undo
            Ctrl+Y      - Redo
            Tab         - Add Child Node
            Enter       - Add Sibling Node
            Delete      - Delete Node
            F2          - Rename Node
            Space       - Collapse/Expand
            Ctrl++      - Zoom In
            Ctrl+-      - Zoom Out
            Ctrl+0      - Fit to Window
            Ctrl+Scroll - Zoom
            Double-click - Edit Node
            Drag        - Move Node
            """;
        JOptionPane.showMessageDialog(this, msg, "Shortcuts", JOptionPane.INFORMATION_MESSAGE);
    }

    public MindMapPanel getMindMapPanel() { return mindMapPanel; }
    public MindMap getMindMap() { return mindMap; }
}
