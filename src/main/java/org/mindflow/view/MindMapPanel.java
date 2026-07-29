package org.mindflow.view;

import org.mindflow.command.*;
import org.mindflow.model.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.*;
import java.util.List;

public class MindMapPanel extends JPanel {

    private MindMap mindMap;
    private final CommandManager commandManager;
    private final ConnectionRenderer connectionRenderer;

    private double scale = 1.0;
    private double offsetX = 0;
    private double offsetY = 0;

    private Node hoveredNode;
    private final Set<Node> selectedNodes = new LinkedHashSet<>();

    private boolean dragging;
    private int dragStartX, dragStartY;
    private int dragNodeStartX, dragNodeStartY;
    private boolean canvasDragging;
    private int canvasDragStartX, canvasDragStartY;
    private double canvasStartOffsetX, canvasStartOffsetY;

    private boolean editing;
    private Node editingNode;
    private JTextField editField;

    private final Map<Node, Point> nodeOriginalPositions = new HashMap<>();

    private static final int NODE_H_GAP = 60;
    private static final int NODE_V_GAP = 12;

    private Color gridColor;
    private boolean showGrid = true;

    public MindMapPanel(MindMap mindMap, CommandManager commandManager) {
        this.mindMap = mindMap;
        this.commandManager = commandManager;
        this.connectionRenderer = new ConnectionRenderer();

        setBackground(mindMap.getTheme().getBackgroundColor());
        setFocusable(true);
        setDoubleBuffered(true);

        setupMouseListeners();
        setupKeyboardActions();

        mindMap.addChangeListener(m -> repaint());
    }

    public MindMap getMindMap() { return mindMap; }
    public void setMindMap(MindMap map) {
        this.mindMap = map;
        selectedNodes.clear();
        map.addChangeListener(m -> repaint());
        autoLayout();
        repaint();
    }

    public CommandManager getCommandManager() { return commandManager; }

    public Set<Node> getSelectedNodes() { return selectedNodes; }

    public double getScale() { return scale; }

    // ---- Layout ----

    public void autoLayout() {
        Node root = mindMap.getRoot();
        int centerX = (int) (getWidth() / 2 / scale - root.getWidth() / 2);
        int centerY = (int) (getHeight() / 2 / scale - root.getHeight() / 2);
        root.setX(Math.max(50, centerX));
        root.setY(Math.max(50, centerY));
        layoutChildren(root);
        repaint();
    }

    private int layoutChildren(Node parent) {
        if (parent.isCollapsed() || parent.getChildren().isEmpty()) return 0;

        int totalH = 0;
        int startX = parent.getX() + parent.getWidth() + NODE_H_GAP;

        for (Node child : parent.getChildren()) {
            int subtreeHeight = Math.max(layoutChildren(child), child.getHeight() + NODE_V_GAP);
            totalH += subtreeHeight;
        }

        int y = parent.getCenterY() - totalH / 2;

        for (Node child : parent.getChildren()) {
            int subtreeH = Math.max(getSubtreeHeight(child), child.getHeight() + NODE_V_GAP);
            child.setX(startX);
            child.setY(y + subtreeH / 2 - child.getHeight() / 2);
            y += subtreeH;
        }

        return totalH;
    }

    private int getSubtreeHeight(Node node) {
        if (node.isCollapsed() || node.getChildren().isEmpty()) {
            return node.getHeight() + NODE_V_GAP;
        }
        int total = 0;
        for (Node child : node.getChildren()) {
            total += getSubtreeHeight(child);
        }
        return total;
    }

    // ---- Painting ----

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        g2.translate(offsetX, offsetY);
        g2.scale(scale, scale);

        if (showGrid) {
            drawGrid(g2);
        }

        connectionRenderer.render(g2, mindMap, scale);

        List<Node> allNodes = mindMap.getAllNodes();
        for (Node node : allNodes) {
            drawNode(g2, node);
        }

        g2.dispose();
    }

    private void drawGrid(Graphics2D g) {
        gridColor = mindMap.getTheme().getGridColor();
        g.setColor(gridColor);
        float gridSize = 30f;
        float dashPattern = scale < 0.5 ? gridSize * 2 : gridSize;

        int startX = (int) ((-offsetX / scale) / dashPattern) * (int) dashPattern;
        int startY = (int) ((-offsetY / scale) / dashPattern) * (int) dashPattern;
        int endX = startX + (int) (getWidth() / scale) + (int) dashPattern;
        int endY = startY + (int) (getHeight() / scale) + (int) dashPattern;

        Stroke oldStroke = g.getStroke();
        g.setStroke(new BasicStroke(0.5f));

        for (int x = startX; x <= endX; x += (int) dashPattern) {
            g.drawLine(x, startY, x, endY);
        }
        for (int y = startY; y <= endY; y += (int) dashPattern) {
            g.drawLine(startX, y, endX, y);
        }

        g.setStroke(oldStroke);
    }

    private void drawNode(Graphics2D g, Node node) {
        int x = node.getX();
        int y = node.getY();
        int w = node.getWidth();
        int h = node.getHeight();

        boolean selected = selectedNodes.contains(node);
        boolean hovered = node == hoveredNode;

        NodeStyle style = node.getStyle();
        MapTheme theme = mindMap.getTheme();

        Color bgColor = style.getBackgroundColor();
        if (node.isRoot()) {
            bgColor = theme.getRootNodeColor();
        } else if (style == mindMap.getRoot().getStyle() || bgColor.equals(mindMap.getRoot().getStyle().getBackgroundColor())) {
            bgColor = theme.getNodeColor(node.getDepth());
        }

        // Shadow
        if (!selected) {
            g.setColor(new Color(0, 0, 0, 30));
            g.fillRoundRect(x + 2, y + 2, w, h, style.getCornerRadius(), style.getCornerRadius());
        }

        Shape nodeShape = createNodeShape(x, y, w, h, style);

        // Fill
        Paint fill;
        if (selected || hovered) {
            fill = new GradientPaint(x, y, bgColor.brighter(), x, y + h, bgColor.darker());
        } else {
            fill = new GradientPaint(x, y, bgColor, x, y + h, bgColor.darker());
        }
        g.setPaint(fill);
        g.fill(nodeShape);

        // Border
        g.setColor(selected ? new Color(100, 180, 255) :
                   hovered ? style.getBorderColor().brighter() : style.getBorderColor());
        g.setStroke(new BasicStroke(style.getBorderWidth()));
        g.draw(nodeShape);

        // Selection glow
        if (selected) {
            g.setColor(new Color(100, 180, 255, 60));
            g.setStroke(new BasicStroke(style.getBorderWidth() + 3f));
            g.draw(nodeShape);
        }

        // Text
        g.setColor(style.getTextColor());
        int fontSize = node.isRoot() ? style.getFontSize() + 2 : style.getFontSize();
        Font font = new Font(style.getFontName(), node.isRoot() ? Font.BOLD : Font.PLAIN, fontSize);
        g.setFont(font);

        FontMetrics fm = g.getFontMetrics();
        String text = node.getText();
        int textWidth = fm.stringWidth(text);
        int maxTextWidth = w - 20;

        if (textWidth > maxTextWidth) {
            while (text.length() > 3 && fm.stringWidth(text + "...") > maxTextWidth) {
                text = text.substring(0, text.length() - 1);
            }
            text += "...";
        }

        int textX = x + (w - fm.stringWidth(text)) / 2;
        int textY = y + (h - fm.getHeight()) / 2 + fm.getAscent();
        g.drawString(text, textX, textY);

        // Collapse indicator
        if (!node.getChildren().isEmpty()) {
            int ix = x + w - 14;
            int iy = y + h / 2 - 4;
            g.setColor(style.getTextColor());
            if (node.isCollapsed()) {
                g.fillPolygon(new int[]{ix, ix + 8, ix + 4}, new int[]{iy, iy, iy + 8}, 3);
            } else {
                g.fillPolygon(new int[]{ix, ix + 8, ix + 4}, new int[]{iy, iy + 8, iy + 4}, 3);
            }
        }
    }

    private Shape createNodeShape(int x, int y, int w, int h, NodeStyle style) {
        return switch (style.getShapeType()) {
            case RECT -> new Rectangle2D.Double(x, y, w, h);
            case CAPSULE -> new RoundRectangle2D.Double(x, y, w, h, h, h);
            default -> new RoundRectangle2D.Double(x, y, w, h, style.getCornerRadius(), style.getCornerRadius());
        };
    }

    // ---- Zoom ----

    public void zoomIn() {
        zoomTo(scale * 1.2);
    }

    public void zoomOut() {
        zoomTo(scale / 1.2);
    }

    public void zoomToFit() {
        if (mindMap.getRoot() == null) return;

        List<Node> nodes = mindMap.getAllNodes();
        if (nodes.isEmpty()) return;

        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE;
        for (Node n : nodes) {
            minX = Math.min(minX, n.getX());
            minY = Math.min(minY, n.getY());
            maxX = Math.max(maxX, n.getX() + n.getWidth());
            maxY = Math.max(maxY, n.getY() + n.getHeight());
        }

        double contentW = maxX - minX + 100;
        double contentH = maxY - minY + 100;
        double scaleX = getWidth() / contentW;
        double scaleY = getHeight() / contentH;
        double newScale = Math.min(scaleX, scaleY);
        zoomTo(newScale);

        offsetX = (getWidth() - contentW * scale) / 2 - minX * scale;
        offsetY = (getHeight() - contentH * scale) / 2 - minY * scale;
        repaint();
    }

    public void zoomTo(double newScale) {
        scale = Math.max(0.2, Math.min(3.0, newScale));
        repaint();
    }

    // ---- Mouse Handling ----

    private void setupMouseListeners() {
        MouseAdapter adapter = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                int mx = toWorldX(e.getX());
                int my = toWorldY(e.getY());

                Node clicked = findNodeAt(mx, my);

                if (clicked != null) {
                    if (e.getClickCount() == 2) {
                        startEditing(clicked);
                        return;
                    }

                    if (e.isControlDown()) {
                        if (selectedNodes.contains(clicked)) {
                            selectedNodes.remove(clicked);
                        } else {
                            selectedNodes.add(clicked);
                        }
                    } else if (e.isShiftDown() && !selectedNodes.isEmpty()) {
                        selectedNodes.add(clicked);
                    } else {
                        if (!selectedNodes.contains(clicked)) {
                            selectedNodes.clear();
                            selectedNodes.add(clicked);
                        }
                    }

                    if (!e.isControlDown() && !e.isShiftDown()) {
                        dragging = true;
                        dragStartX = mx;
                        dragStartY = my;
                        for (Node n : selectedNodes) {
                            nodeOriginalPositions.put(n, new Point(n.getX(), n.getY()));
                        }
                    }
                } else {
                    if (!e.isControlDown()) {
                        selectedNodes.clear();
                    }
                    canvasDragging = true;
                    canvasDragStartX = e.getX();
                    canvasDragStartY = e.getY();
                    canvasStartOffsetX = offsetX;
                    canvasStartOffsetY = offsetY;
                }
                repaint();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (dragging) {
                    int mx = toWorldX(e.getX());
                    int my = toWorldY(e.getY());
                    int dx = mx - dragStartX;
                    int dy = my - dragStartY;

                    for (Node n : selectedNodes) {
                        Point orig = nodeOriginalPositions.get(n);
                        if (orig != null) {
                            n.setX(orig.x + dx);
                            n.setY(orig.y + dy);
                        }
                    }
                    repaint();
                } else if (canvasDragging) {
                    offsetX = canvasStartOffsetX + (e.getX() - canvasDragStartX);
                    offsetY = canvasStartOffsetY + (e.getY() - canvasDragStartY);
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (dragging && !nodeOriginalPositions.isEmpty()) {
                    for (Node n : selectedNodes) {
                        Point orig = nodeOriginalPositions.get(n);
                        if (orig != null && (n.getX() != orig.x || n.getY() != orig.y)) {
                            commandManager.execute(new MoveNodeCommand(mindMap, n, n.getX(), n.getY()));
                        }
                    }
                    nodeOriginalPositions.clear();
                }
                dragging = false;
                canvasDragging = false;
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                int mx = toWorldX(e.getX());
                int my = toWorldY(e.getY());
                Node prev = hoveredNode;
                hoveredNode = findNodeAt(mx, my);
                if (prev != hoveredNode) {
                    repaint();
                }
            }

            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                if (e.isControlDown()) {
                    double factor = e.getWheelRotation() < 0 ? 1.1 : 0.9;
                    zoomTo(scale * factor);
                } else {
                    offsetX -= e.getWheelRotation() * 30;
                }
                repaint();
            }
        };

        addMouseListener(adapter);
        addMouseMotionListener(adapter);
        addMouseWheelListener(adapter);
    }

    private void setupKeyboardActions() {
        InputMap im = getInputMap(WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getActionMap();

        im.put(KeyStroke.getKeyStroke("DELETE"), "delete");
        im.put(KeyStroke.getKeyStroke("BACK_SPACE"), "delete");
        im.put(KeyStroke.getKeyStroke("control Z"), "undo");
        im.put(KeyStroke.getKeyStroke("control Y"), "redo");
        im.put(KeyStroke.getKeyStroke("TAB"), "addChild");
        im.put(KeyStroke.getKeyStroke("ENTER"), "addSibling");
        im.put(KeyStroke.getKeyStroke("F2"), "rename");
        im.put(KeyStroke.getKeyStroke("control PLUS"), "zoomIn");
        im.put(KeyStroke.getKeyStroke("control EQUALS"), "zoomIn");
        im.put(KeyStroke.getKeyStroke("control MINUS"), "zoomOut");
        im.put(KeyStroke.getKeyStroke("control 0"), "zoomFit");
        im.put(KeyStroke.getKeyStroke("SPACE"), "toggleCollapse");

        am.put("delete", new AbstractAction() {
            public void actionPerformed(ActionEvent e) { deleteSelected(); }
        });
        am.put("undo", new AbstractAction() {
            public void actionPerformed(ActionEvent e) { commandManager.undo(); repaint(); }
        });
        am.put("redo", new AbstractAction() {
            public void actionPerformed(ActionEvent e) { commandManager.redo(); repaint(); }
        });
        am.put("addChild", new AbstractAction() {
            public void actionPerformed(ActionEvent e) { addChildToSelected(); }
        });
        am.put("addSibling", new AbstractAction() {
            public void actionPerformed(ActionEvent e) { addSiblingToSelected(); }
        });
        am.put("rename", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                if (!selectedNodes.isEmpty()) startEditing(selectedNodes.iterator().next());
            }
        });
        am.put("zoomIn", new AbstractAction() {
            public void actionPerformed(ActionEvent e) { zoomIn(); }
        });
        am.put("zoomOut", new AbstractAction() {
            public void actionPerformed(ActionEvent e) { zoomOut(); }
        });
        am.put("zoomFit", new AbstractAction() {
            public void actionPerformed(ActionEvent e) { zoomToFit(); }
        });
        am.put("toggleCollapse", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                if (!selectedNodes.isEmpty()) toggleCollapse(selectedNodes.iterator().next());
            }
        });
    }

    // ---- Node Operations ----

    public void addChildToSelected() {
        Node parent = selectedNodes.isEmpty() ? mindMap.getRoot() : selectedNodes.iterator().next();
        Node child = new Node("New Topic");
        child.setStyle(getStyleForDepth(parent.getDepth() + 1));
        commandManager.execute(new AddNodeCommand(mindMap, parent, child, -1));
        autoLayout();
        selectedNodes.clear();
        selectedNodes.add(child);
        startEditing(child);
    }

    public void addSiblingToSelected() {
        if (selectedNodes.isEmpty()) return;
        Node sel = selectedNodes.iterator().next();
        if (sel.isRoot()) {
            addChildToSelected();
            return;
        }
        Node parent = sel.getParent();
        int idx = parent.getChildren().indexOf(sel) + 1;
        Node sibling = new Node("New Topic");
        sibling.setStyle(getStyleForDepth(sel.getDepth()));
        commandManager.execute(new AddNodeCommand(mindMap, parent, sibling, idx));
        autoLayout();
        selectedNodes.clear();
        selectedNodes.add(sibling);
        startEditing(sibling);
    }

    public void deleteSelected() {
        if (selectedNodes.isEmpty()) return;
        Node toDelete = selectedNodes.iterator().next();
        if (toDelete.isRoot()) return;
        commandManager.execute(new DeleteNodeCommand(mindMap, toDelete));
        selectedNodes.clear();
        autoLayout();
    }

    public void toggleCollapse(Node node) {
        node.setCollapsed(!node.isCollapsed());
        mindMap.fireChanged();
        autoLayout();
    }

    private NodeStyle getStyleForDepth(int depth) {
        NodeStyle style = new NodeStyle();
        Color color = mindMap.getTheme().getNodeColor(depth);
        style.setBackgroundColor(color);
        style.setTextColor(isDarkColor(color) ? Color.WHITE : Color.BLACK);
        style.setBorderColor(color.darker());
        return style;
    }

    private boolean isDarkColor(Color c) {
        double luminance = 0.299 * c.getRed() + 0.587 * c.getGreen() + 0.114 * c.getBlue();
        return luminance < 140;
    }

    // ---- Editing ----

    private void startEditing(Node node) {
        if (editing) stopEditing();

        editing = true;
        editingNode = node;

        int ex = (int) (node.getX() * scale + offsetX);
        int ey = (int) (node.getY() * scale + offsetY);
        int ew = (int) (node.getWidth() * scale);
        int eh = (int) (node.getHeight() * scale);

        editField = new JTextField(node.getText());
        editField.setBounds(ex, ey, ew, eh);
        editField.setFont(new Font(node.getStyle().getFontName(), Font.PLAIN, node.getStyle().getFontSize()));
        editField.setHorizontalAlignment(JTextField.CENTER);
        editField.selectAll();

        editField.addActionListener(e -> stopEditing());
        editField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) { stopEditing(); }
        });

        editField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    editingNode = null;
                    stopEditing();
                }
            }
        });

        setLayout(null);
        add(editField);
        editField.requestFocusInWindow();
    }

    private void stopEditing() {
        if (!editing) return;

        if (editField != null && editingNode != null) {
            String newText = editField.getText().trim();
            if (!newText.isEmpty() && !newText.equals(editingNode.getText())) {
                commandManager.execute(new EditNodeCommand(mindMap, editingNode, newText));
            }
            remove(editField);
            editField = null;
        }

        editing = false;
        editingNode = null;
        repaint();
    }

    // ---- Helpers ----

    private Node findNodeAt(int wx, int wy) {
        List<Node> nodes = mindMap.getAllNodes();
        for (int i = nodes.size() - 1; i >= 0; i--) {
            if (nodes.get(i).containsPoint(wx, wy)) {
                return nodes.get(i);
            }
        }
        return null;
    }

    private int toWorldX(int screenX) {
        return (int) ((screenX - offsetX) / scale);
    }

    private int toWorldY(int screenY) {
        return (int) ((screenY - offsetY) / scale);
    }

    public void updateTheme() {
        setBackground(mindMap.getTheme().getBackgroundColor());
        repaint();
    }
}
