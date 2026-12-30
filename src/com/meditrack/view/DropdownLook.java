package com.meditrack.view;

import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.plaf.basic.BasicComboBoxUI;

/** A flat dropdown with a small arrow, instead of Swing's normal grey one. */
public class DropdownLook extends BasicComboBoxUI {

    /** Swing calls this to create the arrow on the right. */
    @Override
    protected JButton createArrowButton() {
        JButton arrow = new JButton("\u25BE");         // the character for a small down arrow
        arrow.setFont(new Font("SansSerif", Font.PLAIN, 14));
        arrow.setBorder(BorderFactory.createEmptyBorder());
        arrow.setContentAreaFilled(false);
        return arrow;
    }
}
