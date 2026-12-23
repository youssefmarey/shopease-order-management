package org.example.model;

import org.example.payment.PaymentMethod;

import java.util.ArrayList;
import java.util.List;

public class Order {
    private final String orderId;

    private String customerName;
    private final List<OrderItem> items = new ArrayList<>();
    private OrderStatus status = OrderStatus.PENDING;

    private String paymentMethodName = "";
    private double paymentFee = 0;
    private double amountPaid = 0;

    public Order(String orderId, String customerName) {
        this.orderId = orderId;
        setCustomerName(customerName);
    }

    private void setCustomerName(String customerName) {
        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException("Customer name cannot be empty.");
        }
        this.customerName = customerName.trim();
    }

    public String getOrderId() {
        return orderId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public List<OrderItem> getItems() {
        return List.copyOf(items);
    }

    public OrderStatus getStatus() {
        return status;
    }

    public String getPaymentMethodName() {
        return paymentMethodName;
    }

    public double getPaymentFee() {
        return paymentFee;
    }

    public double getAmountPaid() {
        return amountPaid;
    }

    private void checkTransition(OrderStatus next) {
        if (!status.canMoveTo(next)) {
            throw new IllegalStateException("Cannot move order " + orderId + " from " + status + " to " + next + ".");
        }
    }

    public double calculateTotal() {
        double total = 0;
        for (OrderItem item : items) {
            total += item.getTotal();
        }
        return total;
    }

    public void ship() {
        checkTransition(OrderStatus.SHIPPED);
        status = OrderStatus.SHIPPED;
    }

    public void deliver() {
        checkTransition(OrderStatus.DELIVERED);
        status = OrderStatus.DELIVERED;
    }

    private void checkPending() {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException("Items can only be changed while the order is PENDING. Current status: " + status);
        }
    }

    public OrderItem addItem(Product product, int quantity) {
        checkPending();
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be empty");
        }
        for (OrderItem item : items) {
            if (item.getProduct().getId().equalsIgnoreCase(product.getId())) {
                item.increaseQuantity(quantity);
                return item;
            }
        }

        OrderItem newItem = new OrderItem(product, quantity);
        items.add(newItem);
        return newItem;

    }

    public void removeItem(String productId) {
        checkPending();
        OrderItem found = null;
        for (OrderItem item : items) {
            if (item.getProduct().getId().equalsIgnoreCase(productId)) {
                found = item;
                break;
            }
        }

        if (found == null) {
            throw new IllegalArgumentException("Product " + productId + " is not in order " + orderId + ".");
        }
        items.remove(found);

    }

    public boolean pay(PaymentMethod method) {
        if (method == null) {
            throw new IllegalArgumentException("Payment method cannot be null");
        }
        checkTransition(OrderStatus.PAID);
        if (items.isEmpty()) {
            throw new IllegalStateException("Cannot pay for an empty order");
        }

        double total = calculateTotal();
        double fee = method.calculateFee(total);
        double charge = total + fee;

        if (method.pay(charge)) {
            paymentMethodName = method.getName();
            paymentFee = fee;
            amountPaid = charge;
            status = OrderStatus.PAID;
            return true;
        }
        return false;
    }

    public double cancel() {
        OrderStatus oldStatus = status;
        checkTransition(OrderStatus.CANCELLED);
        status = OrderStatus.CANCELLED;

        if (oldStatus == OrderStatus.PAID) {
            return calculateTotal();
        }
        return 0.0;
    }

}


