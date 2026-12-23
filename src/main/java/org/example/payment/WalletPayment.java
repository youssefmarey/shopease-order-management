package org.example.payment;

public class WalletPayment implements PaymentMethod {
    private String phoneNumber;
    private double balance;

    public WalletPayment(String phoneNumber, double balance) {
        setPhoneNumber(phoneNumber);
        setBalance(balance);
    }

    private void setPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || !phoneNumber.matches("01\\d{9}")) {
            throw new IllegalArgumentException("Phone number must be exactly 11 digits and start with 01.");
        }
        this.phoneNumber = phoneNumber;
    }

    private void setBalance(double balance) {
        if (balance < 0) {
            throw new IllegalArgumentException("Balance must be 0 or more.");
        }
        this.balance = balance;
    }

    @Override
    public String getName() {
        return "Wallet " + phoneNumber;
    }

    @Override
    public double calculateFee(double orderTotal) {
        return 0.00;
    }

    @Override
    public boolean pay(double amount) {
        if (balance >= amount) {
            balance -= amount;
            return true;
        }
        return false;
    }
}
