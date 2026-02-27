package com.PGN24.tutorbooking.model;

import java.util.Objects;

public class CreditCardPayment extends Payment {

    private String cardNumber;
    private String cardHolderName;
    private String expiryDate;

    public static final String TYPE_IDENTIFIER = "CREDIT_CARD";

    public CreditCardPayment(String paymentId, String bookingId, double amount, String paymentDate, String status,
                             String cardNumber, String cardHolderName, String expiryDate) {
        super(paymentId, bookingId, amount, paymentDate, status);
        this.cardNumber = cardNumber;
        this.cardHolderName = cardHolderName;
        this.expiryDate = expiryDate;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public String getCardHolderName() {
        return cardHolderName;
    }

    public void setCardHolderName(String cardHolderName) {
        this.cardHolderName = cardHolderName;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(String expiryDate) {
        this.expiryDate = expiryDate;
    }

    @Override
    public String getPaymentTypeDetails() {

        String lastFourDigits = cardNumber.length() > 4 ? cardNumber.substring(cardNumber.length() - 4) : cardNumber;
        return "Credit Card Payment: XXXX-XXXX-XXXX-" + lastFourDigits + ", Holder: " + cardHolderName;
    }

    @Override
    public String getPaymentTypeIdentifier() {
        return TYPE_IDENTIFIER;
    }

    @Override
    public String toString() {
        return String.join(",",
                super.toString(),
                Objects.toString(cardNumber, ""),
                Objects.toString(cardHolderName, ""),
                Objects.toString(expiryDate, "")
        );
    }

    public static CreditCardPayment fromStringParts(String[] parts) {
        if (parts.length == 9) {
            try {
                double amount = Double.parseDouble(parts[2]);
                return new CreditCardPayment(parts[0], parts[1], amount, parts[3], parts[4],
                        parts[6], parts[7], parts[8]);
            } catch (NumberFormatException e) {
                System.err.println("Invalid amount format in CreditCardPayment CSV: " + parts[2]);
                return null;
            }
        }
        System.err.println("Invalid CreditCardPayment CSV parts length: " + parts.length + " (Expected 9)");
        return null;
    }
}
