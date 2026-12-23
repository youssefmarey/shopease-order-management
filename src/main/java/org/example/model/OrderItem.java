package org.example.model;

public class OrderItem {
    private Product product;
    private int quantity;

    public OrderItem(Product product, int quantity) {
        setProduct(product);
        setQuantity(quantity);

    }

    private void setProduct(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be empty.");
        }
        this.product = product;
    }

    private void setQuantity(int quantity) {
        if (quantity <= 0 || quantity > 50) {
            throw new IllegalArgumentException("Quantity must be between 1 and 50.");
        }
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getTotal() {
        return product.calculateItemTotal(quantity);
    }

    public void increaseQuantity(int extra) {
        if (extra < 1 || extra + quantity > 50) {
            throw new IllegalArgumentException("Extra quantity must be at least 1 and total quantity cannot exceed 50.");
        }
        quantity += extra;
    }
}
