package com.meditrack.view;

import com.meditrack.controller.CategoryController;
import com.meditrack.controller.MedicineController;
import com.meditrack.controller.UserController;
import com.meditrack.model.User;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** The menu on the left of every screen. */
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
        setPreferredSize(new Dimension(190, 0));       // 190 pixels wide
        setBorder(BorderFactory.createEmptyBorder(20, 14, 14, 0));

        JLabel title = Theme.createLabel("MediTrack", Font.BOLD, 22, Theme.TEXT);
        title.setBorder(BorderFactory.createEmptyBorder(0, 14, 24, 0));

        // one column, with the items under each other
        JPanel items = new JPanel(new GridLayout(0, 1, 0, 4));
        items.setOpaque(false);
        items.add(createItem("Home"));
        if (UserController.isAdmin()) {                // staff have no Dashboard
            items.add(createItem("Dashboard"));
        }
        items.add(createItem("Inventory"));
        items.add(createItem("Categories"));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(title, BorderLayout.NORTH);
        top.add(items, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(createBottomPanel(), BorderLayout.SOUTH);
    }

    /** Creates the name and role of the logged-in person, with Log out under them. */
    private JPanel createBottomPanel() {
        User user = UserController.getCurrentUser();

        JPanel person = new JPanel(new GridLayout(2, 1));
        person.setOpaque(false);
        person.setBorder(BorderFactory.createEmptyBorder(0, 14, 8, 0));
        person.add(Theme.createLabel(user.getFullName(), Font.BOLD, 14, Theme.TEXT));
        person.add(Theme.createLabel("Role: " + user.getRole(), Font.PLAIN, 13, Theme.GREY_TEXT));

        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.add(person, BorderLayout.CENTER);
        panel.add(createItem("Log out"), BorderLayout.SOUTH);
        return panel;
    }

    /** Creates one menu item. The current screen is black. */
    private JButton createItem(String name) {
        JButton item = Theme.createButton(name);
        item.setBackground(Theme.BACKGROUND);
        item.setHorizontalAlignment(SwingConstants.LEFT);
        item.setBorder(BorderFactory.createEmptyBorder(8, 14, 9, 14));
        item.setFont(Theme.font(Font.PLAIN, 15));
        if (name.equals(currentScreen)) {
            item.setBackground(Theme.BLACK);
            item.setForeground(Theme.WHITE);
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
