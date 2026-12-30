package com.meditrack.view;

import com.meditrack.controller.CategoryController;
import com.meditrack.controller.MedicineController;
import com.meditrack.controller.UserController;
import com.meditrack.model.Category;
import com.meditrack.model.Medicine;
import com.meditrack.util.Validator;
import java.awt.BorderLayout;
import java.awt.Color;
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
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/** Shows the categories on the left and the details of the selected one on the right. */
public class CategoryView extends JFrame {

    private final MedicineController controller;
    private final CategoryController categoryController;

    // two tables with one column each
    private final DefaultTableModel categoryModel =
            new DefaultTableModel(new String[]{"Categories"}, 0);
    private final DefaultTableModel medicineModel =
            new DefaultTableModel(new String[]{"Medicines in This Category"}, 0);
    private final JTable categoryTable = new JTable(categoryModel);
    private final JTable medicineTable = new JTable(medicineModel);

    private final JLabel totalsLabel = new JLabel();
    private final JTextField idField = createField();
    private final JTextField nameField = createField();
    private final JTextField countField = createField();

    private final JButton addButton = createButton("Add Category", "plus", Theme.BLUE, Color.WHITE);
    private final JButton renameButton =
            createButton("Rename", "pencil", Theme.HEADER_GREY, Theme.DARK_BLUE);
    private final JButton deleteButton =
            createButton("Delete", "trash", Theme.HEADER_GREY, Theme.DARK_BLUE);
    private final JButton viewButton =
            createButton("View Medicines", "list", Theme.HEADER_GREY, Theme.DARK_BLUE);

    public CategoryView(MedicineController controller, CategoryController categoryController) {
        this.controller = controller;
        this.categoryController = categoryController;

        styleTable(categoryTable);
        styleTable(medicineTable);
        medicineTable.setRowSelectionAllowed(false);   // this list is only for reading

        JScrollPane categoryPane = new JScrollPane(categoryTable);
        categoryPane.getViewport().setBackground(Color.WHITE);
        categoryPane.setPreferredSize(new Dimension(320, 0));   // 320 pixels wide

        JPanel middle = new JPanel(new BorderLayout(18, 0));
        middle.setBackground(Theme.BACKGROUND);
        middle.add(categoryPane, BorderLayout.WEST);
        middle.add(createDetailsPanel(), BorderLayout.CENTER);

        // the right side of the window: heading, the two halves and the buttons
        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBackground(Theme.BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        content.add(createTopPanel(), BorderLayout.NORTH);
        content.add(middle, BorderLayout.CENTER);
        content.add(createButtonPanel(), BorderLayout.SOUTH);

        add(new SideMenu("Categories", this, controller, categoryController), BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        setTitle("MediTrack - Categories");
        setSize(Theme.WINDOW_WIDTH, Theme.WINDOW_HEIGHT);
        setLocationRelativeTo(null);                   // centre of the screen
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // clicking a category shows its details
        categoryTable.getSelectionModel().addListSelectionListener(e -> showDetails());
        addButton.addActionListener(e -> addCategory());
        renameButton.addActionListener(e -> renameSelected());
        deleteButton.addActionListener(e -> deleteSelected());
        viewButton.addActionListener(e -> openInventory());
        refreshList(0);
    }

    /** Creates a text box that shows a detail but can't be typed in. */
    private JTextField createField() {
        JTextField field = new JTextField();
        field.setEditable(false);
        field.setBackground(Theme.BACKGROUND);
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(0, 10, 0, 10)));   // space around the text
        return field;
    }

    /** Creates a button with an icon. */
    private JButton createButton(String text, String icon, Color color, Color textColor) {
        JButton button = Theme.createButton(text, color);
        button.setForeground(textColor);
        button.setIcon(new ScreenIcon(icon, textColor, 18));
        button.setIconTextGap(10);
        return button;
    }

    /** Sets the fonts, colours and sizes of a table. */
    private void styleTable(JTable table) {
        table.setDefaultEditor(Object.class, null);    // cells are read-only
        table.setDefaultRenderer(Object.class, new CellRenderer());
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(Theme.WELCOME_BLUE);
        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        table.setRowHeight(36);
        table.setGridColor(Theme.LINE_GREY);

        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 14));
        table.getTableHeader().setBackground(Theme.HEADER_GREY);
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));
    }

    /** Creates the heading, with the totals under it. */
    private JPanel createTopPanel() {
        JLabel title = new JLabel("Categories Management");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(Theme.DARK_BLUE);
        totalsLabel.setFont(new Font("SansSerif", Font.PLAIN, 15));

        JPanel panel = new JPanel(new GridLayout(2, 1, 0, 4));
        panel.setBackground(Theme.BACKGROUND);
        panel.add(title);
        panel.add(totalsLabel);
        return panel;
    }

    /** Creates the right half: the three details, with the medicines under them. */
    private JPanel createDetailsPanel() {
        JLabel heading = new JLabel("Category Details");
        heading.setFont(new Font("SansSerif", Font.BOLD, 18));
        heading.setForeground(Theme.DARK_BLUE);

        JPanel fields = new JPanel(new GridLayout(3, 2, 10, 10));   // 3 rows, 2 columns
        fields.setOpaque(false);
        fields.setPreferredSize(new Dimension(0, 116));
        addDetail(fields, "ID:", idField);
        addDetail(fields, "Name:", nameField);
        addDetail(fields, "Number of medicine records:", countField);

        JPanel top = new JPanel(new BorderLayout(0, 14));
        top.setOpaque(false);
        top.add(heading, BorderLayout.NORTH);
        top.add(fields, BorderLayout.CENTER);

        JScrollPane medicinePane = new JScrollPane(medicineTable);
        medicinePane.getViewport().setBackground(Color.WHITE);

        JPanel panel = new RoundedPanel(new BorderLayout(0, 18));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 20, 20, 20));
        panel.add(top, BorderLayout.NORTH);
        panel.add(medicinePane, BorderLayout.CENTER);
        return panel;
    }

    /** Adds one label and its text box. */
    private void addDetail(JPanel panel, String text, JTextField field) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.PLAIN, 15));
        panel.add(label);
        panel.add(field);
    }

    /** Creates the row of buttons at the bottom. */
    private JPanel createButtonPanel() {
        JPanel buttons = new JPanel(new GridLayout(1, 4, 12, 0));   // 1 row, 4 equal columns
        buttons.setBackground(Theme.BACKGROUND);
        if (UserController.isAdmin()) {                // staff can only view
            buttons.add(addButton);
            buttons.add(renameButton);
            buttons.add(deleteButton);
        }
        buttons.add(viewButton);

        // keeps the buttons on the right instead of stretching them
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Theme.BACKGROUND);
        panel.add(buttons, BorderLayout.EAST);
        return panel;
    }

    /** Fills the list and the totals again, then selects this row. */
    private void refreshList(int row) {
        categoryModel.setRowCount(0);
        for (Category c : categoryController.getAllCategories()) {
            categoryModel.addRow(new Object[]{c.getId() + " - " + c.getName()});
        }
        totalsLabel.setText("Total Categories: " + categoryModel.getRowCount()
                + "    |    Medicine Records: " + controller.getAllMedicines().size());
        if (row < categoryModel.getRowCount()) {       // false if the list is empty
            categoryTable.setRowSelectionInterval(row, row);
        }
    }

    /** Returns the selected category, or null if nothing is selected. */
    private Category getSelected() {
        int row = categoryTable.getSelectedRow();
        if (row == -1) {
            return null;
        }
        return categoryController.getAllCategories().get(row);   // the rows are in the same order
    }

    /** Shows the details and medicines of the selected category. */
    private void showDetails() {
        medicineModel.setRowCount(0);
        idField.setText("");
        nameField.setText("");
        countField.setText("");

        Category category = getSelected();
        if (category == null) {
            return;
        }
        idField.setText(category.getId());
        nameField.setText(category.getName());
        countField.setText(String.valueOf(controller.countByCategory(category.getName())));
        for (Medicine m : controller.getAllMedicines()) {
            if (m.getCategory().equalsIgnoreCase(category.getName())) {
                medicineModel.addRow(new Object[]{m.getName()});
            }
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
            refreshList(categoryModel.getRowCount());  // the new one is at the end
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    /** Asks for a new name, then renames the category and updates its medicines. */
    private void renameSelected() {
        Category category = getSelected();
        if (category == null) {
            JOptionPane.showMessageDialog(this, "Please select a category first");
            return;
        }
        String oldName = category.getName();
        String text = JOptionPane.showInputDialog(this, "New name:", oldName);
        if (text == null) {                            // the user pressed Cancel
            return;
        }
        try {
            String newName = Validator.requireText(text, "Category name");
            if (categoryController.renameCategory(category.getId(), newName)) {
                controller.renameCategoryInMedicines(oldName, newName);
                refreshList(categoryTable.getSelectedRow());
            } else {
                JOptionPane.showMessageDialog(this, "This category already exists");
            }
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    /** Deletes the selected category, unless medicines still use it. */
    private void deleteSelected() {
        Category category = getSelected();
        if (category == null) {
            JOptionPane.showMessageDialog(this, "Please select a category first");
            return;
        }
        if (controller.countByCategory(category.getName()) > 0) {
            JOptionPane.showMessageDialog(this, "This category still has medicines");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Delete " + category.getName() + "?",
                "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            categoryController.deleteCategory(category.getId());
            refreshList(0);
        }
    }

    /** Opens the Inventory screen and closes this one. */
    private void openInventory() {
        new MedicineListView(controller, categoryController).setVisible(true);
        dispose();
    }
}
