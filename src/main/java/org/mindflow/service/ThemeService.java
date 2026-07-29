package org.mindflow.service;

import com.formdev.flatlaf.*;
import org.mindflow.model.*;

import javax.swing.*;

public class ThemeService {

    public enum AppTheme {
        DARK("Dark", FlatDarkLaf.class.getName()),
        LIGHT("Light", FlatLightLaf.class.getName()),
        INTELLIJ("IntelliJ", FlatIntelliJLaf.class.getName()),
        DRACULA("Dracula", FlatDarculaLaf.class.getName());

        private final String name;
        private final String lafClass;

        AppTheme(String name, String lafClass) {
            this.name = name;
            this.lafClass = lafClass;
        }

        public String getName() { return name; }
        public String getLafClass() { return lafClass; }
    }

    public void applyTheme(AppTheme theme) {
        try {
            UIManager.setLookAndFeel(theme.getLafClass());
            for (java.awt.Window w : java.awt.Window.getWindows()) {
                SwingUtilities.updateComponentTreeUI(w);
            }
        } catch (Exception e) {
            System.err.println("Failed to set theme: " + e.getMessage());
        }
    }

    public static MapTheme getMindMapThemeForAppTheme(AppTheme appTheme) {
        return switch (appTheme) {
            case DARK, DRACULA -> MapTheme.createDefaultDark();
            case LIGHT, INTELLIJ -> MapTheme.createDefaultLight();
        };
    }
}
