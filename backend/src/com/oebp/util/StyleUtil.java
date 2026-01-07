package com.oebp.util;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public class StyleUtil {
    // Colors from User Request (Hex to RGB)
    public static final Color WHITE = new Color(255, 255, 255);
    public static final Color LIGHT_GRAY = new Color(242, 242, 242);
    public static final Color PANEL_GRAY = new Color(224, 224, 224);
    public static final Color BORDER_GRAY = new Color(192, 192, 192);
    public static final Color BACKGROUND_COLOR = WHITE; // Added for compatibility
    public static final Color PRIMARY_BLUE = new Color(25, 118, 210); // #1976D2
    public static final Color TEXT_DARK = new Color(51, 51, 51); // #333333
    public static final Color TEXT_SUB = new Color(102, 102, 102); // #666666

    // Status Colors
    public static final Color SUCCESS_GREEN = new Color(46, 125, 50); // #2E7D32
    public static final Color PENDING_ORANGE = new Color(245, 124, 0); // #F57C00
    public static final Color FAILED_RED = new Color(211, 47, 47); // #D32F2F

    // Fonts
    public static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 24);
    public static final Font SUBTITLE_FONT = new Font("SansSerif", Font.BOLD, 16);
    public static final Font BODY_FONT = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font LABEL_FONT = new Font("SansSerif", Font.BOLD, 14);

    public static void styleButton(JButton button) {
        button.setBackground(PRIMARY_BLUE);
        button.setForeground(WHITE);
        button.setFont(LABEL_FONT);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setBorder(new EmptyBorder(10, 20, 10, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public static void styleSecondaryButton(JButton button) {
        button.setBackground(WHITE);
        button.setForeground(PRIMARY_BLUE);
        button.setFont(LABEL_FONT);
        button.setFocusPainted(false);
        button.setBorder(new LineBorder(PRIMARY_BLUE, 1));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public static void styleLabel(JLabel label, Font font, Color color) {
        label.setFont(font);
        label.setForeground(color);
    }

    public static void styleTextField(JTextField textField) {
        textField.setFont(BODY_FONT);
        textField.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_GRAY, 1),
                new EmptyBorder(5, 10, 5, 10)));
    }

    public static Border getCardBorder() {
        return BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_GRAY, 1),
                new EmptyBorder(15, 15, 15, 15));
    }
}
