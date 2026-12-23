package org.example.model;

public class FragileProduct extends Product {
    private double packagingFee;

    public FragileProduct(String id , String name , double basePrice , double packagingFee) {
        super(id , name , basePrice);
        setPackagingFee(packagingFee);
    }

    private void setPackagingFee(double packagingFee) {
        if (packagingFee < 0) {
            throw new IllegalArgumentException("Packaging Fee must be greater or equal than 0");
        }
        this.packagingFee = packagingFee;
    }

    @Override
    public double calculateItemTotal(int quantity) {
        validateQuantity(quantity);
        return quantity * (getBasePrice() + packagingFee);
    }

    @Override
    public String getPricingNote() {
        return String.format("+ %.2f packaging fee per unit",  packagingFee);
    }
}
