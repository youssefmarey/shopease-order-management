package org.example.model;

public class BulkProduct extends Product {
    private int bulkThreshold;
    private double discountPercent;

    public BulkProduct(String id, String name, double basePrice, int bulkThreshold, double discountPercent){
        super(id , name , basePrice);
        setBulkThreshold(bulkThreshold);
        setDiscountPercent(discountPercent);
    }

    private void setBulkThreshold(int bulkThreshold) {
        if (bulkThreshold < 2) {
            throw new IllegalArgumentException("Bulk threshold must be at least 2.");
        }
        this.bulkThreshold = bulkThreshold;
    }

    private void setDiscountPercent(double discountPercent) {
        if (discountPercent <= 0 || discountPercent > 50) {
            throw new IllegalArgumentException("Discount Percent must be greater than 0 and less than or equal 50");
        }
        this.discountPercent = discountPercent;
    }

    @Override
    public double calculateItemTotal(int quantity) {
        validateQuantity(quantity);
        double itemTotal = getBasePrice() * quantity;
        if (quantity >= bulkThreshold) {
            return itemTotal - (itemTotal * discountPercent / 100);
        }
        return itemTotal;

    }

    @Override
    public String getPricingNote() {
        return String.format("%.0f%% off when buying %d or more", discountPercent, bulkThreshold);
    }
}
