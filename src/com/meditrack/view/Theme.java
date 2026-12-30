package com.meditrack.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.plaf.metal.MetalLookAndFeel;

/** The colours, fonts, buttons and tables used on every screen. */
public class Theme {

    // every screen is the same size
    public static final int WINDOW_WIDTH = 1200;
    public static final int WINDOW_HEIGHT = 720;

    public static final Color BACKGROUND = new Color(245, 247, 252);   // behind everything
    public static final Color WHITE = Color.WHITE;                     // the panels
    public static final Color BLACK = Color.BLACK;                     // main buttons, menu
    public static final Color TEXT = new Color(20, 22, 28);
    public static final Color GREY_TEXT = new Color(98, 104, 118);
    public static final Color LINE = new Color(230, 233, 240);
    public static final Color FIELD_LINE = new Color(196, 202, 214);

    // light colours for the totals and statuses, and yellow for the chart bars
    public static final Color LIGHT_BLUE = new Color(226, 239, 254);
    public static final Color LIGHT_YELLOW = new Color(254, 241, 212);
    public static final Color LIGHT_GREEN = new Color(226, 248, 229);
    public static final Color LIGHT_PURPLE = new Color(233, 229, 252);
    public static final Color LIGHT_RED = new Color(253, 226, 226);
    public static final Color YELLOW = new Color(252, 211, 100);

    // the colours of the status words
    public static final Color RED = new Color(196, 43, 43);
    public static final Color ORANGE = new Color(166, 94, 0);

    /** Sets the look of the parts Swing draws itself. Called once, when the app starts. */
    public static void setUp() {
        try {
            MetalLookAndFeel.setCurrentTheme(new SwingColors());
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (UnsupportedLookAndFeelException e) {
            System.out.println("Using the normal Swing colours");   // the app still works
        }

        String[] parts = {"Label", "TextField", "PasswordField", "ComboBox", "Button", "OptionPane"};
        for (String part : parts) {
            UIManager.put(part + ".font", font(Font.PLAIN, 14));
        }
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("OptionPane.background", BACKGROUND);
        UIManager.put("ComboBox.background", WHITE);
        UIManager.put("ComboBox.selectionBackground", LIGHT_BLUE);

        // plain colours instead of the shiny ones Swing normally uses
        UIManager.put("Button.gradient", Arrays.asList(0f, 0f, WHITE, WHITE, WHITE));
        UIManager.put("ScrollBar.gradient", Arrays.asList(0f, 0f, LINE, LINE, LINE));
    }

    /** Returns the app's font. Segoe UI is the normal font on Windows. */
    public static Font font(int style, int size) {
        return new Font("Segoe UI", style, size);
    }

    /** Creates a label with this style, size and colour. */
    public static JLabel createLabel(String text, int style, int size, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font(style, size));
        label.setForeground(color);
        return label;
    }

    /** Creates a black button, for the main action on a screen. */
    public static JButton createMainButton(String text) {
        JButton button = createButton(text);
        button.setBackground(BLACK);
        button.setForeground(WHITE);
        return button;
    }

    /** Creates a white button with a grey outline. */
    public static JButton createButton(String text) {
        JButton button = new RoundedButton(text);
        button.setBackground(WHITE);
        button.setForeground(TEXT);
        button.setFont(font(Font.PLAIN, 14));
        button.setFocusPainted(false);                 // no outline around the text
        button.setBorder(BorderFactory.createEmptyBorder(7, 16, 8, 16));   // space around the text
        return button;
    }

    /** Gives a text box a rounded outline. */
    public static void styleField(JComponent field) {
        field.setBorder(new RoundedBorder());
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, 36));
    }

    /** Gives a dropdown the same outline, and a flat arrow. */
    public static void styleDropdown(JComboBox<?> box) {
        box.setUI(new DropdownLook());
        box.setBackground(WHITE);
        styleField(box);
        box.setPreferredSize(new Dimension(box.getPreferredSize().width + 6, 36));
    }

    /** Creates one form item: a label with its input box under it. */
    public static JPanel createFormItem(String text, JComponent field) {
        JPanel item = new JPanel(new BorderLayout(0, 4));
        item.setOpaque(false);
        item.add(createLabel(text, Font.PLAIN, 14, TEXT), BorderLayout.NORTH);
        item.add(field, BorderLayout.CENTER);
        return item;
    }

    /** Creates a coloured box: a small name with a number under it. */
    public static JPanel createTotal(String name, String number, Color color) {
        JPanel total = new RoundedPanel(new BorderLayout(), color);
        total.setBorder(BorderFactory.createEmptyBorder(6, 16, 8, 16));
        total.add(createLabel(name, Font.PLAIN, 14, TEXT), BorderLayout.NORTH);
        total.add(createLabel(number, Font.BOLD, 22, TEXT), BorderLayout.CENTER);
        return total;
    }

    /** Creates the top of a screen: a big title, with a grey line of text under it. */
    public static JPanel createHeading(String title, JLabel textUnder) {
        textUnder.setFont(font(Font.PLAIN, 14));
        textUnder.setForeground(GREY_TEXT);

        JPanel panel = new JPanel(new BorderLayout(0, 2));
        panel.setOpaque(false);
        panel.add(createLabel(title, Font.BOLD, 26, TEXT), BorderLayout.NORTH);
        panel.add(textUnder, BorderLayout.CENTER);
        return panel;
    }

    /** Puts buttons next to each other, without stretching them. */
    public static JPanel createButtonRow(JButton... buttons) {
        JPanel row = new JPanel(new GridLayout(1, 0, 8, 0));   // 1 row, equal columns
        row.setOpaque(false);
        for (JButton button : buttons) {
            row.add(button);
        }
        JPanel panel = new JPanel(new GridBagLayout());   // keeps the row its own size
        panel.setOpaque(false);
        panel.add(row);
        return panel;
    }

    /** Creates a white panel: a small heading with a table or chart under it. */
    public static JPanel createSection(String heading, JComponent inside) {
        JPanel section = new RoundedPanel(new BorderLayout(0, 4), WHITE);
        section.add(createLabel(heading, Font.BOLD, 16, TEXT), BorderLayout.NORTH);
        section.add(inside, BorderLayout.CENTER);
        return section;
    }

    /** Sets the fonts, colours and sizes of a table, then puts it in a scroll pane. */
    public static JScrollPane createTablePane(JTable table) {
        table.setDefaultEditor(Object.class, null);    // cells are read-only
        table.setDefaultRenderer(Object.class, new CellRenderer());
        table.getTableHeader().setDefaultRenderer(new CellRenderer());
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(LIGHT_BLUE);
        table.setSelectionForeground(TEXT);
        table.setFont(font(Font.PLAIN, 14));
        table.setRowHeight(31);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));   // no gaps between columns
        table.setGridColor(LINE);
        table.getTableHeader().setPreferredSize(new Dimension(0, 30));
        table.getTableHeader().setReorderingAllowed(false);

        JScrollPane pane = new JScrollPane(table);
        pane.setBorder(BorderFactory.createEmptyBorder());
        pane.getViewport().setBackground(WHITE);
        return pane;
    }

    /** Gives a table higher rows, and a colour behind each status. */
    public static void useColoredStatus(JTable table, int rowHeight) {
        table.setDefaultRenderer(Object.class, new CellRenderer(true));
        table.setRowHeight(rowHeight);
    }
}
