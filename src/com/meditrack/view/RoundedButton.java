package com.meditrack.view;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JButton;

/** A flat button with slightly rounded corners. */
public class RoundedButton extends JButton {

    public RoundedButton(String text) {
        super(text);
        setContentAreaFilled(false);                   // turn off the normal button drawing
        setOpaque(false);
        setRolloverEnabled(true);                      // notice when the mouse is over it
    }

    /** Swing calls this to draw the button. */
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);    // smooth edges

        g2.setColor(getBackground());
        if (getModel().isRollover()) {                 // a little darker under the mouse
            g2.setColor(new Color(getBackground().getRed() * 93 / 100,
                    getBackground().getGreen() * 93 / 100,
                    getBackground().getBlue() * 93 / 100));
        }
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);

        if (getBackground().equals(Color.WHITE)) {     // white buttons get a grey outline
            g2.setColor(Theme.FIELD_LINE);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        }
        super.paintComponent(g);                       // draws the text on top
    }
}
