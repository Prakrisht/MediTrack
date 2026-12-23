package com.meditrack.model;

/** Represents one medicine category, such as Tablet or Syrup. */
public class Category {

    private final String id;   // never changes after creation
    private String name;

    public Category(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    /** The dropdown shows this text for each category. */
    @Override
    public String toString() {
        return name;
    }
}