package com.meditrack.controller;

import com.meditrack.model.User;
import com.meditrack.util.FileHandler;
import com.meditrack.util.Validator;
import java.util.List;

/** Manages the accounts: register and log in. */
public class UserController {

    private static final String FILE_NAME = "users.dat";
    private static final int MIN_PASSWORD_LENGTH = 6;

    // static, so accounts are still there after logging out
    private static final List<User> users = FileHandler.load(FILE_NAME);

    /** Returns the user with this username, or null if there is none. */
    public User findByUsername(String username) {
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                return u;
            }
        }
        return null;
    }

    /** Returns true if the user exists and the password is correct. */
    public boolean login(String username, String password) {
        User user = findByUsername(username.trim());
        return user != null && user.getPassword().equals(password);
    }

    /** Checks the details, then adds the new user. */
    public void register(String fullName, String username, String password, String confirm) {
        String name = Validator.requireText(fullName, "Full name");
        String newUsername = Validator.requireText(username, "Username");

        if (findByUsername(newUsername) != null) {
            throw new IllegalArgumentException("This username is already taken");
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("Password must have at least 6 characters");
        }
        if (!password.equals(confirm)) {
            throw new IllegalArgumentException("The passwords do not match");
        }

        users.add(new User(name, newUsername, password));
        FileHandler.save(FILE_NAME, users);
    }
}
