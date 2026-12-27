package com.meditrack;

import com.meditrack.controller.CategoryController;
import com.meditrack.controller.MedicineController;
import com.meditrack.controller.UserController;
import com.meditrack.model.Category;
import com.meditrack.model.Medicine;
import com.meditrack.util.FileHandler;
import com.meditrack.view.LoginView;
import java.time.LocalDate;
import javax.swing.SwingUtilities;

/** Starts the application. */
public class MediTrack {

    public static void main(String[] args) {
        boolean firstRun = FileHandler.isFirstRun();   // check before anything is saved

        MedicineController controller = new MedicineController();
        CategoryController categoryController = new CategoryController();
        if (firstRun) {
            addSampleMedicines(controller);
            addSampleCategories(categoryController);
            // a made-up account for testing
            new UserController().register("Test Admin", "admin", "test123", "test123");
        }

        SwingUtilities.invokeLater(() ->
                new LoginView(controller, categoryController).setVisible(true));
    }

    /** Adds the four starting categories. */
    private static void addSampleCategories(CategoryController controller) {
        controller.addCategory(new Category(controller.createId(), "Tablet"));
        controller.addCategory(new Category(controller.createId(), "Capsule"));
        controller.addCategory(new Category(controller.createId(), "Syrup"));
        controller.addCategory(new Category(controller.createId(), "Ointment"));
    }

    /** Adds ten sample medicines, from the oldest to the newest. */
    private static void addSampleMedicines(MedicineController controller) {
        LocalDate today = LocalDate.now();

        // already expired
        controller.addMedicine(new Medicine(controller.createId(), "Cetirizine 10mg", "Tablet", "B-0981",
                60, 3.75, today.minusDays(12), today.minusMonths(6), "Allergy"));
        controller.addMedicine(new Medicine(controller.createId(), "Metformin 500mg", "Tablet", "B-3317",
                180, 11.00, today.plusMonths(15), today.minusMonths(3), "Diabetes"));
        controller.addMedicine(new Medicine(controller.createId(), "Antacid Syrup 200ml", "Syrup", "S-0612",
                25, 110.00, today.plusMonths(7), today.minusMonths(2), "Acidity"));
        controller.addMedicine(new Medicine(controller.createId(), "Omeprazole 20mg", "Capsule", "B-2875",
                90, 15.00, today.plusMonths(10), today.minusMonths(1), "Stomach acid"));
        controller.addMedicine(new Medicine(controller.createId(), "Vitamin C 500mg", "Tablet", "B-4120",
                200, 9.00, today.plusMonths(12), today.minusDays(25), "Supplement"));
        controller.addMedicine(new Medicine(controller.createId(), "Ibuprofen 400mg", "Tablet", "B-1530",
                150, 8.00, today.plusMonths(16), today.minusDays(17), "Pain and swelling"));
        // expiring soon
        controller.addMedicine(new Medicine(controller.createId(), "Betadine Ointment", "Ointment", "T-3302",
                35, 90.00, today.plusDays(20), today.minusDays(10), "Minor cuts"));
        // low stock
        controller.addMedicine(new Medicine(controller.createId(), "Cough Syrup 100ml", "Syrup", "S-0457",
                4, 145.00, today.plusMonths(8), today.minusDays(3), "Dry cough"));
        controller.addMedicine(new Medicine(controller.createId(), "Amoxicillin 250mg", "Capsule", "B-2210",
                120, 12.50, today.plusMonths(14), today, "Antibiotic"));
        // low stock and expiring soon
        controller.addMedicine(new Medicine(controller.createId(), "Paracetamol 500mg", "Tablet", "B-1024",
                8, 5.00, today.plusDays(20), today, "Pain and fever"));
    }
}
