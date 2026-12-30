package com.meditrack.view;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import javax.swing.JPanel;

/** The background of the Login screen: light pink that slowly turns into light blue. */
public class SoftBackground extends JPanel {

    public SoftBackground() {
        super(new GridBagLayout());                    // keeps what is inside in the middle
    }

    /** Swing calls this to draw the panel. */
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setPaint(new GradientPaint(0, 0, new Color(252, 232, 232),
                getWidth(), getHeight(), new Color(196, 219, 242)));
        g2.fillRect(0, 0, getWidth(), getHeight());
    }
}
