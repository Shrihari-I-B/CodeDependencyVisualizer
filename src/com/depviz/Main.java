package com.depviz;

import com.depviz.ui.MainApplication;

import javax.swing.*;

/**
 * Entry point for the Code Dependency Visualizer.
 */
public class Main {

    public static void main(String[] args) {
        // Use system look and feel for file dialogs, but override colors
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // Fallback
        }

        // Override UIManager defaults for dark theme
        UIManager.put("Panel.background", new java.awt.Color(15, 15, 15));
        UIManager.put("OptionPane.background", new java.awt.Color(26, 26, 26));
        UIManager.put("OptionPane.messageForeground", new java.awt.Color(220, 220, 220));
        UIManager.put("OptionPane.messageFont", new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
        UIManager.put("Button.background", new java.awt.Color(38, 38, 42));
        UIManager.put("Button.foreground", new java.awt.Color(212, 212, 212));
        UIManager.put("Button.font", new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
        UIManager.put("TextField.background", new java.awt.Color(45, 45, 48));
        UIManager.put("TextField.foreground", new java.awt.Color(212, 212, 212));
        UIManager.put("List.background", new java.awt.Color(37, 37, 38));
        UIManager.put("List.foreground", new java.awt.Color(212, 212, 212));
        UIManager.put("List.selectionBackground", new java.awt.Color(0, 122, 204));
        UIManager.put("ComboBox.background", new java.awt.Color(45, 45, 48));
        UIManager.put("ComboBox.foreground", new java.awt.Color(212, 212, 212));
        UIManager.put("ScrollPane.background", new java.awt.Color(30, 30, 30));
        UIManager.put("Viewport.background", new java.awt.Color(30, 30, 30));
        UIManager.put("Menu.foreground", new java.awt.Color(212, 212, 212));
        UIManager.put("Menu.background", new java.awt.Color(44, 44, 46));
        UIManager.put("MenuBar.background", new java.awt.Color(44, 44, 46));
        UIManager.put("MenuItem.foreground", new java.awt.Color(212, 212, 212));
        UIManager.put("MenuItem.background", new java.awt.Color(44, 44, 46));
        UIManager.put("MenuItem.selectionBackground", new java.awt.Color(0, 122, 204));
        UIManager.put("MenuItem.selectionForeground", new java.awt.Color(255, 255, 255));
        UIManager.put("MenuItem.acceleratorForeground", new java.awt.Color(150, 150, 150));
        UIManager.put("PopupMenu.background", new java.awt.Color(44, 44, 46));
        UIManager.put("PopupMenu.border", BorderFactory.createLineBorder(new java.awt.Color(60, 60, 62)));
        UIManager.put("Separator.foreground", new java.awt.Color(60, 60, 62));
        UIManager.put("SplitPane.background", new java.awt.Color(30, 30, 30));
        UIManager.put("SplitPaneDivider.draggingColor", new java.awt.Color(0, 122, 204));
        UIManager.put("ScrollBar.background", new java.awt.Color(30, 30, 30));
        UIManager.put("ScrollBar.thumb", new java.awt.Color(60, 60, 62));
        UIManager.put("ScrollBar.thumbHighlight", new java.awt.Color(80, 80, 82));

        SwingUtilities.invokeLater(() -> {
            MainApplication app = new MainApplication();
            app.setVisible(true);
        });
    }
}
