package org.mindflow.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.DocumentHelper;
import org.dom4j.Element;
import org.dom4j.io.OutputFormat;
import org.dom4j.io.SAXReader;
import org.dom4j.io.XMLWriter;
import org.mindflow.model.MindMap;
import org.mindflow.model.Node;
import org.mindflow.model.NodeStyle;

import java.awt.Color;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;

public class FileService {

    private final ObjectMapper jsonMapper;

    public FileService() {
        jsonMapper = new ObjectMapper();
        jsonMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    public void save(MindMap map, File file) throws IOException {
        String name = file.getName().toLowerCase();
        if (name.endsWith(".xml")) {
            saveAsXML(map, file);
        } else {
            saveAsJSON(map, file);
        }
    }

    public MindMap load(File file) throws IOException {
        String name = file.getName().toLowerCase();
        if (name.endsWith(".xml")) {
            return loadFromXML(file);
        }
        return loadFromJSON(file);
    }

    // ---- JSON ----

    private void saveAsJSON(MindMap map, File file) throws IOException {
        Map<String, Object> data = serializeMap(map);
        jsonMapper.writeValue(file, data);
    }

    private MindMap loadFromJSON(File file) throws IOException {
        @SuppressWarnings("unchecked")
        Map<String, Object> data = jsonMapper.readValue(file, Map.class);
        return deserializeMap(data);
    }

    public void saveAsXML(MindMap map, File file) throws IOException {
        Document doc = DocumentHelper.createDocument();
        Element rootEl = doc.addElement("mindmap");
        rootEl.addAttribute("title", map.getTitle());

        Element rootNode = serializeNodeXML(map.getRoot(), rootEl);
        rootEl.add(rootNode);

        OutputFormat format = OutputFormat.createPrettyPrint();
        XMLWriter writer = new XMLWriter(new FileWriter(file), format);
        writer.write(doc);
        writer.close();
    }

    private MindMap loadFromXML(File file) throws IOException {
        try {
            SAXReader reader = new SAXReader();
            Document doc = reader.read(file);
            Element rootEl = doc.getRootElement();

            String title = rootEl.attributeValue("title");
            MindMap map = new MindMap(title != null ? title : "Untitled");

            Element rootNodeEl = rootEl.element("node");
            if (rootNodeEl != null) {
                Node root = deserializeNodeXML(rootNodeEl, null);
                map.setRoot(root);
            }

            return map;
        } catch (DocumentException e) {
            throw new IOException("Failed to parse XML", e);
        }
    }

    // ---- Serialization helpers ----

    @SuppressWarnings("unchecked")
    private Map<String, Object> serializeMap(MindMap map) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("title", map.getTitle());
        data.put("version", "1.0");
        data.put("created", map.getCreated().toString());
        data.put("modified", map.getModified().toString());
        data.put("root", serializeNode(map.getRoot()));
        return data;
    }

    private Map<String, Object> serializeNode(Node node) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", node.getId());
        data.put("text", node.getText());
        data.put("x", node.getX());
        data.put("y", node.getY());
        data.put("width", node.getWidth());
        data.put("height", node.getHeight());
        data.put("collapsed", node.isCollapsed());

        Map<String, Object> style = new LinkedHashMap<>();
        NodeStyle s = node.getStyle();
        style.put("bgColor", colorToHex(s.getBackgroundColor()));
        style.put("borderColor", colorToHex(s.getBorderColor()));
        style.put("textColor", colorToHex(s.getTextColor()));
        style.put("fontName", s.getFontName());
        style.put("fontSize", s.getFontSize());
        style.put("shapeType", s.getShapeType().name());
        data.put("style", style);

        if (!node.getChildren().isEmpty()) {
            List<Map<String, Object>> children = new ArrayList<>();
            for (Node child : node.getChildren()) {
                children.add(serializeNode(child));
            }
            data.put("children", children);
        }

        return data;
    }

    @SuppressWarnings("unchecked")
    private MindMap deserializeMap(Map<String, Object> data) {
        String title = (String) data.getOrDefault("title", "Untitled");
        MindMap map = new MindMap(title);

        if (data.containsKey("root")) {
            Map<String, Object> rootData = (Map<String, Object>) data.get("root");
            Node root = deserializeNode(rootData, null);
            map.setRoot(root);
        }

        return map;
    }

    @SuppressWarnings("unchecked")
    private Node deserializeNode(Map<String, Object> data, Node parent) {
        String text = (String) data.getOrDefault("text", "Node");
        Node node = new Node(text);

        if (data.containsKey("x")) node.setX(((Number) data.get("x")).intValue());
        if (data.containsKey("y")) node.setY(((Number) data.get("y")).intValue());
        if (data.containsKey("width")) node.setWidth(((Number) data.get("width")).intValue());
        if (data.containsKey("height")) node.setHeight(((Number) data.get("height")).intValue());
        if (data.containsKey("collapsed")) node.setCollapsed((Boolean) data.get("collapsed"));

        if (data.containsKey("style")) {
            Map<String, Object> styleData = (Map<String, Object>) data.get("style");
            NodeStyle style = node.getStyle();
            if (styleData.containsKey("bgColor")) style.setBackgroundColor(hexToColor((String) styleData.get("bgColor")));
            if (styleData.containsKey("borderColor")) style.setBorderColor(hexToColor((String) styleData.get("borderColor")));
            if (styleData.containsKey("textColor")) style.setTextColor(hexToColor((String) styleData.get("textColor")));
            if (styleData.containsKey("fontName")) style.setFontName((String) styleData.get("fontName"));
            if (styleData.containsKey("fontSize")) style.setFontSize(((Number) styleData.get("fontSize")).intValue());
            if (styleData.containsKey("shapeType")) {
                try { style.setShapeType(NodeStyle.ShapeType.valueOf((String) styleData.get("shapeType"))); }
                catch (IllegalArgumentException ignored) {}
            }
        }

        if (parent != null) {
            parent.addChild(node);
        }

        if (data.containsKey("children")) {
            List<Map<String, Object>> children = (List<Map<String, Object>>) data.get("children");
            for (Map<String, Object> childData : children) {
                deserializeNode(childData, node);
            }
        }

        return node;
    }

    // ---- XML serialization ----

    private Element serializeNodeXML(Node node, Element parentEl) {
        Element el = parentEl.addElement("node");
        el.addAttribute("id", node.getId());
        el.addAttribute("text", node.getText());
        el.addAttribute("x", String.valueOf(node.getX()));
        el.addAttribute("y", String.valueOf(node.getY()));
        el.addAttribute("width", String.valueOf(node.getWidth()));
        el.addAttribute("height", String.valueOf(node.getHeight()));
        if (node.isCollapsed()) el.addAttribute("collapsed", "true");

        Element styleEl = el.addElement("style");
        NodeStyle s = node.getStyle();
        styleEl.addAttribute("bgColor", colorToHex(s.getBackgroundColor()));
        styleEl.addAttribute("borderColor", colorToHex(s.getBorderColor()));
        styleEl.addAttribute("textColor", colorToHex(s.getTextColor()));
        styleEl.addAttribute("fontName", s.getFontName());
        styleEl.addAttribute("fontSize", String.valueOf(s.getFontSize()));
        styleEl.addAttribute("shapeType", s.getShapeType().name());

        for (Node child : node.getChildren()) {
            serializeNodeXML(child, el);
        }

        return el;
    }

    @SuppressWarnings("unchecked")
    private Node deserializeNodeXML(Element el, Node parent) {
        String text = el.attributeValue("text");
        Node node = new Node(text != null ? text : "Node");

        try { node.setX(Integer.parseInt(el.attributeValue("x"))); } catch (Exception ignored) {}
        try { node.setY(Integer.parseInt(el.attributeValue("y"))); } catch (Exception ignored) {}
        try { node.setWidth(Integer.parseInt(el.attributeValue("width"))); } catch (Exception ignored) {}
        try { node.setHeight(Integer.parseInt(el.attributeValue("height"))); } catch (Exception ignored) {}
        if ("true".equals(el.attributeValue("collapsed"))) node.setCollapsed(true);

        Element styleEl = el.element("style");
        if (styleEl != null) {
            NodeStyle style = node.getStyle();
            String bg = styleEl.attributeValue("bgColor");
            String border = styleEl.attributeValue("borderColor");
            String textC = styleEl.attributeValue("textColor");
            if (bg != null) style.setBackgroundColor(hexToColor(bg));
            if (border != null) style.setBorderColor(hexToColor(border));
            if (textC != null) style.setTextColor(hexToColor(textC));
            String fontName = styleEl.attributeValue("fontName");
            if (fontName != null) style.setFontName(fontName);
            try { style.setFontSize(Integer.parseInt(styleEl.attributeValue("fontSize"))); } catch (Exception ignored) {}
            String shape = styleEl.attributeValue("shapeType");
            if (shape != null) {
                try { style.setShapeType(NodeStyle.ShapeType.valueOf(shape)); } catch (IllegalArgumentException ignored) {}
            }
        }

        if (parent != null) {
            parent.addChild(node);
        }

        for (Element childEl : el.elements("node")) {
            deserializeNodeXML(childEl, node);
        }

        return node;
    }

    // ---- Helpers ----

    private static String colorToHex(Color c) {
        return String.format("#%02X%02X%02X", c.getRed(), c.getGreen(), c.getBlue());
    }

    private static Color hexToColor(String hex) {
        if (hex == null || hex.length() < 7) return Color.GRAY;
        try {
            return new Color(
                Integer.parseInt(hex.substring(1, 3), 16),
                Integer.parseInt(hex.substring(3, 5), 16),
                Integer.parseInt(hex.substring(5, 7), 16)
            );
        } catch (Exception e) {
            return Color.GRAY;
        }
    }
}
