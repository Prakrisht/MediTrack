package com.meditrack.view;

import com.meditrack.controller.CategoryController;
import com.meditrack.controller.MedicineController;
import com.meditrack.controller.UserController;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** The first screen: log in or create an account. */
public class LoginView extends JFrame {

    private final MedicineController controller;
    private final CategoryController categoryController;
    private final UserController userController = new UserController();

    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JButton loginButton = Theme.createButton("Login", Theme.BLUE);
    private final JButton registerButton = Theme.createButton("Register", Theme.DARK_BLUE);

    public LoginView(MedicineController controller, CategoryController categoryController) {
        this.controller = controller;
        this.categoryController = categoryController;

        JPanel screen = new JPanel(new GridLayout(1, 2));   // two equal halves
        screen.add(createNamePanel());
        screen.add(createFormPanel());
        add(screen);

        loginButton.addActionListener(e -> login());
        registerButton.addActionListener(e -> new RegisterView(this, userController).setVisible(true));
        getRootPane().setDefaultButton(loginButton);   // pressing Enter also logs in

        setTitle("MediTrack - Login");
        setSize(Theme.WINDOW_WIDTH, Theme.WINDOW_HEIGHT);
        setLocationRelativeTo(null);                   // centre of the screen
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    /** Creates the blue half with the app name. */
    private JPanel createNamePanel() {
        JLabel name = new JLabel("MediTrack");
        name.setFont(new Font("SansSerif", Font.BOLD, 40));
        name.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Medicine stock for small pharmacies");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 16));
        subtitle.setForeground(Color.WHITE);

        JPanel text = new JPanel(new GridLayout(2, 1));
        text.setBackground(Theme.DARK_BLUE);
        text.add(name);
        text.add(subtitle);

        JPanel panel = new JPanel(new GridBagLayout());     // keeps the text in the middle
        panel.setBackground(Theme.DARK_BLUE);
        panel.add(text);
        return panel;
    }

    /** Creates the white half with the login form. */
    private JPanel createFormPanel() {
        JLabel title = new JLabel("Log in");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));

        JPanel buttons = new JPanel(new GridLayout(1, 2, 10, 0));
        buttons.setBackground(Color.WHITE);
        buttons.add(loginButton);
        buttons.add(registerButton);

        usernameField.setPreferredSize(new Dimension(300, 36));
        passwordField.setPreferredSize(new Dimension(300, 36));

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        addRow(panel, title, 20);
        addRow(panel, new JLabel("Username"), 5);
        addRow(panel, usernameField, 14);
        addRow(panel, new JLabel("Password"), 5);
        addRow(panel, passwordField, 20);
        addRow(panel, buttons, 0);
        return panel;
    }

    /** Adds one row to the form, with a gap under it. */
    private void addRow(JPanel panel, JComponent item, int gap) {
        GridBagConstraints place = new GridBagConstraints();
        place.gridx = 0;                               // always the same column
        place.fill = GridBagConstraints.HORIZONTAL;    // as wide as the form
        place.insets = new Insets(0, 0, gap, 0);       // space under the row
        panel.add(item, place);
    }

    /** Opens Home if the details are correct, or shows a message. */
    private void login() {
        String password = new String(passwordField.getPassword());
        if (userController.login(usernameField.getText(), password)) {
            new HomeView(controller, categoryController).setVisible(true);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Wrong username or password",
                    "Login failed", JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
        }
    }
}
