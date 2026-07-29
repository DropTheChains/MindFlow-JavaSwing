package org.mindflow.view;

import org.mindflow.model.Connection;
import org.mindflow.model.MindMap;
import org.mindflow.model.Node;

import java.awt.*;
import java.awt.geom.*;

public class ConnectionRenderer {

    private static final float ARROW_SIZE = 8f;
    private static final float CURVE_OFFSET = 40f;

    public void render(Graphics2D g, MindMap map, double scale) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        renderNodeConnections(g, map.getRoot(), map, scale);
    }

    private void renderNodeConnections(Graphics2D g, Node parent, MindMap map, double scale) {
        if (parent.isCollapsed()) return;

        Connection conn = map.getDefaultConnection();
        Color connColor = map.getTheme().getConnectionColor();

        for (Node child : parent.getChildren()) {
            drawConnection(g, parent, child, conn, connColor, scale);
            renderNodeConnections(g, child, map, scale);
        }
    }

    private void drawConnection(Graphics2D g, Node parent, Node child,
                                 Connection conn, Color color, double scale) {
        g.setColor(color);
        float lw = conn.getLineWidth() * (float) scale;
        g.setStroke(new BasicStroke(Math.max(lw, 0.5f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        int px = parent.getX() + parent.getWidth();
        int py = parent.getCenterY();
        int cx = child.getX();
        int cy = child.getCenterY();

        switch (conn.getLineStyle()) {
            case STRAIGHT -> drawStraightLine(g, px, py, cx, cy);
            case CURVE -> drawCurve(g, px, py, cx, cy, scale);
            case POLYLINE -> drawPolyline(g, px, py, cx, cy);
        }
    }

    private void drawStraightLine(Graphics2D g, int x1, int y1, int x2, int y2) {
        g.drawLine(x1, y1, x2, y2);
    }

    private void drawCurve(Graphics2D g, int x1, int y1, int x2, int y2, double scale) {
        double offset = CURVE_OFFSET * scale;
        double midX = (x1 + x2) / 2.0;

        Path2D path = new Path2D.Double();
        path.moveTo(x1, y1);

        if (Math.abs(y2 - y1) < 5) {
            path.curveTo(x1 + offset, y1, x2 - offset, y2, x2, y2);
        } else {
            int sign = y2 > y1 ? 1 : -1;
            path.curveTo(midX, y1, midX, y2 - sign * offset * 0.3, x2, y2);
        }

        g.draw(path);
    }

    private void drawPolyline(Graphics2D g, int x1, int y1, int x2, int y2) {
        int midX = (x1 + x2) / 2;
        Path2D path = new Path2D.Double();
        path.moveTo(x1, y1);
        path.lineTo(midX, y1);
        path.lineTo(midX, y2);
        path.lineTo(x2, y2);
        g.draw(path);
    }
}
