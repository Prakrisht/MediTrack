package com.meditrack.view;

import java.awt.Color;
import java.awt.Component;
import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

/** Decides how each cell in the medicine table looks. */
public class CellRenderer extends DefaultTableCellRenderer {

    /** Swing calls this method by itself for every cell. */
    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {
        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));   // space around the text

        // line up the text: numbers on the right, status in the middle
        String columnName = table.getColumnName(column);
        if (columnName.equals("Qty") || columnName.equals("Price (Rs.)")) {
            setHorizontalAlignment(RIGHT);
        } else if (columnName.equals("Status")) {
            setHorizontalAlignment(CENTER);
        } else {
            setHorizontalAlignment(LEFT);
        }

        // choose the background colour
        if (columnName.equals("Status")) {
            setForeground(Color.BLACK);
            setBackground(getStatusColor(value.toString()));
        } else if (!isSelected) {
            setForeground(Color.BLACK);
            setBackground(Color.WHITE);
        }
        return this;
    }

    /** Green is fine, red is expired and yellow needs attention. */
    private Color getStatusColor(String status) {
        if (status.equals("In Stock")) {
            return Theme.GREEN;
        } else if (status.equals("Expired")) {
            return Theme.RED;
        } else {
            return Theme.YELLOW;
        }
    }
}
