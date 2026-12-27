package com.meditrack.controller;

import com.meditrack.model.Category;
import com.meditrack.model.Medicine;
import com.meditrack.util.FileHandler;
import com.meditrack.util.Validator;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Stack;

/** Manages the medicine records (CRUD). */
public class MedicineController {

    private static final String FILE_NAME = "medicines.dat";

    private final List<Medicine> medicines = FileHandler.load(FILE_NAME);
    private final Stack<Medicine> deletedMedicines = new Stack<>();
    private final Stack<Integer> deletedPositions = new Stack<>();   // where each one was
    private int nextNumber = 1;

    /** Continues the IDs after the highest one in the file. */
    public MedicineController() {
        for (Medicine m : medicines) {
            int number = Integer.parseInt(m.getId().substring(1));     // M012 becomes 12
            nextNumber = Math.max(nextNumber, number + 1);
        }
    }

    /** Writes the medicines to the file. Called after every change. */
    private void save() {
        FileHandler.save(FILE_NAME, medicines);
    }

    /** Adds a medicine. Returns false if the ID is already used. */
    public boolean addMedicine(Medicine medicine) {
        if (findById(medicine.getId()) != null) {
            return false;
        }
        medicines.add(medicine);
        save();
        return true;
    }

    /** Checks the form text, then creates and adds the medicine. */
    public void addFromForm(String nameText, String category, String batchText,
                            String quantityText, String priceText,
                            String expiryText, String description) {
        String name = Validator.requireText(nameText, "Name");
        String batch = Validator.requireText(batchText, "Batch number");
        int quantity = Validator.parseQuantity(quantityText);
        double price = Validator.parsePrice(priceText);
        LocalDate expiry = Validator.parseExpiryDate(expiryText);

        if (batchExists(name, batch, null)) {
            throw new IllegalArgumentException("This medicine already has that batch number");
        }

        Medicine medicine = new Medicine(createId(), name, category, batch,
                quantity, price, expiry, LocalDate.now(), description);
        addMedicine(medicine);
    }

    /** Checks the form text, then updates the existing medicine. */
    public void updateFromForm(Medicine existing, String nameText, String category,
                               String batchText, String quantityText, String priceText,
                               String expiryText, String description) {
        String name = Validator.requireText(nameText, "Name");
        String batch = Validator.requireText(batchText, "Batch number");
        int quantity = Validator.parseQuantity(quantityText);
        double price = Validator.parsePrice(priceText);

        // only check the date if it was changed, so expired medicines can be edited
        LocalDate expiry = existing.getExpiryDate();
        if (!expiryText.trim().equals(expiry.toString())) {
            expiry = Validator.parseExpiryDate(expiryText);
        }

        if (batchExists(name, batch, existing.getId())) {
            throw new IllegalArgumentException("This medicine already has that batch number");
        }

        updateMedicine(new Medicine(existing.getId(), name, category, batch,
                quantity, price, expiry, existing.getDateAdded(), description));
    }

    /** Returns true if this name and batch number are already used. Skips ignoreId. */
    private boolean batchExists(String name, String batch, String ignoreId) {
        for (Medicine m : medicines) {
            if (!m.getId().equals(ignoreId)
                    && m.getName().equalsIgnoreCase(name)
                    && m.getBatchNumber().equalsIgnoreCase(batch)) {
                return true;
            }
        }
        return false;
    }

    /** Creates the next ID, such as M006. */
    public String createId() {
        String id = String.format("M%03d", nextNumber);     // 6 becomes M006
        nextNumber++;
        return id;
    }

    /** Returns the matching medicine, or null if there is none. */
    public Medicine findById(String id) {
        for (Medicine m : medicines) {
            if (m.getId().equalsIgnoreCase(id)) {
                return m;
            }
        }
        return null;
    }

    /** Returns a copy, so other classes can't change the real list. */
    public List<Medicine> getAllMedicines() {
        return new ArrayList<>(medicines);
    }

    /** Returns how many medicines are in this category. */
    public int countByCategory(String categoryName) {
        int count = 0;
        for (Medicine m : medicines) {
            if (m.getCategory().equalsIgnoreCase(categoryName)) {
                count++;
            }
        }
        return count;
    }

    /** Returns how many medicines are low on stock. */
    public int countLowStock() {
        int count = 0;
        for (Medicine m : medicines) {
            if (m.isLowStock()) {
                count++;
            }
        }
        return count;
    }

    /** Returns how many medicines expire within 30 days. */
    public int countExpiringSoon() {
        int count = 0;
        for (Medicine m : medicines) {
            if (m.isExpiringSoon()) {
                count++;
            }
        }
        return count;
    }

    /** Returns the last five medicines added. */
    public Queue<Medicine> getRecentlyAdded() {
        Queue<Medicine> recent = new LinkedList<>();
        for (Medicine m : medicines) {
            recent.add(m);
            if (recent.size() > 5) {
                recent.poll();             // removes the oldest one
            }
        }
        return recent;
    }

    /** Returns the value of all the stock. */
    public double getTotalStockValue() {
        double total = 0;
        for (Medicine m : medicines) {
            total += m.getStockValue();
        }
        return total;
    }

    /** Returns the value of the stock added from start to end, counting both days. */
    public double getValueAddedBetween(LocalDate start, LocalDate end) {
        double total = 0;
        for (Medicine m : medicines) {
            if (!m.getDateAdded().isBefore(start) && !m.getDateAdded().isAfter(end)) {
                total += m.getStockValue();
            }
        }
        return total;
    }

    /** Returns the medicines that are low, expiring soon or expired. */
    public List<Medicine> getNeedsAttention() {
        List<Medicine> result = new ArrayList<>();
        for (Medicine m : medicines) {
            if (m.isLowStock() || m.isExpiringSoon() || m.isExpired()) {
                result.add(m);
            }
        }
        return result;
    }

    /** Returns the text for the Status column. */
    public String getStatus(Medicine m) {
        if (m.isExpired()) {
            return "Expired";
        } else if (m.isLowStock() && m.isExpiringSoon()) {
            return "Low Stock, Expiring Soon";
        } else if (m.isLowStock()) {
            return "Low Stock";
        } else if (m.isExpiringSoon()) {
            return "Expiring Soon";
        } else {
            return "In Stock";
        }
    }

    /** Updates a medicine. Returns false if the ID isn't found. */
    public boolean updateMedicine(Medicine updated) {
        Medicine existing = findById(updated.getId());
        if (existing == null) {
            return false;
        }
        existing.setName(updated.getName());
        existing.setCategory(updated.getCategory());
        existing.setBatchNumber(updated.getBatchNumber());
        existing.setQuantity(updated.getQuantity());
        existing.setPrice(updated.getPrice());
        existing.setExpiryDate(updated.getExpiryDate());
        existing.setDescription(updated.getDescription());
        save();
        return true;
    }

    /** Deletes a medicine. Returns false if the ID isn't found. */
    public boolean deleteMedicine(String id) {
        Medicine existing = findById(id);
        if (existing == null) {
            return false;
        }
        deletedPositions.push(medicines.indexOf(existing));
        deletedMedicines.push(existing);
        medicines.remove(existing);
        save();
        return true;
    }

    /** Gives every medicine in a renamed category the new category name. */
    public void renameCategoryInMedicines(String oldName, String newName) {
        for (Medicine m : medicines) {
            if (m.getCategory().equalsIgnoreCase(oldName)) {
                m.setCategory(newName);
            }
        }
        // deleted medicines too, because Undo can bring them back
        for (Medicine m : deletedMedicines) {
            if (m.getCategory().equalsIgnoreCase(oldName)) {
                m.setCategory(newName);
            }
        }
        save();
    }

    /** Restores the last deleted medicine. Returns false if there is none. */
    public boolean undoDelete(CategoryController categoryController) {
        if (deletedMedicines.isEmpty()) {
            return false;
        }
        Medicine last = deletedMedicines.peek();       // look at it, but don't remove it yet
        if (batchExists(last.getName(), last.getBatchNumber(), null)) {
            throw new IllegalArgumentException("Cannot undo: " + last.getName()
                    + " with batch " + last.getBatchNumber() + " is already in the list");
        }
        Category category = categoryController.findByName(last.getCategory());
        if (category == null) {
            throw new IllegalArgumentException("Cannot undo: add the category "
                    + last.getCategory() + " again first");
        }
        last.setCategory(category.getName());          // in case it was added back as "syrup"
        deletedMedicines.pop();
        medicines.add(deletedPositions.pop(), last);   // back in its old place
        save();
        return true;
    }
}
