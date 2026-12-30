package com.meditrack.view;

import com.meditrack.controller.CategoryController;
import com.meditrack.controller.MedicineController;
import com.meditrack.controller.UserController;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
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

    private final JTextField usernameField = new JTextField(24);
    private final JPasswordField passwordField = new JPasswordField(24);
    private final JButton loginButton = Theme.createMainButton("Login");
    private final JButton registerButton = Theme.createButton("Register");

    public LoginView(MedicineController controller, CategoryController categoryController) {
        this.controller = controller;
        this.categoryController = categoryController;

        // a white panel in the middle of the window, with two halves
        JPanel panel = new RoundedPanel(new GridLayout(1, 2), Theme.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        panel.setPreferredSize(new Dimension(940, 540));
        panel.add(createNamePanel());
        panel.add(createFormPanel());

        JPanel screen = new SoftBackground();
        screen.add(panel);
        add(screen);

        loginButton.addActionListener(e -> login());
        registerButton.addActionListener(e -> new RegisterView(this, userController).setVisible(true));
        getRootPane().setDefaultButton(loginButton);   // pressing Enter also logs in

        setTitle("MediTrack - Login");
        setSize(Theme.WINDOW_WIDTH, Theme.WINDOW_HEIGHT);
        setLocationRelativeTo(null);                   // centre of the screen
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    /** Creates the light blue half with the app name in the middle. */
    private JPanel createNamePanel() {
        JPanel text = new JPanel(new GridLayout(2, 1));
        text.setOpaque(false);
        text.add(Theme.createLabel("MediTrack", Font.BOLD, 44, Theme.TEXT));
        text.add(Theme.createLabel("Medicine stock for small pharmacies", Font.PLAIN, 17,
                Theme.GREY_TEXT));

        JPanel panel = new RoundedPanel(new GridBagLayout(), Theme.LIGHT_BLUE);
        panel.add(text);                               // GridBagLayout keeps it in the middle
        return panel;
    }

    /** Creates the white half with the login form. */
    private JPanel createFormPanel() {
        JPanel buttons = new JPanel(new GridLayout(1, 2, 8, 0));
        buttons.setOpaque(false);
        buttons.add(loginButton);
        buttons.add(registerButton);

        Theme.styleField(usernameField);
        Theme.styleField(passwordField);

        JLabel help = new JLabel("Enter your username and password.");
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        addRow(panel, Theme.createHeading("Log in", help), 24);
        addRow(panel, Theme.createFormItem("Username", usernameField), 14);
        addRow(panel, Theme.createFormItem("Password", passwordField), 24);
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
