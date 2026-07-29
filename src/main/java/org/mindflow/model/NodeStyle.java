package org.mindflow.model;

import java.awt.*;

public class NodeStyle implements Cloneable {
    private Color backgroundColor;
    private Color borderColor;
    private Color textColor;
    private String fontName;
    private int fontSize;
    private int borderWidth;
    private int cornerRadius;
    private ShapeType shapeType;

    public enum ShapeType {
        ROUNDED_RECT, RECT, CAPSULE
    }

    public NodeStyle() {
        this.backgroundColor = new Color(70, 130, 180);
        this.borderColor = new Color(50, 100, 150);
        this.textColor = Color.WHITE;
        this.fontName = "Microsoft YaHei UI";
        this.fontSize = 14;
        this.borderWidth = 2;
        this.cornerRadius = 12;
        this.shapeType = ShapeType.ROUNDED_RECT;
    }

    public NodeStyle(Color bg, Color border, Color text) {
        this();
        this.backgroundColor = bg;
        this.borderColor = border;
        this.textColor = text;
    }

    public Color getBackgroundColor() { return backgroundColor; }
    public void setBackgroundColor(Color c) { this.backgroundColor = c; }

    public Color getBorderColor() { return borderColor; }
    public void setBorderColor(Color c) { this.borderColor = c; }

    public Color getTextColor() { return textColor; }
    public void setTextColor(Color c) { this.textColor = c; }

    public String getFontName() { return fontName; }
    public void setFontName(String name) { this.fontName = name; }

    public int getFontSize() { return fontSize; }
    public void setFontSize(int size) { this.fontSize = size; }

    public int getBorderWidth() { return borderWidth; }
    public void setBorderWidth(int w) { this.borderWidth = w; }

    public int getCornerRadius() { return cornerRadius; }
    public void setCornerRadius(int r) { this.cornerRadius = r; }

    public ShapeType getShapeType() { return shapeType; }
    public void setShapeType(ShapeType type) { this.shapeType = type; }

    @Override
    public NodeStyle clone() {
        try {
            return (NodeStyle) super.clone();
        } catch (CloneNotSupportedException e) {
            NodeStyle ns = new NodeStyle();
            ns.backgroundColor = this.backgroundColor;
            ns.borderColor = this.borderColor;
            ns.textColor = this.textColor;
            ns.fontName = this.fontName;
            ns.fontSize = this.fontSize;
            ns.borderWidth = this.borderWidth;
            ns.cornerRadius = this.cornerRadius;
            ns.shapeType = this.shapeType;
            return ns;
        }
    }
}
