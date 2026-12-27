package com.meditrack.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** The colours, buttons and cards used on every screen. */
public class Theme {

    // every screen is the same size
    public static final int WINDOW_WIDTH = 1200;
    public static final int WINDOW_HEIGHT = 720;

    public static final Color DARK_BLUE = new Color(10, 36, 99);
    public static final Color BLUE = new Color(25, 103, 210);
    public static final Color LIGHT_BLUE = new Color(224, 235, 252);
    public static final Color WELCOME_BLUE = new Color(207, 225, 253);
    public static final Color BACKGROUND = new Color(240, 242, 247);
    public static final Color HEADER_GREY = new Color(226, 229, 235);
    public static final Color LINE_GREY = new Color(214, 219, 228);

    public static final Color GREEN = new Color(208, 245, 208);
    public static final Color YELLOW = new Color(255, 243, 176);
    public static final Color RED = new Color(255, 208, 208);

    /** Creates a rounded button with white text. */
    public static JButton createButton(String text, Color color) {
        JButton button = new RoundedButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("SansSerif", Font.PLAIN, 14));
        button.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));   // space around the text
        button.setFocusPainted(false);                 // no outline around the text
        return button;
    }

    /** Creates a rounded card with an icon, a big number and a label. */
    public static JPanel createCard(String icon, String label, String value) {
        JLabel number = new JLabel(value);
        number.setFont(new Font("SansSerif", Font.BOLD, 21));

        JPanel text = new JPanel(new GridLayout(2, 1));
        text.setBackground(Color.WHITE);
        text.add(number);
        text.add(new JLabel(label));

        JPanel card = new RoundedPanel(new BorderLayout(14, 0));
        card.add(new CardIcon(icon), BorderLayout.WEST);
        card.add(text, BorderLayout.CENTER);
        return card;
    }
}
