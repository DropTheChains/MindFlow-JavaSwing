package org.mindflow.view;

import org.mindflow.model.*;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class SidePanel extends JPanel {

    private MindMapPanel mindMapPanel;
    private JLabel titleLabel;
    private JPanel propertiesPanel;
    private JTextField textField;
    private JButton bgColorBtn, textColorBtn, borderColorBtn;
    private Node selectedNode;

    public SidePanel(MindMapPanel mindMapPanel) {
        this.mindMapPanel = mindMapPanel;
        setPreferredSize(new Dimension(240, 0));
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JLabel header = new JLabel("Properties");
        header.setFont(header.getFont().deriveFont(Font.BOLD, 15f));
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        add(header, BorderLayout.NORTH);

        propertiesPanel = new JPanel();
        propertiesPanel.setLayout(new BoxLayout(propertiesPanel, BoxLayout.Y_AXIS));
        add(propertiesPanel, BorderLayout.CENTER);
    }

    public void updateForSelection(Node node) {
        this.selectedNode = node;
        propertiesPanel.removeAll();

        if (node == null) {
            propertiesPanel.revalidate();
            propertiesPanel.repaint();
            return;
        }

        JLabel nodeHeader = new JLabel(node.isRoot() ? "Root Node" : "Node");
        nodeHeader.setFont(nodeHeader.getFont().deriveFont(Font.BOLD, 13f));
        nodeHeader.setAlignmentX(LEFT_ALIGNMENT);

        // Text
        JLabel textLabel = new JLabel("Text");
        textLabel.setAlignmentX(LEFT_ALIGNMENT);
        textField = new JTextField(node.getText());
        textField.setMaximumSize(new Dimension(220, 28));
        textField.setAlignmentX(LEFT_ALIGNMENT);

        // Style
        JLabel styleLabel = new JLabel("Style");
        styleLabel.setFont(styleLabel.getFont().deriveFont(Font.BOLD, 13f));
        styleLabel.setAlignmentX(LEFT_ALIGNMENT);

        // Background color
        JLabel bgLabel = new JLabel("Background");
        bgLabel.setAlignmentX(LEFT_ALIGNMENT);
        bgColorBtn = new JButton();
        bgColorBtn.setBackground(node.getStyle().getBackgroundColor());
        bgColorBtn.setMaximumSize(new Dimension(60, 28));
        bgColorBtn.setAlignmentX(LEFT_ALIGNMENT);

        // Text color
        JLabel tcLabel = new JLabel("Text Color");
        tcLabel.setAlignmentX(LEFT_ALIGNMENT);
        textColorBtn = new JButton();
        textColorBtn.setBackground(node.getStyle().getTextColor());
        textColorBtn.setMaximumSize(new Dimension(60, 28));
        textColorBtn.setAlignmentX(LEFT_ALIGNMENT);

        propertiesPanel.add(nodeHeader);
        propertiesPanel.add(Box.createVerticalStrut(8));
        propertiesPanel.add(textLabel);
        propertiesPanel.add(textField);
        propertiesPanel.add(Box.createVerticalStrut(12));
        propertiesPanel.add(styleLabel);
        propertiesPanel.add(Box.createVerticalStrut(8));
        propertiesPanel.add(bgLabel);
        propertiesPanel.add(bgColorBtn);
        propertiesPanel.add(Box.createVerticalStrut(6));
        propertiesPanel.add(tcLabel);
        propertiesPanel.add(textColorBtn);
        propertiesPanel.add(Box.createVerticalStrut(6));

        // Collapse button
        if (!node.getChildren().isEmpty()) {
            JButton collapseBtn = new JButton(node.isCollapsed() ? "Expand" : "Collapse");
            collapseBtn.setAlignmentX(LEFT_ALIGNMENT);
            collapseBtn.setMaximumSize(new Dimension(120, 28));
            collapseBtn.addActionListener(e -> mindMapPanel.toggleCollapse(node));
            propertiesPanel.add(collapseBtn);
        }

        propertiesPanel.revalidate();
        propertiesPanel.repaint();
    }

    public void clearSelection() {
        updateForSelection(null);
    }
}
