package com.meditrack.controller;

import com.meditrack.model.Medicine;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

/** Manages the medicine records (CRUD). */
public class MedicineController {

    private final List<Medicine> medicines = new ArrayList<>();
    private final Stack<Medicine> deletedMedicines = new Stack<>();
    
    /** Adds a medicine. Returns false if the ID is already used. */
    public boolean addMedicine(Medicine medicine) {
        if (findById(medicine.getId()) != null) {
            return false;
        }
        medicines.add(medicine);
        return true;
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
        return true;
    }

    /** Deletes a medicine. Returns false if the ID isn't found. */
    public boolean deleteMedicine(String id) {
        Medicine existing = findById(id);
        if (existing == null) {
            return false;
        }
        medicines.remove(existing);
        deletedMedicines.push(existing);
        return true;
    }

    /** Restores the last deleted medicine. Returns false if there is none. */
    public boolean undoDelete() {
    if (deletedMedicines.isEmpty()) {
        return false;
    }
    Medicine last = deletedMedicines.pop();
    return addMedicine(last);
}
}