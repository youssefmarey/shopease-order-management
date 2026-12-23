package org.example;


import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.model.Product;
import org.example.payment.CardPayment;
import org.example.payment.CashOnDelivery;
import org.example.payment.PaymentMethod;
import org.example.payment.WalletPayment;
import org.example.service.Store;

import java.util.Scanner;

public class Main {
    private static final Scanner scan = new Scanner(System.in);
    private static final Store store = new Store();


    private static String readLine(String prompt) {
        System.out.print(prompt);
        return scan.nextLine();
    }

    private static int readInt(String prompt) {
        String line = readLine(prompt);
        try {
            return Integer.parseInt(line.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Please enter a valid number.");
        }
    }

    private static double readDouble(String prompt) {
        String line = readLine(prompt);
        try {
            return Double.parseDouble(line.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Please enter a valid number.");
        }
    }

    public static void printMenu() {
        System.out.println("===== ShopEase Order Manager =====");
        System.out.println("1. View products");
        System.out.println("2. Create new order");
        System.out.println("3. Add product to order");
        System.out.println("4. Remove product from order");
        System.out.println("5. View order details");
        System.out.println("6. Pay for order");
        System.out.println("7. Ship order");
        System.out.println("8. Mark order as delivered");
        System.out.println("9. Cancel order");
        System.out.println("10. View all orders");
        System.out.println("0. Exit");
        System.out.print("Choose an option: ");
    }

    private static void viewProducts() {
        System.out.println("--- Product Catalog ---");
        System.out.printf("%-4s %-18s %8s   %s%n", "ID", "Name", "Price", "Pricing");
        for (Product product : store.getCatalog()) {
            System.out.printf("%-4s %-18s %8.2f   %s%n", product.getId(), product.getName(), product.getBasePrice(), product.getPricingNote());
        }
    }

    private static void createOrder() {
        String name = readLine("Customer name: ");
        Order order = store.createOrder(name);
        System.out.println("Order " + order.getOrderId() + " created for " + order.getCustomerName() + ". Status: " + order.getStatus());
    }

    private static void addProduct() {
        Order order = store.findOrder(readLine("Order ID: "));
        Product product = store.findProduct(readLine("Product ID: "));
        int quantity = readInt("Quantity: ");
        OrderItem item = order.addItem(product, quantity);
        System.out.println("Added " + quantity + " x " + product.getName() + " to " + order.getOrderId() + ". Now: quantity " + item.getQuantity() + ", line total " + String.format("%.2f", item.getTotal()));
    }

    private static void removeProduct() {
        Order order = store.findOrder(readLine("Order ID: "));
        String productId = readLine("Product ID: ");
        order.removeItem(productId);
        System.out.println("Removed " + productId + " from " + order.getOrderId() + ". New total: " + String.format("%.2f", order.calculateTotal()));
    }

    private static void viewOrderDetails() {
        Order order = store.findOrder(readLine("Order ID: "));
        System.out.println("----------------------------------------------");
        System.out.println("Order: " + order.getOrderId() + "  Customer: " + order.getCustomerName());
        System.out.println("Status: " + order.getStatus() + " (" + order.getStatus().getLabel() + ")");
        System.out.println("----------------------------------------------");
        System.out.println("#  Product          Qty   Line Total");
        if (order.getItems().isEmpty()) {
            System.out.println("(no items yet)");
        } else {
            int i = 1;
            for (OrderItem item : order.getItems()) {
                System.out.printf("%-3d %-18s %-5d %10.2f%n", i, item.getProduct().getName(), item.getQuantity(), item.getTotal());
                i++;
            }
        }

        System.out.println("----------------------------------------------");
        System.out.println("Order Total: " + String.format("%.2f", order.calculateTotal()));
        if (!order.getPaymentMethodName().isEmpty()) {
            System.out.println("Paid with: " + order.getPaymentMethodName());
            System.out.println("Fee: " + String.format("%.2f", order.getPaymentFee()) + " | Amount charged: " + String.format("%.2f", order.getAmountPaid()));
        }
    }

    private static void payForOrder() {
        Order order = store.findOrder(readLine("Order ID: "));
        System.out.println("Order total: " + String.format("%.2f", order.calculateTotal()));
        System.out.println("Payment method: 1. Cash on Delivery 2. Card 3. Wallet");
        int choice = readInt("Choose method: ");

        PaymentMethod method;
        switch (choice) {
            case 1 -> method = new CashOnDelivery();
            case 2 -> {
                String cardHolderName = readLine("Card holder name: ");
                String cardNumber = readLine("Card number: ");
                double availableLimit = readDouble("Available limit: ");
                method = new CardPayment(cardHolderName, cardNumber, availableLimit);
            }
            case 3 -> {
                String phoneNumber = readLine("Phone number: ");
                double balance = readDouble("Balance: ");
                method = new WalletPayment(phoneNumber, balance);
            }
            default -> throw new IllegalArgumentException("Invalid payment method.");
        }

        boolean success = order.pay(method);
        if (success) {
            System.out.println("Payment successful with " + method.getName());
            System.out.println("Order total: " + String.format("%.2f", order.calculateTotal()) + " | Fee: " + String.format("%.2f", order.getPaymentFee()) + " | Amount charged: " + String.format("%.2f", order.getAmountPaid()));
            System.out.println("Order " + order.getOrderId() + " is now " + order.getStatus());
        } else {
            System.out.println("Payment declined by " + method.getName() + ". Order " + order.getOrderId() + " is still " + order.getStatus() + ".");
        }

    }

    private static void shipOrder() {
        Order order = store.findOrder(readLine("Order ID: "));
        order.ship();
        System.out.println("Order " + order.getOrderId() + " is now " + order.getStatus());
    }

    private static void deliverOrder() {
        Order order = store.findOrder(readLine("Order ID: "));
        order.deliver();
        System.out.println("Order " + order.getOrderId() + " is now " + order.getStatus());
    }

    private static void cancelOrder() {
        Order order = store.findOrder(readLine("Order ID: "));
        double refund = order.cancel();
        System.out.println("Order " + order.getOrderId() + " is now " + order.getStatus());
        if (refund > 0) {
            System.out.println("Refund: " + String.format("%.2f", refund)+ " (the payment fee of " + String.format("%.2f", order.getPaymentFee()) + " is not refunded)");
        }else {
            System.out.println("No refund needed");
        }
    }

    private static void viewAllOrders() {
        if (store.getAllOrders().isEmpty()) {
            System.out.println("No orders yet");
        }else {
            System.out.println("--- All Orders ---");
            System.out.printf("%-10s %-15s %-6s %10s  %s%n", "Order ID", "Customer", "Lines", "Total", "Status");
            for (Order order : store.getAllOrders()) {
                System.out.printf("%-10s %-15s %-6d %10.2f  %s%n", order.getOrderId(), order.getCustomerName(), order.getItems().size(), order.calculateTotal(), order.getStatus());            }
        }
    }

    public static void main(String[] args) {
        int option = -1;
        while (option != 0) {
            printMenu();
            try {
                option = Integer.parseInt(scan.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid number.");
                continue;
            }
            try {
                switch (option) {
                    case 1 -> viewProducts();
                    case 2 -> createOrder();
                    case 3 -> addProduct();
                    case 4 -> removeProduct();
                    case 5 -> viewOrderDetails();
                    case 6 -> payForOrder();
                    case 7 -> shipOrder();
                    case 8 -> deliverOrder();
                    case 9 -> cancelOrder();
                    case 10 -> viewAllOrders();
                    case 0 -> System.out.println("Goodbye!");
                    default -> System.out.println("Error: Invalid option. Please choose a number from the menu.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}
