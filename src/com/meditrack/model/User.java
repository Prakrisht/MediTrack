package com.meditrack.model;

/** Represents one person who can log in. */
public class User {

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
