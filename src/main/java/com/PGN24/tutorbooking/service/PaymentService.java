package com.PGN24.tutorbooking.service;


import com.PGN24.tutorbooking.model.Payment;
import com.PGN24.tutorbooking.model.CreditCardPayment;
import com.PGN24.tutorbooking.model.PayPalPayment;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.Objects;
import java.util.ArrayList;

@Service
public class PaymentService {
    private static final String PAYMENT_FILE = "payments.txt";
    private final FileService fileService;

    public PaymentService() {
        this.fileService = new FileService();
    }

    public Payment createPayment(Payment payment) {
        if (payment.getBookingId() == null || payment.getBookingId().trim().isEmpty() || payment.getAmount() <= 0) {
            System.err.println("Payment creation failed: Booking ID and valid amount are required.");
            return null;
        }

        if (payment.getPaymentId() == null || payment.getPaymentId().trim().isEmpty()) {
            payment.setPaymentId("payment-" + UUID.randomUUID().toString());
        }
        if (payment.getStatus() == null || payment.getStatus().trim().isEmpty()) {
            payment.setStatus("PENDING");
        }
        if (payment.getPaymentDate() == null || payment.getPaymentDate().trim().isEmpty()){

            payment.setPaymentDate(new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));
        }


        fileService.appendToFile(PAYMENT_FILE, payment.toString());
        return payment;
    }

    public Optional<Payment> getPaymentById(String paymentId) {
        if (paymentId == null || paymentId.trim().isEmpty()) {
            return Optional.empty();
        }
        return fileService.readFile(PAYMENT_FILE).stream()
                .map(this::parsePaymentFromString) // Use helper for polymorphic parsing
                .filter(Objects::nonNull)
                .filter(p -> paymentId.equals(p.getPaymentId()))
                .findFirst();
    }

    public List<Payment> getAllPayments() {
        return fileService.readFile(PAYMENT_FILE).stream()
                .map(this::parsePaymentFromString)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }
    public List<Payment> getPaymentsByBookingId(String bookingId) {
        if (bookingId == null || bookingId.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return fileService.readFile(PAYMENT_FILE).stream()
                .map(this::parsePaymentFromString)
                .filter(Objects::nonNull)
                .filter(p -> bookingId.equals(p.getBookingId()))
                .collect(Collectors.toList());
    }

    public Payment updatePaymentStatus(String paymentId, String newStatus) {
        Optional<Payment> existingPaymentOpt = getPaymentById(paymentId);
        if (existingPaymentOpt.isEmpty()) {
            System.err.println("Update failed: Payment with ID '" + paymentId + "' not found.");
            return null;
        }

        Payment existingPayment = existingPaymentOpt.get();
        String oldPaymentString = existingPayment.toString();

        existingPayment.setStatus(newStatus);

        if ("COMPLETED".equalsIgnoreCase(newStatus) && "PENDING".equalsIgnoreCase(oldPaymentString.split(",")[4])) {
            existingPayment.setPaymentDate(new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));
        }


        fileService.updateLineInFile(PAYMENT_FILE, oldPaymentString, existingPayment.toString());
        return existingPayment;
    }

    public boolean deletePayment(String paymentId) {
        Optional<Payment> paymentOpt = getPaymentById(paymentId);
        if (paymentOpt.isPresent()) {
            fileService.deleteLineFromFile(PAYMENT_FILE, paymentOpt.get().toString());
            return true;
        }
        System.err.println("Deletion failed: Payment with ID '" + paymentId + "' not found.");
        return false;
    }
    private Payment parsePaymentFromString(String csvLine) {
        if (csvLine == null || csvLine.isEmpty()) {
            return null;
        }
        String[] parts = csvLine.split(",", -1);

        if (parts.length < 6) {
            System.err.println("Invalid payment CSV line (too few parts): " + csvLine);
            return null;
        }
        String typeIdentifier = parts[5];

        if (CreditCardPayment.TYPE_IDENTIFIER.equals(typeIdentifier)) {
            return CreditCardPayment.fromStringParts(parts);
        } else if (PayPalPayment.TYPE_IDENTIFIER.equals(typeIdentifier)) {
            return PayPalPayment.fromStringParts(parts);
        } else {
            System.err.println("Unknown payment type identifier in CSV: " + typeIdentifier + " in line: " + csvLine);
            return null;
        }
    }
}
