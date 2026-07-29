package org.mindflow.model;

import java.awt.*;

public class Connection {
    public enum LineStyle { STRAIGHT, CURVE, POLYLINE }
    public enum ArrowStyle { NONE, TRIANGLE, DIAMOND, CIRCLE }

    private LineStyle lineStyle;
    private ArrowStyle arrowStyle;
    private float lineWidth;
    private Color color;

    public Connection() {
        this.lineStyle = LineStyle.CURVE;
        this.arrowStyle = ArrowStyle.NONE;
        this.lineWidth = 2.0f;
        this.color = new Color(150, 150, 150);
    }

    public LineStyle getLineStyle() { return lineStyle; }
    public void setLineStyle(LineStyle style) { this.lineStyle = style; }

    public ArrowStyle getArrowStyle() { return arrowStyle; }
    public void setArrowStyle(ArrowStyle style) { this.arrowStyle = style; }

    public float getLineWidth() { return lineWidth; }
    public void setLineWidth(float w) { this.lineWidth = w; }

    public Color getColor() { return color; }
    public void setColor(Color c) { this.color = c; }
}
