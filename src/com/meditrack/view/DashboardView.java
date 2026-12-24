package com.meditrack.view;

import com.meditrack.controller.CategoryController;
import com.meditrack.controller.MedicineController;
import com.meditrack.model.Medicine;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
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

        // 2 rows and 2 columns: charts on top, tables below
        JPanel boxes = new JPanel(new GridLayout(2, 2, 14, 14));
        boxes.setBackground(Theme.BACKGROUND);
        boxes.add(createBox("Stock added each week (Rs.)", createWeekChart()));
        boxes.add(createBox("Stock added each month (Rs.)", createMonthChart()));
        boxes.add(createBox("Needs attention", createScrollPane(attentionTable)));
        boxes.add(createBox("Recently added", createScrollPane(recentTable)));

        JPanel middle = new JPanel(new BorderLayout(0, 14));
        middle.setBackground(Theme.BACKGROUND);
        middle.add(createCardPanel(), BorderLayout.NORTH);
        middle.add(boxes, BorderLayout.CENTER);

        // the right side of the window: heading, cards and boxes
        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBackground(Theme.BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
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
        JLabel title = new JLabel("Dashboard");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));

        JButton addButton = Theme.createButton("Add Medicine", Theme.BLUE);
        JButton editButton = Theme.createButton("Edit", Theme.BLUE);
        JButton deleteButton = Theme.createButton("Delete", Theme.BLUE);
        addButton.addActionListener(e -> openForm(null));
        editButton.addActionListener(e -> editSelected());
        deleteButton.addActionListener(e -> deleteSelected());

        JPanel buttons = new JPanel(new GridLayout(1, 3, 10, 0));
        buttons.setBackground(Theme.BACKGROUND);
        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(deleteButton);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Theme.BACKGROUND);
        panel.add(title, BorderLayout.WEST);
        panel.add(buttons, BorderLayout.EAST);
        return panel;
    }

    /** Creates the four cards. */
    private JPanel createCardPanel() {
        JPanel cards = new JPanel(new GridLayout(1, 4, 14, 0));
        cards.setBackground(Theme.BACKGROUND);
        cards.add(Theme.createCard("cross", "Total medicines",
                String.valueOf(controller.getAllMedicines().size())));
        cards.add(Theme.createCard("low", "Low stock",
                String.valueOf(controller.countLowStock())));
        cards.add(Theme.createCard("clock", "Expiring soon",
                String.valueOf(controller.countExpiringSoon())));
        cards.add(Theme.createCard("money", "Total stock value",
                String.format("Rs. %.2f", controller.getTotalStockValue())));
        return cards;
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
        JTable table = createTable(model);
        table.getColumn("ID").setPreferredWidth(45);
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
        JTable table = createTable(model);
        table.getColumn("ID").setPreferredWidth(50);
        table.getColumn("Medicine Name").setPreferredWidth(170);
        table.getColumn("Qty").setPreferredWidth(50);
        table.getColumn("Date Added").setPreferredWidth(105);
        return table;
    }

    /** Creates a table with the fonts and colours both tables use. */
    private JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setDefaultEditor(Object.class, null);    // cells are read-only
        table.setDefaultRenderer(Object.class, new CellRenderer());
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setRowHeight(28);
        table.setShowVerticalLines(false);
        table.setGridColor(Theme.LINE_GREY);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        table.getTableHeader().setBackground(Theme.HEADER_GREY);
        table.getTableHeader().setPreferredSize(new Dimension(0, 28));
        return table;
    }

    /** Puts a table in a white scroll pane without a border. */
    private JScrollPane createScrollPane(JTable table) {
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);
        return scrollPane;
    }

    /** Creates a rounded box with a heading and something under it. */
    private JPanel createBox(String heading, JComponent inside) {
        JLabel label = new JLabel(heading);
        label.setFont(new Font("SansSerif", Font.BOLD, 15));

        JPanel box = new RoundedPanel(new BorderLayout(0, 8));
        box.add(label, BorderLayout.NORTH);
        box.add(inside, BorderLayout.CENTER);
        return box;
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
