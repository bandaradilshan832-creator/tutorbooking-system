package com.PGN24.tutorbooking.model;

import java.util.Objects;

public class PayPalPayment extends Payment {
    private String payPalEmail;

    public static final String TYPE_IDENTIFIER = "PAYPAL";

    public PayPalPayment(String paymentId, String bookingId, double amount, String paymentDate, String status,
                         String payPalEmail) {
        super(paymentId, bookingId, amount, paymentDate, status);
        this.payPalEmail = payPalEmail;
    }
    public String getPayPalEmail() {
        return payPalEmail;
    }

    public void setPayPalEmail(String payPalEmail) {
        this.payPalEmail = payPalEmail;
    }

    @Override
    public String getPaymentTypeDetails() {
        return "PayPal Payment: Email - " + payPalEmail;
    }

    @Override
    public String getPaymentTypeIdentifier() {
        return TYPE_IDENTIFIER;
    }

    @Override
    public String toString() {
        return String.join(",",
                super.toString(),
                Objects.toString(payPalEmail, "")
        );
    }

    public static PayPalPayment fromStringParts(String[] parts) {

        if (parts.length == 7) {
            try {
                double amount = Double.parseDouble(parts[2]);
                return new PayPalPayment(parts[0], parts[1], amount, parts[3], parts[4], parts[6]);
            } catch (NumberFormatException e) {
                System.err.println("Invalid amount format in PayPalPayment CSV: " + parts[2]);
                return null;
            }
        }
        System.err.println("Invalid PayPalPayment CSV parts length: " + parts.length + " (Expected 7)");
        return null;
    }
}
