package com.meditrack.view;

import com.meditrack.controller.CategoryController;
import com.meditrack.controller.MedicineController;
import com.meditrack.controller.UserController;
import com.meditrack.model.Category;
import com.meditrack.model.Medicine;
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

/** Shows the categories on the left and the details of the selected one on the right. */
public class CategoryView extends JFrame {

    private final MedicineController controller;
    private final CategoryController categoryController;

    private final DefaultTableModel categoryModel =
            new DefaultTableModel(new String[]{"ID", "Category", "Medicines"}, 0);
    private final DefaultTableModel medicineModel =
            new DefaultTableModel(new String[]{"Medicine Name", "Qty", "Expiry Date", "Status"}, 0);
    private final JTable categoryTable = new JTable(categoryModel);
    private final JTable medicineTable = new JTable(medicineModel);

    private final JLabel totalsLabel = new JLabel();
    private final JLabel nameLabel = Theme.createLabel(" ", Font.BOLD, 20, Theme.TEXT);

    private final JPanel totalsPanel = new JPanel(new GridLayout(1, 3, 10, 0));

    private final JButton addButton = Theme.createMainButton("Add Category");
    private final JButton renameButton = Theme.createButton("Rename");
    private final JButton deleteButton = Theme.createButton("Delete");
    private final JButton viewButton = Theme.createButton("View Medicines");

    public CategoryView(MedicineController controller, CategoryController categoryController) {
        this.controller = controller;
        this.categoryController = categoryController;

        JScrollPane categoryPane = Theme.createTablePane(categoryTable);
        categoryTable.setRowHeight(42);
        categoryTable.setSelectionBackground(Theme.BLACK);   // black, like the menu
        categoryTable.setSelectionForeground(Theme.WHITE);
        categoryTable.getColumn("ID").setPreferredWidth(60);
        categoryTable.getColumn("Category").setPreferredWidth(130);
        categoryTable.getColumn("Medicines").setPreferredWidth(100);

        JPanel listPanel = new RoundedPanel(new BorderLayout(), Theme.WHITE);
        listPanel.setPreferredSize(new Dimension(300, 0));   // 300 pixels wide
        listPanel.add(categoryPane, BorderLayout.CENTER);

        JPanel middle = new JPanel(new BorderLayout(12, 0));
        middle.add(listPanel, BorderLayout.WEST);
        middle.add(createDetailsPanel(), BorderLayout.CENTER);

        // the right side of the window: heading, then the two halves
        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBorder(BorderFactory.createEmptyBorder(18, 22, 16, 22));
        content.add(createTopPanel(), BorderLayout.NORTH);
        content.add(middle, BorderLayout.CENTER);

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

    /** Creates the heading, with buttons on the right. */
    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(Theme.createHeading("Categories", totalsLabel), BorderLayout.WEST);
        if (UserController.isAdmin()) {                // staff can only view
            panel.add(Theme.createButtonRow(viewButton, addButton), BorderLayout.EAST);
        } else {
            panel.add(Theme.createButtonRow(viewButton), BorderLayout.EAST);
        }
        return panel;
    }

    /** Creates the right half: the category's name and totals, with its medicines under it. */
    private JPanel createDetailsPanel() {
        medicineTable.setRowSelectionAllowed(false);   // this list is only for reading
        JScrollPane medicinePane = Theme.createTablePane(medicineTable);
        Theme.useColoredStatus(medicineTable, 36);     // 36 pixels high
        medicineTable.getColumn("Medicine Name").setPreferredWidth(170);
        medicineTable.getColumn("Qty").setPreferredWidth(50);
        medicineTable.getColumn("Expiry Date").setPreferredWidth(100);
        medicineTable.getColumn("Status").setPreferredWidth(215);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);                          // shows the white behind it
        top.add(nameLabel, BorderLayout.WEST);
        if (UserController.isAdmin()) {
            top.add(Theme.createButtonRow(renameButton, deleteButton), BorderLayout.EAST);
        }

        totalsPanel.setOpaque(false);
        JPanel head = new JPanel(new BorderLayout(0, 10));
        head.setOpaque(false);
        head.add(top, BorderLayout.NORTH);
        head.add(totalsPanel, BorderLayout.CENTER);

        JPanel panel = new RoundedPanel(new BorderLayout(0, 10), Theme.WHITE);
        panel.add(head, BorderLayout.NORTH);
        panel.add(medicinePane, BorderLayout.CENTER);
        return panel;
    }

    /** Fills the list and the totals again, then selects this row. */
    private void refreshList(int row) {
        categoryModel.setRowCount(0);
        for (Category c : categoryController.getAllCategories()) {
            categoryModel.addRow(new Object[]{c.getId(), c.getName(),
                    controller.countByCategory(c.getName())});
        }
        totalsLabel.setText(categoryModel.getRowCount() + " categories, "
                + controller.getAllMedicines().size() + " medicines");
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
        nameLabel.setText(" ");                        // empty, but keeps its height

        Category category = getSelected();
        if (category == null) {
            return;
        }
        nameLabel.setText(category.getName());
        int units = 0;
        double value = 0;
        for (Medicine m : controller.getAllMedicines()) {
            if (m.getCategory().equalsIgnoreCase(category.getName())) {
                medicineModel.addRow(new Object[]{m.getName(), m.getQuantity(),
                        m.getExpiryDate(), controller.getStatus(m)});
                units = units + m.getQuantity();
                value = value + m.getStockValue();
            }
        }
        String medicines = String.valueOf(medicineModel.getRowCount());
        totalsPanel.removeAll();
        totalsPanel.add(Theme.createTotal("Medicines", medicines, Theme.LIGHT_GREEN));
        totalsPanel.add(Theme.createTotal("Units in stock", String.format("%,d", units),
                Theme.LIGHT_BLUE));
        totalsPanel.add(Theme.createTotal("Stock value", String.format("Rs. %,.2f", value),
                Theme.LIGHT_YELLOW));
        totalsPanel.revalidate();                      // tells Swing to show the new ones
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
