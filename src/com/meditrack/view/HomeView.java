package com.meditrack.view;

import com.meditrack.controller.CategoryController;
import com.meditrack.controller.MedicineController;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** The first screen, with a short summary of the stock. */
public class HomeView extends JFrame {

    public HomeView(MedicineController controller, CategoryController categoryController) {
        JLabel title = new JLabel("Welcome to MediTrack");
        title.setFont(new Font("SansSerif", Font.BOLD, 21));

        // three cards next to each other
        JPanel cards = new JPanel(new GridLayout(1, 3, 14, 0));
        cards.setBackground(Theme.BACKGROUND);
        cards.add(Theme.createCard("cross", "Total medicines",
                String.valueOf(controller.getAllMedicines().size())));
        cards.add(Theme.createCard("low", "Low stock",
                String.valueOf(controller.countLowStock())));
        cards.add(Theme.createCard("clock", "Expiring soon",
                String.valueOf(controller.countExpiringSoon())));

        JPanel middle = new JPanel(new BorderLayout());    // stops the cards stretching
        middle.setBackground(Theme.BACKGROUND);
        middle.add(cards, BorderLayout.NORTH);

        // the right side of the window: heading and cards
        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBackground(Theme.BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        content.add(title, BorderLayout.NORTH);
        content.add(middle, BorderLayout.CENTER);

        add(new SideMenu("Home", this, controller, categoryController), BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        setTitle("MediTrack - Home");
        setSize(Theme.WINDOW_WIDTH, Theme.WINDOW_HEIGHT);
        setLocationRelativeTo(null);                   // centre of the screen
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }
}
