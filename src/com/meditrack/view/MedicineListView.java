package com.meditrack.view;

import com.meditrack.controller.CategoryController;
import com.meditrack.controller.MedicineController;
import com.meditrack.controller.UserController;
import com.meditrack.model.Medicine;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** Shows all medicines in a table. */
public class MedicineListView extends JFrame {

    private final MedicineController controller;
    private final CategoryController categoryController;
    private final DefaultTableModel tableModel;
    private final JTable table;

    // search and sort controls (they start working in Milestone 2)
    private final JComboBox<String> searchBox = new JComboBox<>(
            new String[]{"Name", "Description", "Expiry Date"});
    private final JTextField searchField = new JTextField(16);
    private final JButton searchButton = Theme.createButton("Search", Theme.DARK_BLUE);
    private final JComboBox<String> sortBox = new JComboBox<>(
            new String[]{"Price", "Quantity", "Expiry Date"});
    private final JComboBox<String> orderBox = new JComboBox<>(
            new String[]{"Ascending", "Descending"});
    private final JButton sortButton = Theme.createButton("Sort", Theme.DARK_BLUE);

    private final JButton addButton = Theme.createButton("Add Medicine", Theme.BLUE);
    private final JButton editButton = Theme.createButton("Edit", Theme.BLUE);
    private final JButton deleteButton = Theme.createButton("Delete", Theme.BLUE);
    private final JButton undoButton = Theme.createButton("Undo Delete", Theme.BLUE);

    public MedicineListView(MedicineController controller, CategoryController categoryController) {
        this.controller = controller;
        this.categoryController = categoryController;

        String[] columns = {"ID", "Medicine Name", "Category", "Qty", "Price (Rs.)",
            "Expiry Date", "Status"};
        tableModel = new DefaultTableModel(columns, 0);
        table = new JTable(tableModel);
        styleTable();

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(Theme.BACKGROUND);

        // the right side of the window: heading, table and buttons
        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBackground(Theme.BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        content.add(createTopPanel(), BorderLayout.NORTH);
        content.add(scrollPane, BorderLayout.CENTER);
        if (UserController.isAdmin()) {                // staff can only view
            content.add(createButtonPanel(), BorderLayout.SOUTH);
        }

        add(new SideMenu("Inventory", this, controller, categoryController), BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        setTitle("MediTrack - Medicine Inventory");
        setSize(Theme.WINDOW_WIDTH, Theme.WINDOW_HEIGHT);
        setLocationRelativeTo(null);                   // centre of the screen
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        addButton.addActionListener(e -> openAddForm());
        editButton.addActionListener(e -> openEditForm());
        deleteButton.addActionListener(e -> deleteSelected());
        undoButton.addActionListener(e -> undoDelete());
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

        table.getColumn("Medicine Name").setPreferredWidth(160);
        table.getColumn("Qty").setPreferredWidth(50);
        table.getColumn("Expiry Date").setPreferredWidth(105);
        table.getColumn("Status").setPreferredWidth(190);
    }

    /** Creates the heading, with the search and sort panel under it. */
    private JPanel createTopPanel() {
        JLabel title = new JLabel("Medicine Inventory");
        title.setFont(new Font("SansSerif", Font.BOLD, 21));

        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Theme.BACKGROUND);
        panel.add(title, BorderLayout.NORTH);
        panel.add(createSearchSortPanel(), BorderLayout.CENTER);
        return panel;
    }

    /** Creates the search controls on the left and the sort controls on the right. */
    private JPanel createSearchSortPanel() {
        JPanel search = new JPanel();
        search.setBackground(Theme.BACKGROUND);
        search.add(new JLabel("Search by"));
        search.add(searchBox);
        search.add(searchField);
        search.add(searchButton);

        JPanel sort = new JPanel();
        sort.setBackground(Theme.BACKGROUND);
        sort.add(new JLabel("Sort by"));
        sort.add(sortBox);
        sort.add(orderBox);
        sort.add(sortButton);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Theme.BACKGROUND);
        panel.add(search, BorderLayout.WEST);
        panel.add(sort, BorderLayout.EAST);
        return panel;
    }

    /** Creates the row of buttons under the table. */
    private JPanel createButtonPanel() {
        JPanel buttons = new JPanel(new GridLayout(1, 4, 12, 0));   // 1 row, 4 equal columns
        buttons.setBackground(Theme.BACKGROUND);
        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(deleteButton);
        buttons.add(undoButton);

        // keeps the buttons on the left instead of stretching them
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Theme.BACKGROUND);
        panel.add(buttons, BorderLayout.WEST);
        return panel;
    }

    /** Clears the table and fills it again from the controller. */
    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Medicine m : controller.getAllMedicines()) {
            String price = String.format("%.2f", m.getPrice());     // 5.0 becomes 5.00
            tableModel.addRow(new Object[]{m.getId(), m.getName(), m.getCategory(),
                    m.getQuantity(), price, m.getExpiryDate(), controller.getStatus(m)});
        }
    }

    /** Opens the Add form, then refreshes the table when it closes. */
    private void openAddForm() {
        MedicineFormView form = new MedicineFormView(this, controller, categoryController, null);
        form.setVisible(true);
        refreshTable();
    }

    /** Opens the form filled in with the selected medicine. */
    private void openEditForm() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a medicine first");
            return;
        }
        String id = (String) tableModel.getValueAt(row, 0);
        Medicine medicine = controller.findById(id);
        MedicineFormView form = new MedicineFormView(this, controller, categoryController, medicine);
        form.setVisible(true);
        refreshTable();
    }

    /** Deletes the selected medicine after asking the user to confirm. */
    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a medicine first");
            return;
        }
        String id = (String) tableModel.getValueAt(row, 0);
        int answer = JOptionPane.showConfirmDialog(this, "Delete " + id + "?",
                "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            controller.deleteMedicine(id);
            refreshTable();
        }
    }

    /** Brings back the last deleted medicine. */
    private void undoDelete() {
        try {
            if (controller.undoDelete(categoryController)) {
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this, "Nothing to undo");
            }
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
}
