package com.meditrack.view;

import com.meditrack.controller.CategoryController;
import com.meditrack.controller.MedicineController;
import com.meditrack.model.Category;
import com.meditrack.util.Validator;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/** Shows all categories in a table. */
public class CategoryView extends JFrame {

    private final MedicineController controller;
    private final CategoryController categoryController;
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JButton addButton = Theme.createButton("Add", Theme.BLUE);
    private final JButton renameButton = Theme.createButton("Rename", Theme.BLUE);
    private final JButton deleteButton = Theme.createButton("Delete", Theme.BLUE);

    public CategoryView(MedicineController controller, CategoryController categoryController) {
        this.controller = controller;
        this.categoryController = categoryController;

        String[] columns = {"ID", "Category Name", "Medicines"};
        tableModel = new DefaultTableModel(columns, 0);
        table = new JTable(tableModel);
        styleTable();

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(Theme.BACKGROUND);

        JLabel title = new JLabel("Categories");
        title.setFont(new Font("SansSerif", Font.BOLD, 21));

        // the right side of the window: heading, table and buttons
        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBackground(Theme.BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        content.add(title, BorderLayout.NORTH);
        content.add(scrollPane, BorderLayout.CENTER);
        content.add(createButtonPanel(), BorderLayout.SOUTH);

        add(new SideMenu("Categories", this, controller, categoryController), BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        setTitle("MediTrack - Categories");
        setSize(Theme.WINDOW_WIDTH, Theme.WINDOW_HEIGHT);
        setLocationRelativeTo(null);                   // centre of the screen
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        addButton.addActionListener(e -> addCategory());
        renameButton.addActionListener(e -> renameSelected());
        deleteButton.addActionListener(e -> deleteSelected());
        refreshTable();
    }

    /** Sets the fonts, colours and sizes of the table. */
    private void styleTable() {
        table.setDefaultEditor(Object.class, null);    // cells are read-only
        table.setDefaultRenderer(Object.class, new CellRenderer());
        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        table.setRowHeight(32);
        table.setGridColor(Theme.LINE_GREY);

        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 14));
        table.getTableHeader().setBackground(Theme.HEADER_GREY);
        table.getTableHeader().setPreferredSize(new Dimension(0, 32));
    }

    /** Creates the row of buttons under the table. */
    private JPanel createButtonPanel() {
        JPanel buttons = new JPanel(new GridLayout(1, 3, 12, 0));   // 1 row, 3 equal columns
        buttons.setBackground(Theme.BACKGROUND);
        buttons.add(addButton);
        buttons.add(renameButton);
        buttons.add(deleteButton);

        // keeps the buttons on the left instead of stretching them
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Theme.BACKGROUND);
        panel.add(buttons, BorderLayout.WEST);
        return panel;
    }

    /** Clears the table and fills it again from the controller. */
    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Category c : categoryController.getAllCategories()) {
            int count = controller.countByCategory(c.getName());
            tableModel.addRow(new Object[]{c.getId(), c.getName(), count});
        }
    }

    /** Asks for a name, then adds the new category. */
    private void addCategory() {
        String text = JOptionPane.showInputDialog(this, "Category name:");
        if (text == null) {                            // the user pressed Cancel
            return;
        }
        try {
            String name = Validator.requireText(text, "Category name");
            if (categoryController.findByName(name) != null) {
                JOptionPane.showMessageDialog(this, "This category already exists");
                return;
            }
            categoryController.addCategory(new Category(categoryController.createId(), name));
            refreshTable();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    /** Asks for a new name, then renames the category and updates its medicines. */
    private void renameSelected() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a category first");
            return;
        }
        String id = (String) tableModel.getValueAt(row, 0);
        String oldName = (String) tableModel.getValueAt(row, 1);
        String text = JOptionPane.showInputDialog(this, "New name:", oldName);
        if (text == null) {                            // the user pressed Cancel
            return;
        }
        try {
            String newName = Validator.requireText(text, "Category name");
            if (categoryController.renameCategory(id, newName)) {
                controller.renameCategoryInMedicines(oldName, newName);
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this, "This category already exists");
            }
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    /** Deletes the selected category, unless medicines still use it. */
    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a category first");
            return;
        }
        String id = (String) tableModel.getValueAt(row, 0);
        String name = (String) tableModel.getValueAt(row, 1);
        if (controller.countByCategory(name) > 0) {
            JOptionPane.showMessageDialog(this, "This category still has medicines");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Delete " + name + "?",
                "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            categoryController.deleteCategory(id);
            refreshTable();
        }
    }
}
