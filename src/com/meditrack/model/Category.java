package com.meditrack.model;

import java.io.Serializable;

/** Represents one medicine category, such as Tablet or Syrup. */
public class Category implements Serializable {   // so it can be saved to a file

    private static final long serialVersionUID = 1L;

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
