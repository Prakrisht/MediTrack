package com.meditrack.view;

import com.meditrack.controller.CategoryController;
import com.meditrack.controller.MedicineController;
import com.meditrack.controller.UserController;
import com.meditrack.model.Medicine;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** The first screen: a welcome, the totals, quick buttons and warnings. */
public class HomeView extends JFrame {

    private static final Color DARK_RED = new Color(190, 20, 20);
    private static final Color ORANGE = new Color(190, 110, 0);

    private final MedicineController controller;
    private final CategoryController categoryController;

    public HomeView(MedicineController controller, CategoryController categoryController) {
        this.controller = controller;
        this.categoryController = categoryController;

        // the right side of the window, from top to bottom
        JPanel rows = new JPanel(new GridBagLayout());
        rows.setBackground(Theme.BACKGROUND);
        addRow(rows, createWelcomePanel(), 18);
        addRow(rows, createCardPanel(), 18);
        addRow(rows, createLabel("Quick actions", Font.BOLD, 20, Theme.DARK_BLUE), 10);
        addRow(rows, createButtonPanel(), 20);
        addRow(rows, createAttentionPanel(), 0);

        JPanel content = new JPanel(new BorderLayout());   // stops the rows stretching
        content.setBackground(Theme.BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        content.add(rows, BorderLayout.NORTH);

        add(new SideMenu("Home", this, controller, categoryController), BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        setTitle("MediTrack - Home");
        setSize(Theme.WINDOW_WIDTH, Theme.WINDOW_HEIGHT);
        setLocationRelativeTo(null);                   // centre of the screen
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    /** Creates the light blue box with the welcome message and today's date. */
    private JPanel createWelcomePanel() {
        JPanel text = new JPanel(new GridLayout(2, 1, 0, 4));
        text.setOpaque(false);                         // shows the blue behind it
        text.add(createLabel("Welcome to MediTrack", Font.BOLD, 26, Theme.DARK_BLUE));
        text.add(createLabel("Manage your medicine stock and monitor upcoming expiry dates.",
                Font.PLAIN, 15, Color.DARK_GRAY));

        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy"));
        JLabel date = createLabel(today, Font.PLAIN, 15, Color.DARK_GRAY);
        date.setIcon(new ScreenIcon("calendar", Theme.DARK_BLUE, 24));
        date.setIconTextGap(12);
        addLineOnLeft(date);

        JPanel panel = new RoundedPanel(new BorderLayout());
        panel.setBackground(Theme.WELCOME_BLUE);
        panel.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
        panel.add(text, BorderLayout.WEST);
        panel.add(date, BorderLayout.EAST);
        return panel;
    }

    /** Creates the three cards with the totals. */
    private JPanel createCardPanel() {
        JPanel cards = new JPanel(new GridLayout(1, 3, 18, 0));
        cards.setBackground(Theme.BACKGROUND);
        cards.add(createCard("bottle", Theme.BLUE, "Total medicines",
                controller.getAllMedicines().size()));
        cards.add(createCard("warning", ORANGE, "Low stock", controller.countLowStock()));
        cards.add(createCard("calendar", Theme.BLUE, "Expiring soon",
                controller.countExpiringSoon()));
        return cards;
    }

    /** Creates one card: an icon, a line, then the name and the number. */
    private JPanel createCard(String icon, Color iconColor, String name, int number) {
        JPanel text = new JPanel(new GridLayout(2, 1));
        text.setOpaque(false);
        text.add(createLabel(name, Font.PLAIN, 16, Color.BLACK));
        text.add(createLabel(String.valueOf(number), Font.BOLD, 28, Theme.BLUE));
        addLineOnLeft(text);

        JPanel card = new RoundedPanel(new BorderLayout(20, 0));
        card.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        card.add(new JLabel(new ScreenIcon(icon, iconColor, 40)), BorderLayout.WEST);
        card.add(text, BorderLayout.CENTER);
        return card;
    }

    /** Creates the three quick buttons. */
    private JPanel createButtonPanel() {
        JButton addButton = createQuickButton("Add Medicine", "plus");
        JButton inventoryButton = createQuickButton("View Inventory", "box");
        JButton dashboardButton = createQuickButton("Dashboard", "chart");

        addButton.addActionListener(e -> {
            new MedicineFormView(this, controller, categoryController, null).setVisible(true);
            open(new HomeView(controller, categoryController));   // so the numbers are up to date
        });
        inventoryButton.addActionListener(e ->
                open(new MedicineListView(controller, categoryController)));
        dashboardButton.addActionListener(e ->
                open(new DashboardView(controller, categoryController)));

        JPanel buttons = new JPanel(new GridLayout(1, 3, 18, 0));
        buttons.setBackground(Theme.BACKGROUND);
        if (UserController.isAdmin()) {
            buttons.add(addButton);
        }
        buttons.add(inventoryButton);
        if (UserController.isAdmin()) {                // staff have no Dashboard
            buttons.add(dashboardButton);
        }
        return buttons;
    }

    /** Creates one white button with an icon. */
    private JButton createQuickButton(String text, String icon) {
        JButton button = Theme.createButton(text, Color.WHITE);
        button.setForeground(Theme.DARK_BLUE);
        button.setFont(new Font("SansSerif", Font.BOLD, 16));
        button.setIcon(new ScreenIcon(icon, Theme.BLUE, 28));
        button.setIconTextGap(14);
        button.setPreferredSize(new Dimension(0, 62));   // 62 pixels high
        return button;
    }

    /** Shows the new screen and closes this one. */
    private void open(JFrame screen) {
        screen.setVisible(true);
        dispose();
    }

    /** Creates the box that names the medicines to check. */
    private JPanel createAttentionPanel() {
        List<String> expired = new ArrayList<>();
        List<String> expiring = new ArrayList<>();
        List<String> low = new ArrayList<>();
        for (Medicine m : controller.getAllMedicines()) {   // one medicine can be in two lists
            if (m.isExpired()) {
                expired.add(m.getName());
            }
            if (m.isExpiringSoon()) {
                expiring.add(m.getName());
            }
            if (m.isLowStock()) {
                low.add(m.getName());
            }
        }

        JPanel list = new JPanel(new GridLayout(0, 1));    // one column
        list.setOpaque(false);
        list.add(createLabel("Attention required", Font.BOLD, 20, Theme.DARK_BLUE));
        list.add(createAttentionRow("warning", DARK_RED, "Expired", expired, Theme.RED));
        list.add(createAttentionRow("clock", ORANGE, "Expiring soon", expiring, Theme.YELLOW));
        list.add(createAttentionRow("box", ORANGE, "Running low", low, Theme.YELLOW));

        JPanel panel = new RoundedPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(4, 20, 4, 20));
        panel.add(list, BorderLayout.CENTER);
        return panel;
    }

    /** Creates one row: an icon, the medicine names, and how many on the right. */
    private JPanel createAttentionRow(String icon, Color iconColor, String heading,
                                      List<String> names, Color countColor) {
        int count = names.size();
        JLabel label = createLabel(heading + ": " + joinNames(names), Font.PLAIN, 16, Color.BLACK);
        addLineOnLeft(label);

        String records = count + " records";
        if (count == 1) {
            records = "1 record";
        }
        JPanel badge = new RoundedPanel(new BorderLayout());
        badge.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));
        badge.setBackground(countColor);
        if (count == 0) {
            badge.setBackground(Theme.GREEN);          // nothing to check
        }
        badge.add(createLabel(records, Font.BOLD, 14, Color.DARK_GRAY));

        JPanel row = new JPanel(new BorderLayout(18, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.LINE_GREY),   // line on top
                BorderFactory.createEmptyBorder(10, 14, 10, 0)));
        row.add(new JLabel(new ScreenIcon(icon, iconColor, 30)), BorderLayout.WEST);
        row.add(label, BorderLayout.CENTER);
        row.add(badge, BorderLayout.EAST);
        return row;
    }

    /** Joins the first three names, and counts the rest. */
    private String joinNames(List<String> names) {
        if (names.isEmpty()) {
            return "none";
        }
        if (names.size() <= 3) {
            return String.join(", ", names);
        }
        return String.join(", ", names.subList(0, 3)) + " and " + (names.size() - 3) + " more";
    }

    /** Creates a label with this font style, size and colour. */
    private JLabel createLabel(String text, int style, int size, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", style, size));
        label.setForeground(color);
        return label;
    }

    /** Draws a thin grey line on the left of the item. */
    private void addLineOnLeft(JComponent item) {
        item.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(0, 20, 0, 0)));   // space after the line
    }

    /** Adds one full-width row, with a gap under it. */
    private void addRow(JPanel panel, JComponent item, int gap) {
        GridBagConstraints place = new GridBagConstraints();
        place.gridx = 0;                               // always the same column
        place.weightx = 1;                             // use the full width
        place.fill = GridBagConstraints.HORIZONTAL;
        place.insets = new Insets(0, 0, gap, 0);       // space under the row
        panel.add(item, place);
    }
}
