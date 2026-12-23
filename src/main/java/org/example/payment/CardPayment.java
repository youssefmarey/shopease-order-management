package org.example.payment;

public class CardPayment implements PaymentMethod {

    private String cardHolderName;
    private String cardNumber;
    private double availableLimit;

    public CardPayment(String cardHolderName, String cardNumber, double availableLimit) {
        setCardHolderName(cardHolderName);
        setCardNumber(cardNumber);
        setAvailableLimit(availableLimit);
    }

    private void setCardHolderName(String cardHolderName) {
        if (cardHolderName == null || cardHolderName.isBlank()) {
            throw new IllegalArgumentException("Card Holder Name cannot be empty.");
        }
        this.cardHolderName = cardHolderName;
    }

    private void setCardNumber(String cardNumber) {
        if (cardNumber == null || !cardNumber.matches("\\d{16}")) {
            throw new IllegalArgumentException("Card number must be exactly 16 digits.");
        }
            this.cardNumber = cardNumber;
    }

    private void setAvailableLimit(double availableLimit) {
        if (availableLimit <= 0) {
            throw new IllegalArgumentException("Available Limit must be greater than 0");
        }
        this.availableLimit = availableLimit;
    }


    @Override
    public String getName() {
        return "Card ending " + cardNumber.substring(cardNumber.length() - 4);
    }

    @Override
    public double calculateFee(double orderTotal) {
        return orderTotal * 0.02;
    }

    @Override
    public boolean pay(double amount) {
        if (amount <= availableLimit) {
            availableLimit -= amount;
            return true;
        }else {
            return false;
        }
    }
}
