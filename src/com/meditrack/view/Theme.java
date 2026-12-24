package com.meditrack.view;

import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;

/** The colours and button style used on every screen. */
public class Theme {

    public static final Color DARK_BLUE = new Color(10, 36, 99);
    public static final Color BLUE = new Color(25, 103, 210);
    public static final Color BACKGROUND = new Color(240, 242, 247);
    public static final Color HEADER_GREY = new Color(226, 229, 235);
    public static final Color LINE_GREY = new Color(190, 194, 202);

    public static final Color GREEN = new Color(208, 245, 208);
    public static final Color YELLOW = new Color(255, 243, 176);
    public static final Color RED = new Color(255, 208, 208);

    /** Creates a flat button with white text. */
    public static JButton createButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("SansSerif", Font.PLAIN, 14));
        button.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));   // space around the text
        button.setFocusPainted(false);                 // no outline around the text
        return button;
    }
}
