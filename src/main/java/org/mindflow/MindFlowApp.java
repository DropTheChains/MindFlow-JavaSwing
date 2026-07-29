package org.mindflow;

import com.formdev.flatlaf.*;
import org.mindflow.view.*;

import javax.swing.*;
import java.awt.*;

public class MindFlowApp {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            setupLookAndFeel();
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }

    private static void setupLookAndFeel() {
        try {
            FlatDarkLaf.setup();

            UIManager.put("TitlePane.background", new Color(43, 43, 43));
            UIManager.put("TitlePane.foreground", Color.WHITE);
            UIManager.put("Component.arc", 8);
            UIManager.put("Button.arc", 6);
            UIManager.put("TextComponent.arc", 6);
            UIManager.put("ScrollBar.showButtons", true);
            UIManager.put("ScrollBar.thumbArc", 999);
            UIManager.put("ScrollBar.trackArc", 999);

            System.setProperty("awt.useSystemAAFontSettings", "lcd");
            System.setProperty("swing.aatext", "true");

        } catch (Exception e) {
            System.err.println("Failed to set FlatLaf theme, falling back to system L&F");
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
        }
    }
}
