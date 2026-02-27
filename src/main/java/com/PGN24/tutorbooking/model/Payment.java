package com.PGN24.tutorbooking.model;

import java.util.Objects;

public abstract class Payment {

    private String paymentId;
    private String bookingId;
    private double amount;
    private String paymentDate;
    private String status;

    public Payment(String paymentId, String bookingId, double amount, String paymentDate, String status) {
        this.paymentId = paymentId;
        this.bookingId = bookingId;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.status = status;
    }
    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(String paymentDate) {
        this.paymentDate = paymentDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public abstract String getPaymentTypeDetails();

    public abstract String getPaymentTypeIdentifier();

    @Override
    public String toString() {

        return String.join(",",
                Objects.toString(paymentId, ""),
                Objects.toString(bookingId, ""),
                String.valueOf(amount),
                Objects.toString(paymentDate, ""),
                Objects.toString(status, ""),
                getPaymentTypeIdentifier() // Crucial for knowing which subclass to instantiate
        );
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Payment payment = (Payment) o;
        return Objects.equals(paymentId, payment.paymentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(paymentId);
    }
}
