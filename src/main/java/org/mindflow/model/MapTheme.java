package org.mindflow.model;

import java.awt.*;
import java.util.List;

public class MapTheme {
    private String name;
    private Color backgroundColor;
    private Color gridColor;
    private List<Color> nodeColors;
    private Color rootNodeColor;
    private Color connectionColor;
    private Color selectionColor;
    private Font defaultFont;

    public MapTheme(String name) {
        this.name = name;
    }

    public String getName() { return name; }

    public Color getBackgroundColor() { return backgroundColor; }
    public void setBackgroundColor(Color c) { this.backgroundColor = c; }

    public Color getGridColor() { return gridColor; }
    public void setGridColor(Color c) { this.gridColor = c; }

    public List<Color> getNodeColors() { return nodeColors; }
    public void setNodeColors(List<Color> colors) { this.nodeColors = colors; }

    public Color getNodeColor(int depth) {
        if (nodeColors == null || nodeColors.isEmpty()) return new Color(70, 130, 180);
        return nodeColors.get(depth % nodeColors.size());
    }

    public Color getRootNodeColor() { return rootNodeColor; }
    public void setRootNodeColor(Color c) { this.rootNodeColor = c; }

    public Color getConnectionColor() { return connectionColor; }
    public void setConnectionColor(Color c) { this.connectionColor = c; }

    public Color getSelectionColor() { return selectionColor; }
    public void setSelectionColor(Color c) { this.selectionColor = c; }

    public Font getDefaultFont() { return defaultFont; }
    public void setDefaultFont(Font f) { this.defaultFont = f; }

    public static MapTheme createDefaultLight() {
        MapTheme t = new MapTheme("Light");
        t.backgroundColor = new Color(250, 250, 250);
        t.gridColor = new Color(230, 230, 230);
        t.nodeColors = List.of(
            new Color(70, 130, 180),
            new Color(60, 179, 113),
            new Color(218, 165, 32),
            new Color(205, 92, 92),
            new Color(147, 112, 219)
        );
        t.rootNodeColor = new Color(41, 128, 185);
        t.connectionColor = new Color(180, 180, 180);
        t.selectionColor = new Color(41, 128, 185, 80);
        t.defaultFont = new Font("Microsoft YaHei UI", Font.PLAIN, 14);
        return t;
    }

    public static MapTheme createDefaultDark() {
        MapTheme t = new MapTheme("Dark");
        t.backgroundColor = new Color(43, 43, 43);
        t.gridColor = new Color(60, 63, 65);
        t.nodeColors = List.of(
            new Color(86, 156, 214),
            new Color(78, 201, 176),
            new Color(220, 220, 170),
            new Color(220, 120, 120),
            new Color(180, 140, 240)
        );
        t.rootNodeColor = new Color(56, 150, 220);
        t.connectionColor = new Color(120, 120, 120);
        t.selectionColor = new Color(86, 156, 214, 80);
        t.defaultFont = new Font("Microsoft YaHei UI", Font.PLAIN, 14);
        return t;
    }
}
