package com.meditrack.controller;

import com.meditrack.model.Category;
import java.util.ArrayList;
import java.util.List;

/** Manages the medicine categories. */
public class CategoryController {

    private final List<Category> categories = new ArrayList<>();
    private int nextNumber = 1;

    /** Creates the next ID, such as C005. IDs are never used twice. */
    public String createId() {
        String id = String.format("C%03d", nextNumber);     // 5 becomes C005
        nextNumber++;
        return id;
    }

    /** Returns the category with this ID, or null if there is none. */
    public Category findById(String id) {
        for (Category c : categories) {
            if (c.getId().equalsIgnoreCase(id)) {
                return c;
            }
        }
        return null;
    }

    /** Returns the category with this name, or null if there is none. */
    public Category findByName(String name) {
        for (Category c : categories) {
            if (c.getName().equalsIgnoreCase(name)) {
                return c;
            }
        }
        return null;
    }

    /** Adds a category. Returns false if the ID or name is already used. */
    public boolean addCategory(Category category) {
        if (findById(category.getId()) != null) {
            return false;
        }
        if (findByName(category.getName()) != null) {
            return false;
        }
        categories.add(category);
        return true;
    }

    /** Renames a category. Returns false if it isn't found or the name is taken. */
    public boolean renameCategory(String id, String newName) {
        Category existing = findById(id);
        if (existing == null) {
            return false;
        }
        Category sameName = findByName(newName);
        if (sameName != null && sameName != existing) {
            return false;
        }
        existing.setName(newName);
        return true;
    }

    /** Deletes a category. Returns false if the ID isn't found. */
    public boolean deleteCategory(String id) {
        Category existing = findById(id);
        if (existing == null) {
            return false;
        }
        categories.remove(existing);
        return true;
    }

    /** Returns a copy, so other classes can't change the real list. */
    public List<Category> getAllCategories() {
        return new ArrayList<>(categories);
    }
}
