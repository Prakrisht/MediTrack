package com.meditrack.view;

import com.meditrack.controller.CategoryController;
import com.meditrack.controller.MedicineController;
import com.meditrack.controller.UserController;
import com.meditrack.model.Medicine;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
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
    private final JLabel totalLabel = new JLabel();
    private final JPanel totalsPanel = new JPanel(new GridLayout(1, 4, 12, 0));

    // search and sort controls (they start working in Milestone 2)
    private final JComboBox<String> searchBox = new JComboBox<>(
            new String[]{"Name", "Description", "Expiry Date"});
    private final JTextField searchField = new JTextField(13);
    private final JButton searchButton = Theme.createButton("Search");
    private final JComboBox<String> sortBox = new JComboBox<>(
            new String[]{"Price", "Quantity", "Expiry Date"});
    private final JComboBox<String> orderBox = new JComboBox<>(
            new String[]{"Ascending", "Descending"});
    private final JButton sortButton = Theme.createButton("Sort");

    private final JButton addButton = Theme.createMainButton("Add Medicine");
    private final JButton editButton = Theme.createButton("Edit");
    private final JButton deleteButton = Theme.createButton("Delete");
    private final JButton undoButton = Theme.createButton("Undo Delete");

    public MedicineListView(MedicineController controller, CategoryController categoryController) {
        this.controller = controller;
        this.categoryController = categoryController;

        String[] columns = {"ID", "Medicine Name", "Category", "Qty", "Price (Rs.)",
            "Expiry Date", "Status"};
        tableModel = new DefaultTableModel(columns, 0);
        table = new JTable(tableModel);
        JScrollPane scrollPane = Theme.createTablePane(table);
        Theme.useColoredStatus(table, 38);             // 38 pixels high
        setColumnWidths();

        JPanel tablePanel = new RoundedPanel(new BorderLayout(0, 12), Theme.WHITE);
        tablePanel.add(createSearchSortPanel(), BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        // the right side of the window: heading, then the table
        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBorder(BorderFactory.createEmptyBorder(18, 22, 16, 22));
        content.add(createTopPanel(), BorderLayout.NORTH);
        content.add(tablePanel, BorderLayout.CENTER);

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

    /** Gives the longer columns more space. */
    private void setColumnWidths() {
        table.getColumn("ID").setPreferredWidth(50);
        table.getColumn("Medicine Name").setPreferredWidth(200);
        table.getColumn("Category").setPreferredWidth(90);
        table.getColumn("Qty").setPreferredWidth(50);
        table.getColumn("Expiry Date").setPreferredWidth(100);
        table.getColumn("Status").setPreferredWidth(180);
    }

    /** Creates the heading and buttons, with the four totals under them. */
    private JPanel createTopPanel() {
        JPanel heading = new JPanel(new BorderLayout());
        heading.add(Theme.createHeading("Medicine Inventory", totalLabel), BorderLayout.WEST);
        if (UserController.isAdmin()) {                // staff can only view
            heading.add(Theme.createButtonRow(undoButton, deleteButton, editButton, addButton),
                    BorderLayout.EAST);
        }

        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.add(heading, BorderLayout.NORTH);
        panel.add(totalsPanel, BorderLayout.CENTER);
        return panel;
    }

    /** Creates the search controls on the left and the sort controls on the right. */
    private JPanel createSearchSortPanel() {
        Theme.styleDropdown(searchBox);
        Theme.styleField(searchField);
        Theme.styleDropdown(sortBox);
        Theme.styleDropdown(orderBox);

        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        search.setOpaque(false);
        search.add(new JLabel("Search by"));
        search.add(searchBox);
        search.add(searchField);
        search.add(searchButton);

        JPanel sort = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        sort.setOpaque(false);
        sort.add(new JLabel("Sort by"));
        sort.add(sortBox);
        sort.add(orderBox);
        sort.add(sortButton);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);                        // shows the white behind it
        panel.add(search, BorderLayout.WEST);
        panel.add(sort, BorderLayout.EAST);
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
        totalLabel.setText(tableModel.getRowCount() + " medicines");
        refreshTotals();
    }

    /** Counts the medicines again and shows the four totals. */
    private void refreshTotals() {
        int inStock = 0;
        int expired = 0;
        for (Medicine m : controller.getAllMedicines()) {
            if (m.isExpired()) {
                expired++;
            } else if (controller.getStatus(m).equals("In Stock")) {
                inStock++;
            }
        }
        String low = String.valueOf(controller.countLowStock());
        String expiring = String.valueOf(controller.countExpiringSoon());

        totalsPanel.removeAll();
        totalsPanel.add(Theme.createTotal("In stock", String.valueOf(inStock), Theme.LIGHT_GREEN));
        totalsPanel.add(Theme.createTotal("Low stock", low, Theme.LIGHT_YELLOW));
        totalsPanel.add(Theme.createTotal("Expiring soon", expiring, Theme.LIGHT_PURPLE));
        totalsPanel.add(Theme.createTotal("Expired", String.valueOf(expired), Theme.LIGHT_RED));
        totalsPanel.revalidate();                      // tells Swing to show the new ones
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
