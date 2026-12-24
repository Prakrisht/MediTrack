package com.meditrack.view;

import com.meditrack.controller.UserController;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** The form for creating a new account. */
public class RegisterView extends JDialog {

    private final UserController userController;
    private final JPanel fieldPanel = new JPanel(new GridLayout(0, 2, 10, 10));   // 2 columns

    private final JTextField nameField = new JTextField(16);
    private final JTextField usernameField = new JTextField(16);
    private final JPasswordField passwordField = new JPasswordField(16);
    private final JPasswordField confirmField = new JPasswordField(16);

    private final JButton registerButton = Theme.createButton("Register", Theme.BLUE);
    private final JButton cancelButton = Theme.createButton("Cancel", Theme.DARK_BLUE);

    public RegisterView(JFrame parent, UserController userController) {
        super(parent, "Create Account", true);         // true = must be closed first
        this.userController = userController;

        addRow("Full name", nameField);
        addRow("Username", usernameField);
        addRow("Password (6 or more characters)", passwordField);
        addRow("Confirm password", confirmField);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Theme.BACKGROUND);
        buttonPanel.add(registerButton);
        buttonPanel.add(cancelButton);

        fieldPanel.setBackground(Theme.BACKGROUND);
        fieldPanel.setBorder(BorderFactory.createEmptyBorder(18, 18, 10, 18));
        add(fieldPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        registerButton.addActionListener(e -> register());
        cancelButton.addActionListener(e -> dispose());   // closes the form

        pack();                                        // fit the window to its contents
        setLocationRelativeTo(parent);                 // centre over the login window
    }

    /** Sends the text to the controller. Shows a message if something is wrong. */
    private void register() {
        try {
            userController.register(nameField.getText(),
                    usernameField.getText(),
                    new String(passwordField.getPassword()),
                    new String(confirmField.getPassword()));
            JOptionPane.showMessageDialog(this, "Account created. You can now log in.");
            dispose();                                 // closes the form
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Please check the form", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Adds one label with its input box next to it. */
    private void addRow(String text, JComponent field) {
        fieldPanel.add(new JLabel(text));
        fieldPanel.add(field);
    }
}
