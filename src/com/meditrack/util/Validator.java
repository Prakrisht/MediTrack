package com.meditrack.util;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Checks form input and converts it to the right type. */
public class Validator {

    /** Returns the trimmed text, or throws an error if it is empty. */
    public static String requireText(String text, String fieldName) {
        if (text.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty");
        }
        return text.trim();
    }

    /** Returns the quantity, or throws an error with a clear message. */
    public static int parseQuantity(String text) {
        int quantity;
        try {
            quantity = Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Quantity must be a whole number, e.g. 50");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
        return quantity;
    }

    /** Returns the price, or throws an error with a clear message. */
    public static double parsePrice(String text) {
        double price;
        try {
            price = Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Price must be a number, e.g. 25.50");
        }
        if (!Double.isFinite(price) || price <= 0) {   // isFinite rejects "NaN"
            throw new IllegalArgumentException("Price must be a number above 0");
        }
        return price;
    }

    /** Returns the expiry date, or throws an error with a clear message. */
    public static LocalDate parseExpiryDate(String text) {
        LocalDate date;
        try {
            date = LocalDate.parse(text.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Expiry date must be a real date like 2027-05-31");
        }
        LocalDate today = LocalDate.now();
        if (!date.isAfter(today)) {
            throw new IllegalArgumentException("Expiry date must be after today");
        }
        if (date.isAfter(today.plusYears(10))) {
            throw new IllegalArgumentException("Expiry date must be within 10 years");
        }
        return date;
    }
}
