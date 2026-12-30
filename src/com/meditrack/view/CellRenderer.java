package com.meditrack.view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

/** Decides how each cell and each column heading looks. */
public class CellRenderer extends DefaultTableCellRenderer {

    private final boolean coloredStatus;           // true = a colour behind the status
    private Color statusColor;                     // null = this cell has none

    public CellRenderer() {
        this(false);
    }

    public CellRenderer(boolean coloredStatus) {
        this.coloredStatus = coloredStatus;
    }

    /** Swing calls this method by itself for every cell. The headings are row -1. */
    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {
        super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
        setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));   // space around the text

        // numbers line up on the right, everything else on the left
        String columnName = table.getColumnName(column);
        if (columnName.equals("Qty") || columnName.equals("Price (Rs.)")
                || columnName.equals("Medicines")) {
            setHorizontalAlignment(RIGHT);
        } else {
            setHorizontalAlignment(LEFT);
        }

        statusColor = null;
        if (row == -1) {                               // a column heading
            setFont(Theme.font(Font.BOLD, 13));
            setForeground(Theme.GREY_TEXT);
            setBackground(Theme.WHITE);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.FIELD_LINE),   // line under it
                    BorderFactory.createEmptyBorder(0, 10, 0, 10)));
        } else if (columnName.equals("Status")) {
            setForeground(getStatusColor(value.toString()));
            if (coloredStatus) {
                statusColor = getLightColor(value.toString());
                setForeground(Theme.TEXT);
                setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 10));
            }
        } else if (isSelected) {
            setForeground(table.getSelectionForeground());
        } else {
            setForeground(Theme.TEXT);
        }
        return this;
    }

    /** Red is expired, orange needs attention and grey is fine. */
    private Color getStatusColor(String status) {
        if (status.equals("Expired")) {
            return Theme.RED;
        } else if (status.equals("In Stock")) {
            return Theme.GREY_TEXT;
        } else {
            return Theme.ORANGE;
        }
    }

    /** The light colour that goes behind a status. */
    private Color getLightColor(String status) {
        if (status.equals("Expired")) {
            return Theme.LIGHT_RED;
        } else if (status.equals("In Stock")) {
            return Theme.LIGHT_GREEN;
        } else {
            return Theme.LIGHT_YELLOW;
        }
    }

    /** Swing calls this to draw the cell. A status gets a rounded shape behind its text. */
    @Override
    protected void paintComponent(Graphics g) {
        if (statusColor == null) {
            super.paintComponent(g);
            return;
        }
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);    // smooth edges
        g2.setColor(getBackground());
        g2.fillRect(0, 0, getWidth(), getHeight());

        int width = getFontMetrics(getFont()).stringWidth(getText()) + 20;
        g2.setColor(statusColor);
        g2.fillRoundRect(10, getHeight() / 2 - 12, width, 24, 24, 24);
        setOpaque(false);                              // so the shape is not painted over
        super.paintComponent(g);
        setOpaque(true);
    }
}
