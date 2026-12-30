package com.meditrack.view;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

/** A coloured panel with rounded corners. */
public class RoundedPanel extends JPanel {

    public RoundedPanel(LayoutManager layout, Color color) {
        super(layout);
        setBackground(color);
        setOpaque(false);                              // so the corners stay see-through
        setBorder(BorderFactory.createEmptyBorder(10, 16, 12, 16));
    }

    /** Swing calls this to draw the panel. */
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);    // smooth edges
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
    }
}
