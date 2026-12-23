# ShopEase Order Management System

A Java console application for the ShopEase store, demonstrating
object-oriented programming: encapsulation, inheritance, abstraction,
interfaces, runtime polymorphism and enums.

## Requirements

- Java 17 or newer (developed and tested with JDK 26)
- No external libraries (standard JDK only)

## Project structure

```
src/main/java/org/example/
  Main.java
  model/    Product, RegularProduct, BulkProduct, FragileProduct,
            OrderItem, Order, OrderStatus
  payment/  PaymentMethod, CashOnDelivery, CardPayment, WalletPayment
  service/  Store
```

## How to compile and run

From the project root folder:

```
mkdir out
javac -d out src/main/java/org/example/*.java src/main/java/org/example/*/*.java
java -cp out org.example.Main
```

## Features

- View the product catalog (Regular, Bulk-discount and Fragile products)
- Create orders with automatic IDs (ORD-1001, ORD-1002, ...)
- Add and remove items while the order is PENDING
- View order details and the correct total
- Pay with Cash on Delivery, Card or Wallet (simulated)
- Move orders through PAID -> SHIPPED -> DELIVERED, with invalid changes rejected
- Cancel orders (PENDING or PAID) with refund of the order total
- List all orders

## Known issues

None.

## Sample run

See [`sample-run.txt`](sample-run.txt). It covers one order per payment method
(Card, Cash on Delivery, Wallet), declined payments, a cancellation with refund,
and several different error messages.
