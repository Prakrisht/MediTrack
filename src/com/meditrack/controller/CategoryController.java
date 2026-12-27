package com.meditrack.controller;

import com.meditrack.model.Category;
import com.meditrack.util.FileHandler;
import java.util.ArrayList;
import java.util.List;

/** Manages the medicine categories. */
public class CategoryController {

    private static final String FILE_NAME = "categories.dat";

    private final List<Category> categories = FileHandler.load(FILE_NAME);
    private int nextNumber = 1;

    /** Continues the IDs after the highest one in the file. */
    public CategoryController() {
        for (Category c : categories) {
            int number = Integer.parseInt(c.getId().substring(1));     // C005 becomes 5
            nextNumber = Math.max(nextNumber, number + 1);
        }
    }

    /** Writes the categories to the file. Called after every change. */
    private void save() {
        FileHandler.save(FILE_NAME, categories);
    }

    /** Creates the next ID, such as C005. */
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
        save();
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
        save();
        return true;
    }

    /** Deletes a category. Returns false if the ID isn't found. */
    public boolean deleteCategory(String id) {
        Category existing = findById(id);
        if (existing == null) {
            return false;
        }
        categories.remove(existing);
        save();
        return true;
    }

    /** Returns a copy, so other classes can't change the real list. */
    public List<Category> getAllCategories() {
        return new ArrayList<>(categories);
    }
}
