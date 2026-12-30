package com.meditrack.view;

import com.meditrack.controller.CategoryController;
import com.meditrack.controller.MedicineController;
import com.meditrack.model.Medicine;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/** The admin dashboard: totals, charts, warnings and recent medicines. */
public class DashboardView extends JFrame {

    private final MedicineController controller;
    private final CategoryController categoryController;
    private final JTable attentionTable;
    private final JTable recentTable;

    public DashboardView(MedicineController controller, CategoryController categoryController) {
        this.controller = controller;
        this.categoryController = categoryController;
        attentionTable = createAttentionTable();
        recentTable = createRecentTable();

        // only one of the two tables can have a selected row
        attentionTable.getSelectionModel().addListSelectionListener(e -> {
            if (attentionTable.getSelectedRow() != -1) {
                recentTable.clearSelection();
            }
        });
        recentTable.getSelectionModel().addListSelectionListener(e -> {
            if (recentTable.getSelectedRow() != -1) {
                attentionTable.clearSelection();
            }
        });

        // two charts next to each other
        JPanel charts = new JPanel(new GridLayout(1, 2, 12, 0));
        charts.add(Theme.createSection("Stock added each week (Rs.)", createWeekChart()));
        charts.add(Theme.createSection("Stock added each month (Rs.)", createMonthChart()));

        // two tables under the charts
        JPanel tables = new JPanel(new GridLayout(1, 2, 12, 0));
        tables.setPreferredSize(new Dimension(0, 266));   // room for six rows
        tables.add(Theme.createSection("Needs attention", Theme.createTablePane(attentionTable)));
        tables.add(Theme.createSection("Recently added", Theme.createTablePane(recentTable)));

        JPanel middle = new JPanel(new BorderLayout(0, 12));
        middle.add(createTotalsPanel(), BorderLayout.NORTH);
        middle.add(charts, BorderLayout.CENTER);     // takes the space that is left
        middle.add(tables, BorderLayout.SOUTH);

        // the right side of the window: heading, totals and sections
        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBorder(BorderFactory.createEmptyBorder(18, 22, 16, 22));
        content.add(createTopPanel(), BorderLayout.NORTH);
        content.add(middle, BorderLayout.CENTER);

        add(new SideMenu("Dashboard", this, controller, categoryController), BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        setTitle("MediTrack - Dashboard");
        setSize(Theme.WINDOW_WIDTH, Theme.WINDOW_HEIGHT);
        setLocationRelativeTo(null);                   // centre of the screen
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    /** Creates the heading, with the three buttons on the right. */
    private JPanel createTopPanel() {
        JButton addButton = Theme.createMainButton("Add Medicine");
        JButton editButton = Theme.createButton("Edit");
        JButton deleteButton = Theme.createButton("Delete");
        addButton.addActionListener(e -> openForm(null));
        editButton.addActionListener(e -> editSelected());
        deleteButton.addActionListener(e -> deleteSelected());

        JLabel date = new JLabel(LocalDate.now().format(DateTimeFormatter.ofPattern("d MMMM yyyy")));
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(Theme.createHeading("Dashboard", date), BorderLayout.WEST);
        panel.add(Theme.createButtonRow(deleteButton, editButton, addButton), BorderLayout.EAST);
        return panel;
    }

    /** Creates the four totals. */
    private JPanel createTotalsPanel() {
        String value = String.format("Rs. %,.2f", controller.getTotalStockValue());
        int medicines = controller.getAllMedicines().size();
        int low = controller.countLowStock();
        int expiring = controller.countExpiringSoon();

        JPanel totals = new JPanel(new GridLayout(1, 4, 12, 0));
        totals.add(Theme.createTotal("Stock value", value, Theme.LIGHT_BLUE));
        totals.add(Theme.createTotal("Medicines", String.valueOf(medicines), Theme.LIGHT_GREEN));
        totals.add(Theme.createTotal("Low stock", String.valueOf(low), Theme.LIGHT_YELLOW));
        totals.add(Theme.createTotal("Expiring soon", String.valueOf(expiring), Theme.LIGHT_PURPLE));
        return totals;
    }

    /** Creates the chart for the last 5 weeks. The last bar ends today. */
    private BarChart createWeekChart() {
        String[] labels = {"4 weeks ago", "3 weeks ago", "2 weeks ago", "Last week", "This week"};
        double[] values = new double[5];
        for (int i = 0; i < 5; i++) {
            LocalDate end = LocalDate.now().minusWeeks(4 - i);
            LocalDate start = end.minusDays(6);        // 7 days, counting both ends
            values[i] = controller.getValueAddedBetween(start, end);
        }
        return new BarChart(labels, values);
    }

    /** Creates the chart for the last 6 months. The last bar is this month. */
    private BarChart createMonthChart() {
        String[] labels = new String[6];
        double[] values = new double[6];
        for (int i = 0; i < 6; i++) {
            LocalDate start = LocalDate.now().withDayOfMonth(1).minusMonths(5 - i);
            LocalDate end = start.plusMonths(1).minusDays(1);
            labels[i] = start.format(DateTimeFormatter.ofPattern("MMM"));   // such as Dec
            values[i] = controller.getValueAddedBetween(start, end);
        }
        return new BarChart(labels, values);
    }

    /** Creates the table of low, expiring and expired medicines. */
    private JTable createAttentionTable() {
        String[] columns = {"ID", "Medicine Name", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        for (Medicine m : controller.getNeedsAttention()) {
            model.addRow(new Object[]{m.getId(), m.getName(), controller.getStatus(m)});
        }
        JTable table = new JTable(model);
        table.getColumn("ID").setPreferredWidth(50);
        table.getColumn("Medicine Name").setPreferredWidth(150);
        table.getColumn("Status").setPreferredWidth(190);
        return table;
    }

    /** Creates the table of the last five medicines, newest first. */
    private JTable createRecentTable() {
        String[] columns = {"ID", "Medicine Name", "Qty", "Date Added"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        for (Medicine m : controller.getRecentlyAdded()) {
            model.insertRow(0, new Object[]{m.getId(), m.getName(),
                    m.getQuantity(), m.getDateAdded()});   // row 0 is the top
        }
        JTable table = new JTable(model);
        table.getColumn("ID").setPreferredWidth(50);
        table.getColumn("Medicine Name").setPreferredWidth(170);
        table.getColumn("Qty").setPreferredWidth(50);
        table.getColumn("Date Added").setPreferredWidth(105);
        return table;
    }

    /** Returns the selected medicine, or null after showing a message. */
    private Medicine getSelectedMedicine() {
        JTable table = recentTable;
        if (attentionTable.getSelectedRow() != -1) {
            table = attentionTable;
        }
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a medicine first");
            return null;
        }
        String id = (String) table.getValueAt(row, 0);
        return controller.findById(id);
    }

    /** Opens the form filled in with the selected medicine. */
    private void editSelected() {
        Medicine medicine = getSelectedMedicine();
        if (medicine != null) {
            openForm(medicine);
        }
    }

    /** Opens the form. The medicine is null when adding a new one. */
    private void openForm(Medicine medicine) {
        MedicineFormView form = new MedicineFormView(this, controller, categoryController, medicine);
        form.setVisible(true);
        reopen();
    }

    /** Deletes the selected medicine after asking the user to confirm. */
    private void deleteSelected() {
        Medicine medicine = getSelectedMedicine();
        if (medicine == null) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Delete " + medicine.getName() + "?",
                "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            controller.deleteMedicine(medicine.getId());
            reopen();
        }
    }

    /** Opens a new dashboard, so every number and chart is up to date. */
    private void reopen() {
        new DashboardView(controller, categoryController).setVisible(true);
        dispose();
    }
}
