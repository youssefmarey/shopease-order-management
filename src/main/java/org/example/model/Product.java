package org.example.model;

public abstract class Product {
    private String id;
    private String name;
    private double basePrice;


    protected Product(String id, String name, double basePrice) {
        setId(id);
        setName(name);
        setBasePrice(basePrice);
    }

    private void setId(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Product id cannot be empty.");
        }
        this.id = id;
    }

    private void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Product name cannot be empty.");
        }
        this.name = name;
    }

    private void setBasePrice(double basePrice) {
        if (basePrice <= 0) {
            throw new IllegalArgumentException("Base Price must be greater than 0");
        }
        this.basePrice = basePrice;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public abstract double calculateItemTotal(int quantity);
    public abstract String getPricingNote();

    protected void validateQuantity(int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1.");
        }
    }
}
