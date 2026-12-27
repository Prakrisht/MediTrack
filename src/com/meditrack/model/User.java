package com.meditrack.model;

import java.io.Serializable;

/** Represents one person who can log in. */
public class User implements Serializable {   // so it can be saved to a file

    private static final long serialVersionUID = 1L;

    private final String fullName;
    private final String username;
    private final String password;

    public User(String fullName, String username, String password) {
        this.fullName = fullName;
        this.username = username;
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }
}
