package org.mindflow.service;

import org.mindflow.model.*;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.List;

public class ExportService {

    public void exportPNG(MindMap map, File file) throws IOException {
        List<Node> nodes = map.getAllNodes();
        if (nodes.isEmpty()) return;

        int padding = 50;
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE;

        for (Node n : nodes) {
            minX = Math.min(minX, n.getX());
            minY = Math.min(minY, n.getY());
            maxX = Math.max(maxX, n.getX() + n.getWidth());
            maxY = Math.max(maxY, n.getY() + n.getHeight());
        }

        int width = maxX - minX + padding * 2;
        int height = maxY - minY + padding * 2;

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();

        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g.setColor(map.getTheme().getBackgroundColor());
        g.fillRect(0, 0, width, height);

        g.translate(-minX + padding, -minY + padding);

        renderConnections(g, map.getRoot(), map);
        renderNodes(g, nodes, map);

        g.dispose();
        ImageIO.write(image, "PNG", file);
    }

    public void exportSVG(MindMap map, File file) throws IOException {
        List<Node> nodes = map.getAllNodes();
        int padding = 50;
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE;

        for (Node n : nodes) {
            minX = Math.min(minX, n.getX());
            minY = Math.min(minY, n.getY());
            maxX = Math.max(maxX, n.getX() + n.getWidth());
            maxY = Math.max(maxY, n.getY() + n.getHeight());
        }

        int width = maxX - minX + padding * 2;
        int height = maxY - minY + padding * 2;

        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        sb.append("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"").append(width).append("\" height=\"").append(height).append("\">\n");

        // Background
        Color bg = map.getTheme().getBackgroundColor();
        sb.append("<rect width=\"100%\" height=\"100%\" fill=\"").append(toSVGColor(bg)).append("\"/>\n");

        // Connections
        appendConnectionsSVG(sb, map.getRoot(), map, minX - padding, minY - padding);

        // Nodes
        for (Node n : nodes) {
            int nx = n.getX() - minX + padding;
            int ny = n.getY() - minY + padding;
            NodeStyle s = n.getStyle();
            Color nodeColor = n.isRoot() ? map.getTheme().getRootNodeColor() : s.getBackgroundColor();

            sb.append("<rect x=\"").append(nx).append("\" y=\"").append(ny)
              .append("\" width=\"").append(n.getWidth()).append("\" height=\"").append(n.getHeight())
              .append("\" rx=\"").append(s.getCornerRadius()).append("\" ry=\"").append(s.getCornerRadius())
              .append("\" fill=\"").append(toSVGColor(nodeColor))
              .append("\" stroke=\"").append(toSVGColor(s.getBorderColor()))
              .append("\" stroke-width=\"").append(s.getBorderWidth()).append("\"/>\n");

            sb.append("<text x=\"").append(nx + n.getWidth() / 2)
              .append("\" y=\"").append(ny + n.getHeight() / 2 + 5)
              .append("\" text-anchor=\"middle\" fill=\"").append(toSVGColor(s.getTextColor()))
              .append("\" font-family=\"").append(s.getFontName())
              .append("\" font-size=\"").append(s.getFontSize()).append("\">")
              .append(escapeXml(n.getText())).append("</text>\n");
        }

        sb.append("</svg>\n");
        Files.writeString(file.toPath(), sb.toString());
    }

    private void appendConnectionsSVG(StringBuilder sb, Node parent, MindMap map, int offX, int offY) {
        if (parent.isCollapsed()) return;
        for (Node child : parent.getChildren()) {
            int px = parent.getX() + parent.getWidth() - offX;
            int py = parent.getCenterY() - offY;
            int cx = child.getX() - offX;
            int cy = child.getCenterY() - offY;

            Color cc = map.getTheme().getConnectionColor();
            sb.append("<path d=\"M").append(px).append(",").append(py)
              .append(" C").append(px + 40).append(",").append(py)
              .append(" ").append(cx - 40).append(",").append(cy)
              .append(" ").append(cx).append(",").append(cy)
              .append("\" stroke=\"").append(toSVGColor(cc))
              .append("\" stroke-width=\"2\" fill=\"none\"/>\n");

            appendConnectionsSVG(sb, child, map, offX, offY);
        }
    }

    public void exportPDF(MindMap map, File file) throws IOException {
        // Uses PDFBox to create a simple PDF
        // For complex rendering, export to PNG first then embed
        File tmpFile = File.createTempFile("mindflow_", ".png");
        try {
            exportPNG(map, tmpFile);

            org.apache.pdfbox.pdmodel.PDDocument document = new org.apache.pdfbox.pdmodel.PDDocument();
            org.apache.pdfbox.pdmodel.PDPage page = new org.apache.pdfbox.pdmodel.PDPage(
                org.apache.pdfbox.pdmodel.common.PDRectangle.A4);
            document.addPage(page);

            BufferedImage img = ImageIO.read(tmpFile);
            float imgWidth = page.getMediaBox().getWidth();
            float imgHeight = page.getMediaBox().getHeight();
            float scale = Math.min(imgWidth / img.getWidth(), imgHeight / img.getHeight());

            float drawW = img.getWidth() * scale;
            float drawH = img.getHeight() * scale;
            float x = (imgWidth - drawW) / 2;
            float y = (imgHeight - drawH) / 2;

            org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject pdImage =
                org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory.createFromImage(document, img);

            try (org.apache.pdfbox.pdmodel.PDPageContentStream cs =
                     new org.apache.pdfbox.pdmodel.PDPageContentStream(document, page)) {
                cs.drawImage(pdImage, x, y, drawW, drawH);
            }

            document.save(file);
            document.close();
        } finally {
            tmpFile.delete();
        }
    }

    public void exportMarkdown(MindMap map, File file) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("# ").append(map.getTitle()).append("\n\n");
        appendNodeMarkdown(sb, map.getRoot(), 0);
        Files.writeString(file.toPath(), sb.toString());
    }

    private void appendNodeMarkdown(StringBuilder sb, Node node, int level) {
        if (level == 0) {
            sb.append("## ").append(node.getText()).append("\n\n");
        } else {
            sb.append("  ".repeat(level - 1)).append("- ").append(node.getText()).append("\n");
        }

        if (!node.isCollapsed()) {
            for (Node child : node.getChildren()) {
                appendNodeMarkdown(sb, child, level + 1);
            }
        }
    }

    private void renderConnections(Graphics2D g, Node parent, MindMap map) {
        if (parent.isCollapsed()) return;
        for (Node child : parent.getChildren()) {
            int px = parent.getX() + parent.getWidth();
            int py = parent.getCenterY();
            int cx = child.getX();
            int cy = child.getCenterY();

            g.setColor(map.getTheme().getConnectionColor());
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            Path2D path = new Path2D.Double();
            path.moveTo(px, py);
            path.curveTo(px + 40, py, cx - 40, cy, cx, cy);
            g.draw(path);

            renderConnections(g, child, map);
        }
    }

    private void renderNodes(Graphics2D g, List<Node> nodes, MindMap map) {
        for (Node node : nodes) {
            int x = node.getX(), y = node.getY();
            int w = node.getWidth(), h = node.getHeight();
            NodeStyle s = node.getStyle();

            Color bg = node.isRoot() ? map.getTheme().getRootNodeColor() : s.getBackgroundColor();
            g.setColor(bg);
            g.fillRoundRect(x, y, w, h, s.getCornerRadius(), s.getCornerRadius());

            g.setColor(s.getBorderColor());
            g.setStroke(new BasicStroke(s.getBorderWidth()));
            g.drawRoundRect(x, y, w, h, s.getCornerRadius(), s.getCornerRadius());

            g.setColor(s.getTextColor());
            Font font = new Font(s.getFontName(), node.isRoot() ? Font.BOLD : Font.PLAIN, s.getFontSize());
            g.setFont(font);
            FontMetrics fm = g.getFontMetrics();
            int tx = x + (w - fm.stringWidth(node.getText())) / 2;
            int ty = y + (h - fm.getHeight()) / 2 + fm.getAscent();
            g.drawString(node.getText(), tx, ty);
        }
    }

    private static String toSVGColor(Color c) {
        return String.format("rgb(%d,%d,%d)", c.getRed(), c.getGreen(), c.getBlue());
    }

    private static String escapeXml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&apos;");
    }
}
