package com.meditrack.model;

import java.io.Serializable;
import java.time.LocalDate;

/** Represents one medicine record in stock. */
public class Medicine implements Serializable {   // so it can be saved to a file

    private static final long serialVersionUID = 1L;

    public static final int LOW_STOCK_LIMIT = 10;
    public static final int EXPIRING_SOON_DAYS = 30;

    private final String id;            // never changes after creation
    private String name;
    private String category;
    private String batchNumber;
    private int quantity;
    private double price;
    private LocalDate expiryDate;
    private final LocalDate dateAdded;  // set once, when the record is created
    private String description;         // optional

    public Medicine(String id, String name, String category, String batchNumber,
                    int quantity, double price, LocalDate expiryDate,
                    LocalDate dateAdded, String description) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.batchNumber = batchNumber;
        this.quantity = quantity;
        this.price = price;
        this.expiryDate = expiryDate;
        this.dateAdded = dateAdded;
        this.description = description;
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

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getBatchNumber() {
        return batchNumber;
    }

    public void setBatchNumber(String batchNumber) {
        this.batchNumber = batchNumber;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public LocalDate getDateAdded() {
        return dateAdded;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    /** Value of this medicine in stock: quantity x price. */
    public double getStockValue() {
        return quantity * price;
    }

    public boolean isLowStock() {
        return quantity <= LOW_STOCK_LIMIT;
    }

    public boolean isExpired() {
        return expiryDate.isBefore(LocalDate.now());
    }
    
    /** True if the medicine is still in date but expires within 30 days. */
    public boolean isExpiringSoon() {
        LocalDate limit = LocalDate.now().plusDays(EXPIRING_SOON_DAYS);
        return !isExpired() && !expiryDate.isAfter(limit);
    }
}
