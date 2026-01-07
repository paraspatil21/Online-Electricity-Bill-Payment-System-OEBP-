package com.oebp.util;

import java.awt.*;
import javax.swing.*;

/**
 * Style Util strictly using standard Swing/AWT components and layouts.
 * Modified to prioritize "defaulty" appearance as requested.
 */
public class StyleUtil {
    // Basic System-like Palette
    public static final Color WHITE = Color.WHITE;
    public static final Color LIGHT_GRAY = new Color(240, 240, 240);
    public static final Color PRIMARY_BLUE = new Color(0, 102, 204); // Standard Blue
    public static final Color SUCCESS_GREEN = new Color(0, 153, 51);
    public static final Color PENDING_ORANGE = new Color(255, 153, 0);
    public static final Color FAILED_RED = Color.RED;
    public static final Color BACKGROUND_COLOR = WHITE;

    // Standard Fonts
    public static final Font TITLE_FONT = new Font("Arial", Font.BOLD, 22);
    public static final Font SUBTITLE_FONT = new Font("Arial", Font.BOLD, 18);
    public static final Font LABEL_FONT = new Font("Arial", Font.BOLD, 14);
    public static final Font BODY_FONT = new Font("Arial", Font.PLAIN, 14);

    /**
     * Minimal styling to maintain a "normal" default button look.
     */
    public static void styleButton(JButton button) {
        button.setFont(LABEL_FONT);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        // We let the System Look and Feel handle the default background/colors
    }

    /**
     * Minimal styling for secondary buttons.
     */
    public static void styleSecondaryButton(JButton button) {
        button.setFont(BODY_FONT);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    /**
     * Standard text field font setup.
     */
    public static void styleTextField(JTextField textField) {
        textField.setFont(BODY_FONT);
    }
}
