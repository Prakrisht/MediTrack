package com.meditrack.view;

import com.meditrack.controller.CategoryController;
import com.meditrack.controller.MedicineController;
import com.meditrack.model.Category;
import com.meditrack.model.Medicine;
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

/** The form for adding or editing a medicine. */
public class MedicineFormView extends JDialog {

    private final MedicineController controller;
    private final Medicine medicine;               // null when adding a new one
    private final JPanel fieldPanel = new JPanel(new GridLayout(0, 2, 16, 12));   // 2 columns

    private final JTextField nameField = new JTextField(16);
    private final JComboBox<Category> categoryBox = new JComboBox<>();
    private final JTextField batchField = new JTextField(16);
    private final JTextField quantityField = new JTextField(16);
    private final JTextField priceField = new JTextField(16);
    private final JTextField expiryField = new JTextField(16);
    private final JTextField descriptionField = new JTextField(16);

    private final JButton saveButton = Theme.createMainButton("Save");
    private final JButton cancelButton = Theme.createButton("Cancel");

    public MedicineFormView(JFrame parent, MedicineController controller,
                            CategoryController categoryController, Medicine medicine) {
        super(parent, "Add Medicine", true);           // true = must be closed first
        this.controller = controller;
        this.medicine = medicine;
        getContentPane().setBackground(Theme.WHITE);

        // fill the dropdown
        for (Category c : categoryController.getAllCategories()) {
            categoryBox.addItem(c);
        }

        Theme.styleDropdown(categoryBox);
        addItem("Name", nameField);
        fieldPanel.add(Theme.createFormItem("Category", categoryBox));
        addItem("Batch number", batchField);
        addItem("Quantity", quantityField);
        addItem("Price (Rs.)", priceField);
        addItem("Expiry date (YYYY-MM-DD)", expiryField);

        // the description is longer, so it gets the full width
        Theme.styleField(descriptionField);
        JPanel description = Theme.createFormItem("Description (optional)", descriptionField);
        description.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        // the buttons go on the right, under the boxes
        JPanel buttonPanel = new JPanel(new BorderLayout());
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(8, 24, 20, 24));
        buttonPanel.add(Theme.createButtonRow(cancelButton, saveButton), BorderLayout.EAST);

        fieldPanel.setOpaque(false);
        JPanel form = new JPanel(new BorderLayout());
        form.setOpaque(false);
        form.setBorder(BorderFactory.createEmptyBorder(12, 24, 10, 24));
        form.add(fieldPanel, BorderLayout.CENTER);
        form.add(description, BorderLayout.SOUTH);
        add(form, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        saveButton.addActionListener(e -> save());
        cancelButton.addActionListener(e -> dispose());   // closes the form

        String title = "Add medicine";
        String help = "Type the details from the medicine box.";
        if (medicine != null) {
            title = "Edit medicine";
            help = "Changing " + medicine.getId() + ", " + medicine.getName();
            setTitle("Edit Medicine");
            fillForm();
        }
        JPanel heading = Theme.createHeading(title, new JLabel(help));
        heading.setBorder(BorderFactory.createEmptyBorder(18, 24, 4, 24));
        add(heading, BorderLayout.NORTH);

        pack();                                        // fit the window to its contents
        setLocationRelativeTo(parent);                 // centre over the main window
    }

    /** Puts the medicine's current details in the form. */
    private void fillForm() {
        nameField.setText(medicine.getName());
        batchField.setText(medicine.getBatchNumber());
        quantityField.setText(String.valueOf(medicine.getQuantity()));
        priceField.setText(String.valueOf(medicine.getPrice()));
        expiryField.setText(String.valueOf(medicine.getExpiryDate()));
        descriptionField.setText(medicine.getDescription());

        // choose the matching category
        for (int i = 0; i < categoryBox.getItemCount(); i++) {
            if (categoryBox.getItemAt(i).getName().equals(medicine.getCategory())) {
                categoryBox.setSelectedIndex(i);
            }
        }
    }

    /** Sends the text to the controller. Shows a message if something is wrong. */
    private void save() {
        if (categoryBox.getSelectedItem() == null) {   // every category was deleted
            JOptionPane.showMessageDialog(this, "Please add a category first");
            return;
        }
        try {
            if (medicine == null) {
                controller.addFromForm(nameField.getText(),
                        categoryBox.getSelectedItem().toString(),
                        batchField.getText(),
                        quantityField.getText(),
                        priceField.getText(),
                        expiryField.getText(),
                        descriptionField.getText());
                JOptionPane.showMessageDialog(this, "Medicine added");
            } else {
                controller.updateFromForm(medicine, nameField.getText(),
                        categoryBox.getSelectedItem().toString(),
                        batchField.getText(),
                        quantityField.getText(),
                        priceField.getText(),
                        expiryField.getText(),
                        descriptionField.getText());
                JOptionPane.showMessageDialog(this, "Medicine updated");
            }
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
