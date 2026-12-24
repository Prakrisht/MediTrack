package com.meditrack.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/** A small picture on a coloured square: "cross", "low", "clock" or "money". */
public class CardIcon extends JPanel {

    private final String type;

    public CardIcon(String type) {
        this.type = type;
        setOpaque(false);
        setPreferredSize(new Dimension(40, 40));
    }

    /** Swing calls this to draw the icon. */
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);    // smooth edges
        g2.setStroke(new BasicStroke(3));              // lines 3 pixels thick
        int top = (getHeight() - 40) / 2;              // keeps the icon in the middle

        if (type.equals("cross")) {
            drawSquare(g2, top, Theme.LIGHT_BLUE, Theme.BLUE);
            g2.drawLine(20, top + 11, 20, top + 29);
            g2.drawLine(11, top + 20, 29, top + 20);
        } else if (type.equals("low")) {
            drawSquare(g2, top, new Color(253, 235, 220), new Color(178, 84, 8));
            g2.drawLine(20, top + 11, 20, top + 28);
            g2.drawLine(20, top + 28, 14, top + 22);
            g2.drawLine(20, top + 28, 26, top + 22);
        } else if (type.equals("clock")) {
            drawSquare(g2, top, new Color(253, 243, 208), new Color(138, 97, 0));
            g2.drawOval(10, top + 10, 20, 20);
            g2.drawLine(20, top + 20, 20, top + 14);
            g2.drawLine(20, top + 20, 24, top + 22);
        } else {
            drawSquare(g2, top, new Color(221, 243, 230), new Color(20, 110, 68));
            g2.setFont(new Font("SansSerif", Font.BOLD, 15));
            g2.drawString("Rs", 11, top + 25);
        }
    }

    /** Draws the square, then sets the colour for the picture on it. */
    private void drawSquare(Graphics2D g2, int top, Color square, Color picture) {
        g2.setColor(square);
        g2.fillRoundRect(0, top, 40, 40, 16, 16);
        g2.setColor(picture);
    }
}
