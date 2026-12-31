package com.meditrack;

import com.meditrack.controller.CategoryController;
import com.meditrack.controller.MedicineController;
import com.meditrack.controller.UserController;
import com.meditrack.model.Category;
import com.meditrack.model.Medicine;
import com.meditrack.util.FileHandler;
import com.meditrack.view.LoginView;
import com.meditrack.view.Theme;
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
            new UserController().register("Prakrisht", "admin", "test123", "test123");
        }

        Theme.setUp();                                 // colours and fonts, before any screen opens
        SwingUtilities.invokeLater(() ->
                new LoginView(controller, categoryController).setVisible(true));
    }

    /** Adds the seven starting categories. */
    private static void addSampleCategories(CategoryController controller) {
        String[] names = {"Tablet", "Capsule", "Syrup", "Ointment", "Injection", "Drops", "Inhaler"};
        for (String name : names) {
            controller.addCategory(new Category(controller.createId(), name));
        }
    }

    /** Adds 25 sample medicines, from the oldest to the newest. */
    private static void addSampleMedicines(MedicineController controller) {
        LocalDate today = LocalDate.now();

        // already expired
        addSample(controller, "Cetirizine 10mg", "Tablet", "B-0981", 60, 3.75,
                today.minusDays(12), today.minusMonths(6), "Allergy");
        addSample(controller, "Losartan 50mg", "Tablet", "B-1187", 140, 14.00,
                today.plusMonths(18), today.minusMonths(5), "Blood pressure");
        addSample(controller, "Salbutamol Inhaler", "Inhaler", "N-0205", 12, 320.00,
                today.plusMonths(16), today.minusMonths(5), "Asthma");
        addSample(controller, "Atorvastatin 10mg", "Tablet", "B-1642", 160, 16.00,
                today.plusMonths(20), today.minusMonths(4), "High cholesterol");
        addSample(controller, "Ciprofloxacin Eye Drops", "Drops", "D-0318", 30, 85.00,
                today.plusMonths(9), today.minusMonths(4), "Eye infection");
        addSample(controller, "Metformin 500mg", "Tablet", "B-3317", 180, 11.00,
                today.plusMonths(15), today.minusMonths(3), "Diabetes");
        addSample(controller, "Vitamin B12 Injection", "Injection", "J-0127", 40, 45.00,
                today.plusMonths(11), today.minusMonths(3), "Low vitamin B12");
        addSample(controller, "Antacid Syrup 200ml", "Syrup", "S-0612", 25, 110.00,
                today.plusMonths(7), today.minusMonths(2), "Acidity");
        addSample(controller, "Azithromycin 250mg", "Capsule", "B-2456", 75, 28.00,
                today.plusMonths(13), today.minusMonths(2), "Antibiotic");
        addSample(controller, "Clotrimazole Cream", "Ointment", "T-3158", 28, 65.00,
                today.plusMonths(17), today.minusMonths(2), "Skin infection");
        addSample(controller, "Omeprazole 20mg", "Capsule", "B-2875", 90, 15.00,
                today.plusMonths(10), today.minusMonths(1), "Stomach acid");
        addSample(controller, "Multivitamin Syrup 200ml", "Syrup", "S-0733", 20, 130.00,
                today.plusMonths(8), today.minusMonths(1), "Supplement");
        addSample(controller, "Vitamin C 500mg", "Tablet", "B-4120", 200, 9.00,
                today.plusMonths(12), today.minusDays(25), "Supplement");
        addSample(controller, "Diclofenac 50mg", "Tablet", "B-1765", 110, 6.00,
                today.plusMonths(19), today.minusDays(24), "Joint pain");
        addSample(controller, "Olive Oil Ear Drops", "Drops", "D-0442", 24, 70.00,
                today.plusMonths(6), today.minusDays(22), "Ear wax");
        addSample(controller, "Ibuprofen 400mg", "Tablet", "B-1530", 150, 8.00,
                today.plusMonths(16), today.minusDays(17), "Pain and swelling");
        // expiring soon
        addSample(controller, "Tetanus Injection", "Injection", "J-0264", 26, 60.00,
                today.plusDays(12), today.minusDays(16), "Vaccine");
        addSample(controller, "Doxycycline 100mg", "Capsule", "B-2931", 85, 10.00,
                today.plusMonths(14), today.minusDays(15), "Antibiotic");
        // expiring soon
        addSample(controller, "Betadine Ointment", "Ointment", "T-3302", 35, 90.00,
                today.plusDays(20), today.minusDays(10), "Minor cuts");
        // low stock
        addSample(controller, "Budesonide Inhaler", "Inhaler", "N-0311", 6, 410.00,
                today.plusMonths(12), today.minusDays(8), "Asthma");
        addSample(controller, "Calcium 500mg", "Tablet", "B-4388", 130, 7.00,
                today.plusMonths(22), today.minusDays(5), "Supplement");
        // low stock
        addSample(controller, "Cough Syrup 100ml", "Syrup", "S-0457", 4, 145.00,
                today.plusMonths(8), today.minusDays(3), "Dry cough");
        addSample(controller, "Artificial Tears", "Drops", "D-0509", 27, 95.00,
                today.plusMonths(10), today.minusDays(2), "Dry eyes");
        addSample(controller, "Amoxicillin 250mg", "Capsule", "B-2210", 120, 12.50,
                today.plusMonths(14), today, "Antibiotic");
        // low stock and expiring soon
        addSample(controller, "Paracetamol 500mg", "Tablet", "B-1024", 8, 5.00,
                today.plusDays(20), today, "Pain and fever");
    }

    /** Creates one sample medicine with         the next ID and adds it. */
    private static void addSample(MedicineController controller, String name, String category,
                                  String batch, int quantity, double price,
                                  LocalDate expiry, LocalDate dateAdded, String description) {
        controller.addMedicine(new Medicine(controller.createId(), name, category, batch,
                quantity, price, expiry, dateAdded, description));
    }
}
