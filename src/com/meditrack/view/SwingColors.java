package com.meditrack.view;

import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.metal.OceanTheme;

/** Changes the blue lines of Swing's dropdowns, scroll bars and message boxes to grey. */
public class SwingColors extends OceanTheme {

    private final ColorUIResource dark = new ColorUIResource(Theme.FIELD_LINE);
    private final ColorUIResource light = new ColorUIResource(Theme.LINE);

    // Swing calls these when it needs its two darkest line colours and its shadows

    @Override
    protected ColorUIResource getPrimary1() {
        return dark;
    }

    @Override
    protected ColorUIResource getPrimary2() {
        return light;
    }

    @Override
    protected ColorUIResource getSecondary1() {
        return dark;
    }

    @Override
    protected ColorUIResource getSecondary2() {
        return light;
    }
}
