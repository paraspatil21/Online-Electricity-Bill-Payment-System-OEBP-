package com.oebp.util;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public class StyleUtil {
    // Basic Academic Palette
    public static final Color WHITE = Color.WHITE;
    public static final Color LIGHT_GRAY = new Color(240, 240, 240);
    public static final Color PANEL_GRAY = new Color(224, 224, 224);
    public static final Color BORDER_GRAY = new Color(192, 192, 192);
    public static final Color BACKGROUND_COLOR = WHITE;
    
    // UI Primary Colors
    public static final Color PRIMARY_BLUE = new Color(25, 118, 210);
    public static final Color TEXT_DARK = new Color(51, 51, 51);
    
    // Status Colors
    public static final Color SUCCESS_GREEN = new Color(46, 125, 50);
    public static final Color PENDING_ORANGE = new Color(245, 124, 0);
    public static final Color FAILED_RED = new Color(211, 47, 47);

    // Standard Academic Fonts
    public static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 22);
    public static final Font SUBTITLE_FONT = new Font("SansSerif", Font.BOLD, 18);
    public static final Font LABEL_FONT = new Font("SansSerif", Font.BOLD, 14);
    public static final Font BODY_FONT = new Font("SansSerif", Font.PLAIN, 14);

    public static void styleButton(JButton button) {
        button.setBackground(PRIMARY_BLUE);
        button.setForeground(WHITE);
        button.setFont(LABEL_FONT);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(10, 20, 10, 20));
    }

    public static void styleSecondaryButton(JButton button) {
        button.setBackground(WHITE);
        button.setForeground(PRIMARY_BLUE);
        button.setFont(LABEL_FONT);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(new LineBorder(PRIMARY_BLUE, 1));
    }

    public static void styleTextField(JTextField textField) {
        textField.setFont(BODY_FONT);
        textField.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(BORDER_GRAY, 1),
            new EmptyBorder(5, 10, 5, 10)
        ));
    }
}
