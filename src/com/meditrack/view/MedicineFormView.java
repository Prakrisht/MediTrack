package com.meditrack.view;

import com.meditrack.controller.CategoryController;
import com.meditrack.controller.MedicineController;
import com.meditrack.model.Category;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** The form for adding a medicine. */
public class MedicineFormView extends JDialog {

    private final MedicineController controller;
    private final JPanel fieldPanel = new JPanel(new GridLayout(0, 2, 10, 10));   // 2 columns

    private final JTextField nameField = new JTextField(16);
    private final JComboBox<Category> categoryBox = new JComboBox<>();
    private final JTextField batchField = new JTextField(16);
    private final JTextField quantityField = new JTextField(16);
    private final JTextField priceField = new JTextField(16);
    private final JTextField expiryField = new JTextField(16);
    private final JTextField descriptionField = new JTextField(16);

    private final JButton saveButton = Theme.createButton("Save", Theme.BLUE);
    private final JButton cancelButton = Theme.createButton("Cancel", Theme.DARK_BLUE);

    public MedicineFormView(JFrame parent, MedicineController controller,
                            CategoryController categoryController) {
        super(parent, "Add Medicine", true);           // true = must be closed first
        this.controller = controller;

        // fill the dropdown
        for (Category c : categoryController.getAllCategories()) {
            categoryBox.addItem(c);
        }

        addRow("Name", nameField);
        addRow("Category", categoryBox);
        addRow("Batch number", batchField);
        addRow("Quantity", quantityField);
        addRow("Price (Rs.)", priceField);
        addRow("Expiry date (YYYY-MM-DD)", expiryField);
        addRow("Description (optional)", descriptionField);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Theme.BACKGROUND);
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        fieldPanel.setBackground(Theme.BACKGROUND);
        fieldPanel.setBorder(BorderFactory.createEmptyBorder(18, 18, 10, 18));
        add(fieldPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        saveButton.addActionListener(e -> save());
        cancelButton.addActionListener(e -> dispose());   // closes the form

        pack();                                        // fit the window to its contents
        setLocationRelativeTo(parent);                 // centre over the main window
    }

    /** Sends the text to the controller. Shows a message if something is wrong. */
    private void save() {
        try {
            controller.addFromForm(nameField.getText(),
                    categoryBox.getSelectedItem().toString(),
                    batchField.getText(),
                    quantityField.getText(),
                    priceField.getText(),
                    expiryField.getText(),
                    descriptionField.getText());
            JOptionPane.showMessageDialog(this, "Medicine added");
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