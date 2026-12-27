package com.meditrack.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.Icon;

/** A small line picture for a label or button, such as "clock" or "box". */
public class ScreenIcon implements Icon {

    private final String type;
    private final Color color;
    private final int size;

    public ScreenIcon(String type, Color color, int size) {
        this.type = type;
        this.color = color;
        this.size = size;
    }

    @Override
    public int getIconWidth() {
        return size;
    }

    @Override
    public int getIconHeight() {
        return size;
    }

    /** Swing calls this to draw the icon. */
    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();       // a copy, so the text is not affected
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);    // smooth edges
        g2.translate(x, y);                            // move to the icon's place
        g2.scale(size / 24.0, size / 24.0);            // every picture is drawn 24 x 24
        g2.setStroke(new BasicStroke(2));              // lines 2 pixels thick
        g2.setColor(color);

        if (type.equals("chart")) {
            g2.fillRect(3, 14, 4, 8);
            g2.fillRect(10, 9, 4, 13);
            g2.fillRect(17, 3, 4, 19);
        } else if (type.equals("box")) {
            g2.drawPolygon(new int[]{12, 21, 21, 12, 3, 3}, new int[]{2, 7, 17, 22, 17, 7}, 6);
            g2.drawLine(3, 7, 12, 12);
            g2.drawLine(21, 7, 12, 12);
            g2.drawLine(12, 12, 12, 22);
        } else if (type.equals("bottle")) {
            g2.drawRect(7, 2, 10, 4);                  // lid
            g2.drawRoundRect(4, 6, 16, 16, 4, 4);
            g2.drawLine(12, 11, 12, 17);
            g2.drawLine(9, 14, 15, 14);
        } else if (type.equals("warning")) {
            g2.drawPolygon(new int[]{12, 22, 2}, new int[]{3, 21, 21}, 3);
            g2.drawLine(12, 10, 12, 14);
            g2.fillOval(11, 16, 2, 2);
        } else if (type.equals("calendar")) {
            g2.drawRoundRect(3, 5, 18, 17, 4, 4);
            g2.drawLine(3, 10, 21, 10);
            g2.drawLine(8, 2, 8, 6);
            g2.drawLine(16, 2, 16, 6);
            g2.fillRect(7, 14, 2, 2);
            g2.fillRect(11, 14, 2, 2);
            g2.fillRect(15, 14, 2, 2);
        } else if (type.equals("clock")) {
            g2.drawOval(2, 2, 20, 20);
            g2.drawLine(12, 7, 12, 12);
            g2.drawLine(12, 12, 16, 14);
        } else if (type.equals("plus")) {
            g2.drawOval(2, 2, 20, 20);
            g2.drawLine(12, 7, 12, 17);
            g2.drawLine(7, 12, 17, 12);
        } else if (type.equals("pencil")) {
            g2.drawPolygon(new int[]{3, 4, 17, 21, 8}, new int[]{21, 16, 3, 7, 20}, 5);
            g2.drawLine(14, 6, 18, 10);
        } else if (type.equals("trash")) {
            g2.drawLine(3, 6, 21, 6);                  // lid
            g2.drawRect(9, 2, 6, 4);                   // handle
            g2.drawRect(5, 6, 14, 16);
            g2.drawLine(10, 11, 10, 17);
            g2.drawLine(14, 11, 14, 17);
        } else if (type.equals("list")) {
            for (int line = 5; line <= 19; line += 7) {   // three lines, each with a dot
                g2.fillRect(2, line - 1, 3, 3);
                g2.drawLine(9, line, 22, line);
            }
        }
        g2.dispose();
    }
}
