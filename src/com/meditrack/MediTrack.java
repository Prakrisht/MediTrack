package com.meditrack;

import com.meditrack.controller.CategoryController;
import com.meditrack.controller.MedicineController;
import com.meditrack.model.Category;
import com.meditrack.model.Medicine;
import com.meditrack.view.HomeView;
import java.time.LocalDate;
import javax.swing.SwingUtilities;

/** Starts the application. */
public class MediTrack {

    public static void main(String[] args) {
        MedicineController controller = new MedicineController();
        addSampleMedicines(controller);

        CategoryController categoryController = new CategoryController();
        categoryController.addCategory(new Category(categoryController.createId(), "Tablet"));
        categoryController.addCategory(new Category(categoryController.createId(), "Capsule"));
        categoryController.addCategory(new Category(categoryController.createId(), "Syrup"));
        categoryController.addCategory(new Category(categoryController.createId(), "Ointment"));

        SwingUtilities.invokeLater(() ->
                new HomeView(controller, categoryController).setVisible(true));
    }

    /** Adds five medicines so the table isn't empty. */
    private static void addSampleMedicines(MedicineController controller) {
        LocalDate today = LocalDate.now();

        // low stock
        controller.addMedicine(new Medicine(controller.createId(), "Paracetamol 500mg", "Tablet", "B-1024",
                8, 5.00, today.plusDays(20), today, "Pain and fever"));
        controller.addMedicine(new Medicine(controller.createId(), "Amoxicillin 250mg", "Capsule", "B-2210",
                120, 12.50, today.plusMonths(14), today, "Antibiotic"));
        // low stock
        controller.addMedicine(new Medicine(controller.createId(), "Cough Syrup 100ml", "Syrup", "S-0457",
                4, 145.00, today.plusMonths(8), today.minusDays(3), "Dry cough"));
        // already expired
        controller.addMedicine(new Medicine(controller.createId(), "Cetirizine 10mg", "Tablet", "B-0981",
                60, 3.75, today.minusDays(12), today.minusMonths(6), "Allergy"));
        // expiring soon
        controller.addMedicine(new Medicine(controller.createId(), "Betadine Ointment", "Ointment", "T-3302",
                35, 90.00, today.plusDays(20), today.minusDays(10), "Minor cuts"));
    }
}
