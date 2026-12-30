package com.meditrack.view;

import com.meditrack.controller.CategoryController;
import com.meditrack.controller.MedicineController;
import com.meditrack.controller.UserController;
import com.meditrack.model.Category;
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
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

/** The first screen: shortcuts, what to check today, and what is new. */
public class HomeView extends JFrame {

    private final MedicineController controller;
    private final CategoryController categoryController;

    public HomeView(MedicineController controller, CategoryController categoryController) {
        this.controller = controller;
        this.categoryController = categoryController;

        JTable checkTable = createCheckTable();
        JPanel checkPanel = Theme.createSection("Check these medicines",
                Theme.createTablePane(checkTable));
        Theme.useColoredStatus(checkTable, 31);        // 31 pixels high
        checkPanel.setPreferredSize(new Dimension(0, 268));   // room for six rows

        JPanel recentPanel = Theme.createSection("Recently added",
                Theme.createTablePane(createRecentTable()));
        recentPanel.setPreferredSize(new Dimension(0, 268));

        // the wide column on the left
        JPanel left = new JPanel(new BorderLayout(0, 12));
        left.add(checkPanel, BorderLayout.NORTH);
        left.add(Theme.createSection("Medicines expiring in the next 12 months",
                createExpiryChart()), BorderLayout.CENTER);

        // the narrow column on the right
        JPanel right = new JPanel(new BorderLayout(0, 12));
        right.setPreferredSize(new Dimension(310, 0)); // 310 pixels wide
        right.add(recentPanel, BorderLayout.NORTH);
        right.add(Theme.createSection("Medicines in each category", createCategoryBars()),
                BorderLayout.CENTER);

        JPanel top = new JPanel(new BorderLayout(0, 14));
        top.add(createGreeting(), BorderLayout.NORTH);
        top.add(createShortcutPanel(), BorderLayout.CENTER);

        // the right side of the window
        JPanel content = new JPanel(new BorderLayout(12, 12));
        content.setBorder(BorderFactory.createEmptyBorder(18, 22, 16, 22));
        content.add(top, BorderLayout.NORTH);
        content.add(left, BorderLayout.CENTER);
        content.add(right, BorderLayout.EAST);

        add(new SideMenu("Home", this, controller, categoryController), BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        setTitle("MediTrack - Home");
        setSize(Theme.WINDOW_WIDTH, Theme.WINDOW_HEIGHT);
        setLocationRelativeTo(null);                   // centre of the screen
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    /** Creates the greeting, with today's date under it. */
    private JPanel createGreeting() {
        String name = UserController.getCurrentUser().getFullName();
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy"));
        return Theme.createHeading("Hello, " + name, new JLabel(today));
    }

    /** Creates the coloured buttons. Staff can't add medicines or open the Dashboard. */
    private JPanel createShortcutPanel() {
        JButton addButton = createShortcut("Add a medicine", "Put new stock in the list",
                Theme.LIGHT_BLUE);
        JButton inventoryButton = createShortcut("Inventory",
                "See all " + controller.getAllMedicines().size() + " medicines", Theme.LIGHT_YELLOW);
        JButton categoryButton = createShortcut("Categories",
                "Tablets, syrups and more", Theme.LIGHT_GREEN);
        JButton dashboardButton = createShortcut("Dashboard", "Totals and charts",
                Theme.LIGHT_PURPLE);

        addButton.addActionListener(e -> {
            new MedicineFormView(this, controller, categoryController, null).setVisible(true);
            open(new HomeView(controller, categoryController));   // so the numbers are up to date
        });
        inventoryButton.addActionListener(e ->
                open(new MedicineListView(controller, categoryController)));
        categoryButton.addActionListener(e ->
                open(new CategoryView(controller, categoryController)));
        dashboardButton.addActionListener(e ->
                open(new DashboardView(controller, categoryController)));

        JPanel buttons = new JPanel(new GridLayout(1, 0, 12, 0));   // one row
        if (UserController.isAdmin()) {
            buttons.add(addButton);
        }
        buttons.add(inventoryButton);
        buttons.add(categoryButton);
        if (UserController.isAdmin()) {
            buttons.add(dashboardButton);
        }
        return buttons;
    }

    /** Creates one coloured button with two lines of text. */
    private JButton createShortcut(String title, String text, Color color) {
        // a button needs HTML to show two lines
        JButton button = Theme.createButton("<html><b>" + title + "</b><br>" + text + "</html>");
        button.setBackground(color);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(BorderFactory.createEmptyBorder(9, 16, 10, 16));
        return button;
    }

    /** Creates the table of low, expiring and expired medicines. */
    private JTable createCheckTable() {
        String[] columns = {"Medicine Name", "Qty", "Expiry Date", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        for (Medicine m : controller.getNeedsAttention()) {
            model.addRow(new Object[]{m.getName(), m.getQuantity(), m.getExpiryDate(),
                    controller.getStatus(m)});
        }
        JTable table = new JTable(model);
        table.setRowSelectionAllowed(false);           // this list is only for reading
        table.getColumn("Medicine Name").setPreferredWidth(170);
        table.getColumn("Qty").setPreferredWidth(50);
        table.getColumn("Expiry Date").setPreferredWidth(100);
        table.getColumn("Status").setPreferredWidth(210);
        return table;
    }

    /** Creates the table of the last five medicines, newest first. */
    private JTable createRecentTable() {
        String[] columns = {"Medicine Name", "Date Added"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        for (Medicine m : controller.getRecentlyAdded()) {
            model.insertRow(0, new Object[]{m.getName(), m.getDateAdded()});   // row 0 is the top
        }
        JTable table = new JTable(model);
        table.setRowSelectionAllowed(false);
        table.getColumn("Medicine Name").setPreferredWidth(170);
        table.getColumn("Date Added").setPreferredWidth(108);
        return table;
    }

    /** Creates the chart that counts how many medicines expire in each month. */
    private BarChart createExpiryChart() {
        String[] labels = new String[12];
        double[] values = new double[12];
        for (int i = 0; i < 12; i++) {
            LocalDate month = LocalDate.now().withDayOfMonth(1).plusMonths(i);
            labels[i] = month.format(DateTimeFormatter.ofPattern("MMM"));   // such as Jan
            for (Medicine m : controller.getAllMedicines()) {
                // moving a date to day 1 lets us compare only the month and year
                if (!m.isExpired() && m.getExpiryDate().withDayOfMonth(1).equals(month)) {
                    values[i]++;
                }
            }
        }
        return new BarChart(labels, values);
    }

    /** Creates one row for each category: its name, a bar and the number. */
    private JScrollPane createCategoryBars() {
        JPanel rows = new JPanel(new GridLayout(0, 1, 0, 4));   // one column
        rows.setBackground(Theme.WHITE);
        for (Category c : categoryController.getAllCategories()) {
            int count = controller.countByCategory(c.getName());

            JLabel name = new JLabel(c.getName());
            name.setPreferredSize(new Dimension(84, 20));   // so the bars line up

            JProgressBar bar = new JProgressBar(0, controller.getAllMedicines().size());
            bar.setValue(count);
            bar.setForeground(Theme.YELLOW);
            bar.setBackground(Theme.BACKGROUND);
            bar.setBorderPainted(false);

            JPanel row = new JPanel(new BorderLayout(8, 0));
            row.setOpaque(false);
            row.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
            row.add(name, BorderLayout.WEST);
            row.add(bar, BorderLayout.CENTER);
            row.add(new JLabel(String.valueOf(count)), BorderLayout.EAST);
            rows.add(row);
        }

        JPanel panel = new JPanel(new BorderLayout()); // stops the rows stretching
        panel.setBackground(Theme.WHITE);
        panel.add(rows, BorderLayout.NORTH);
        JScrollPane pane = new JScrollPane(panel);     // scrolls if there are many categories
        pane.setBorder(BorderFactory.createEmptyBorder());
        return pane;
    }

    /** Shows the new screen and closes this one. */
    private void open(JFrame screen) {
        screen.setVisible(true);
        dispose();
    }
}
