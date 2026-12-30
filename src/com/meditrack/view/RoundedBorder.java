package com.meditrack.view;

import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.border.AbstractBorder;

/** A thin grey outline with rounded corners, for text boxes and dropdowns. */
public class RoundedBorder extends AbstractBorder {

    /** Swing calls this to draw the outline. */
    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        Graphics2D g2 = (Graphics2D) g.create();       // a copy, so nothing else is affected
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);    // smooth edges
        g2.setColor(Theme.FIELD_LINE);
        g2.drawRoundRect(x, y, width - 1, height - 1, 12, 12);
        g2.dispose();
    }

    /** The space between the outline and the text. */
    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(3, 10, 3, 10);
    }
}
