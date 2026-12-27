package com.meditrack.view;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

/** A panel with rounded corners. */
public class RoundedPanel extends JPanel {

    public RoundedPanel(LayoutManager layout) {
        super(layout);
        setBackground(Color.WHITE);                    // white, unless it is changed later
        setOpaque(false);                              // so the corners stay see-through
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
    }

    /** Swing calls this to draw the panel. */
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);    // smooth edges
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
        g2.setColor(Theme.LINE_GREY);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
    }
}
