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
    private final JPanel fieldPanel = new JPanel(new GridLayout(0, 2, 16, 12));   // 2 columns

    private final JTextField nameField = new JTextField(16);
    private final JTextField usernameField = new JTextField(16);
    private final JPasswordField passwordField = new JPasswordField(16);
    private final JPasswordField confirmField = new JPasswordField(16);

    private final JButton registerButton = Theme.createMainButton("Register");
    private final JButton cancelButton = Theme.createButton("Cancel");

    public RegisterView(JFrame parent, UserController userController) {
        super(parent, "Create Account", true);         // true = must be closed first
        this.userController = userController;
        getContentPane().setBackground(Theme.WHITE);

        addItem("Full name", nameField);
        addItem("Username", usernameField);
        addItem("Password (6 or more characters)", passwordField);
        addItem("Confirm password", confirmField);

        // the buttons go on the right, under the boxes
        JPanel buttonPanel = new JPanel(new BorderLayout());
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(8, 24, 20, 24));
        buttonPanel.add(Theme.createButtonRow(cancelButton, registerButton), BorderLayout.EAST);

        JPanel heading = Theme.createHeading("Create account",
                new JLabel("Fill in all four boxes. New accounts are staff accounts."));
        heading.setBorder(BorderFactory.createEmptyBorder(18, 24, 4, 24));
        add(heading, BorderLayout.NORTH);

        fieldPanel.setOpaque(false);
        fieldPanel.setBorder(BorderFactory.createEmptyBorder(12, 24, 10, 24));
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

    /** Adds one label with its input box under it. */
    private void addItem(String text, JComponent field) {
        Theme.styleField(field);
        fieldPanel.add(Theme.createFormItem(text, field));
    }
}
