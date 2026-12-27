package com.meditrack.view;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/** A simple bar chart, with one bar for each value. */
public class BarChart extends JPanel {

    private static final int BAR_WIDTH = 28;

    private final String[] labels;
    private final double[] values;

    public BarChart(String[] labels, double[] values) {
        this.labels = labels;
        this.values = values;
        setBackground(Color.WHITE);
    }

    /** Swing calls this to draw the chart. */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);    // smooth edges
        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));

        // find the biggest value, because it gets the tallest bar
        double biggest = 1;
        for (double value : values) {
            if (value > biggest) {
                biggest = value;
            }
        }

        int bottom = getHeight() - 24;                 // leaves room for the labels
        int tallest = bottom - 22;                     // leaves room for the numbers
        int space = getWidth() / values.length;        // width for each bar

        for (int i = 0; i < values.length; i++) {
            int middle = space * i + space / 2;
            int height = (int) (values[i] / biggest * tallest);

            g2.setColor(Theme.BLUE);
            g2.fillRect(middle - BAR_WIDTH / 2, bottom - height, BAR_WIDTH, height);

            g2.setColor(Color.DARK_GRAY);
            drawCentred(g2, String.format("%.0f", values[i]), middle, bottom - height - 6);
            drawCentred(g2, labels[i], middle, bottom + 18); 
        }

        g2.setColor(Theme.LINE_GREY);
        g2.drawLine(0, bottom, getWidth(), bottom);
    }

    /** Draws text with its middle at x. */
    private void drawCentred(Graphics2D g2, String text, int x, int y) {
        FontMetrics size = g2.getFontMetrics();
        g2.drawString(text, x - size.stringWidth(text) / 2, y);
    }
}
