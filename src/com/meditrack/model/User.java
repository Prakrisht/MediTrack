package com.meditrack.model;

import java.io.Serializable;

/** Represents one person who can log in. */
public class User implements Serializable {   // so it can be saved to a file

    private static final long serialVersionUID = 1L;

    public static final String ADMIN = "Admin";
    public static final String STAFF = "Staff";

    private final String fullName;
    private final String username;
    private final String password;
    private final String role;   // ADMIN or STAFF

    public User(String fullName, String username, String password, String role) {
        this.fullName = fullName;
        this.username = username;
        this.password = password;
        this.role = role;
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

    /** Accounts saved before roles were added have no role, so they stay admins. */
    public String getRole() {
        if (role == null) {
            return ADMIN;
        }
        return role;
    }

    public boolean isAdmin() {
        return getRole().equals(ADMIN);
    }
}
