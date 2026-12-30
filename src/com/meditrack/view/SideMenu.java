package com.meditrack.view;

import com.meditrack.controller.CategoryController;
import com.meditrack.controller.MedicineController;
import com.meditrack.controller.UserController;
import com.meditrack.model.User;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** The blue menu on the left of every screen. */
public class SideMenu extends JPanel {

    private final String currentScreen;
    private final JFrame screen;                   // the window this menu is in
    private final MedicineController controller;
    private final CategoryController categoryController;

    /** currentScreen is the menu item to highlight, such as "Inventory". */
    public SideMenu(String currentScreen, JFrame screen, MedicineController controller,
                    CategoryController categoryController) {
        this.currentScreen = currentScreen;
        this.screen = screen;
        this.controller = controller;
        this.categoryController = categoryController;

        setLayout(new BorderLayout());
        setBackground(Theme.DARK_BLUE);
        setPreferredSize(new Dimension(200, 0));       // 200 pixels wide
        setBorder(BorderFactory.createEmptyBorder(18, 10, 14, 10));

        JLabel title = new JLabel("MediTrack");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Pharmacy Management");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(Color.WHITE);

        // one column, with the items under each other
        JPanel items = new JPanel(new GridLayout(0, 1, 0, 4));
        items.setBackground(Theme.DARK_BLUE);
        items.add(title);
        items.add(subtitle);
        items.add(createItem("Home"));
        if (UserController.isAdmin()) {                // staff have no Dashboard
            items.add(createItem("Dashboard"));
        }
        items.add(createItem("Inventory"));
        items.add(createItem("Categories"));

        add(items, BorderLayout.NORTH);
        add(createBottomPanel(), BorderLayout.SOUTH);
    }

    /** Creates the name and role of the logged-in person, with Log out under them. */
    private JPanel createBottomPanel() {
        User user = UserController.getCurrentUser();

        JLabel name = new JLabel(user.getFullName());
        name.setFont(new Font("SansSerif", Font.BOLD, 14));
        name.setForeground(Color.WHITE);

        JLabel role = new JLabel("Role: " + user.getRole());
        role.setFont(new Font("SansSerif", Font.PLAIN, 13));
        role.setForeground(Color.WHITE);

        JPanel panel = new JPanel(new GridLayout(3, 1, 0, 4));
        panel.setBackground(Theme.DARK_BLUE);
        panel.add(name);
        panel.add(role);
        panel.add(createItem("Log out"));
        return panel;
    }

    /** Creates one menu item. The current screen is a brighter blue. */
    private JButton createItem(String name) {
        JButton item = Theme.createButton(name, Theme.DARK_BLUE);
        item.setHorizontalAlignment(SwingConstants.LEFT);
        if (name.equals(currentScreen)) {
            item.setBackground(Theme.BLUE);
        }
        item.addActionListener(e -> open(name));
        return item;
    }

    /** Opens the chosen screen and closes this one. */
    private void open(String name) {
        if (name.equals(currentScreen)) {
            return;
        }
        if (name.equals("Home")) {
            new HomeView(controller, categoryController).setVisible(true);
        } else if (name.equals("Dashboard")) {
            new DashboardView(controller, categoryController).setVisible(true);
        } else if (name.equals("Inventory")) {
            new MedicineListView(controller, categoryController).setVisible(true);
        } else if (name.equals("Categories")) {
            new CategoryView(controller, categoryController).setVisible(true);
        } else if (name.equals("Log out")) {
            new LoginView(controller, categoryController).setVisible(true);
        }
        screen.dispose();
    }
}
