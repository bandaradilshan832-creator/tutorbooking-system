package com.PGN24.tutorbooking.controller;

import com.PGN24.tutorbooking.model.Payment;
import com.PGN24.tutorbooking.model.CreditCardPayment; // For request body mapping if needed
import com.PGN24.tutorbooking.model.PayPalPayment;   // For request body mapping if needed
import com.PGN24.tutorbooking.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    @Autowired
    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public ResponseEntity<Payment> createPayment(@RequestBody Map<String, Object> paymentDetails) {
        String paymentType = (String) paymentDetails.get("paymentType");
        if (paymentType == null) {
            return ResponseEntity.badRequest().body(null);
        }

        Payment paymentToCreate = null;
        String paymentId = (String) paymentDetails.getOrDefault("paymentId", null);
        String bookingId = (String) paymentDetails.get("bookingId");

        double amount = 0;
        Object amountObj = paymentDetails.get("amount");
        if (amountObj instanceof Number) {
            amount = ((Number) amountObj).doubleValue();
        } else {
            return ResponseEntity.badRequest().body(null);
        }

        String paymentDate = (String) paymentDetails.getOrDefault("paymentDate", null);
        String status = (String) paymentDetails.getOrDefault("status", "PENDING");


        if (CreditCardPayment.TYPE_IDENTIFIER.equalsIgnoreCase(paymentType)) {
            paymentToCreate = new CreditCardPayment(
                    paymentId, bookingId, amount, paymentDate, status,
                    (String) paymentDetails.get("cardNumber"),
                    (String) paymentDetails.get("cardHolderName"),
                    (String) paymentDetails.get("expiryDate")
            );
        } else if (PayPalPayment.TYPE_IDENTIFIER.equalsIgnoreCase(paymentType)) {
            paymentToCreate = new PayPalPayment(
                    paymentId, bookingId, amount, paymentDate, status,
                    (String) paymentDetails.get("payPalEmail")
            );
        } else {
            return ResponseEntity.badRequest().body(null);
        }

        Payment createdPayment = paymentService.createPayment(paymentToCreate);
        if (createdPayment != null) {
            return ResponseEntity.status(HttpStatus.CREATED).body(createdPayment);
        }
        return ResponseEntity.badRequest().build();
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<Payment> getPaymentById(@PathVariable String paymentId) {
        Optional<Payment> paymentOpt = paymentService.getPaymentById(paymentId);
        return paymentOpt.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<Payment>> getAllPayments() {
        List<Payment> payments = paymentService.getAllPayments();
        return ResponseEntity.ok(payments);
    }

    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<List<Payment>> getPaymentsByBookingId(@PathVariable String bookingId) {
        List<Payment> payments = paymentService.getPaymentsByBookingId(bookingId);
        return ResponseEntity.ok(payments);
    }

    @PutMapping("/{paymentId}/status")
    public ResponseEntity<Payment> updatePaymentStatus(@PathVariable String paymentId, @RequestBody Map<String, String> statusUpdate) {
        String newStatus = statusUpdate.get("status");
        if (newStatus == null || newStatus.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        Payment updatedPayment = paymentService.updatePaymentStatus(paymentId, newStatus);
        if (updatedPayment != null) {
            return ResponseEntity.ok(updatedPayment);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{paymentId}")
    public ResponseEntity<Void> deletePayment(@PathVariable String paymentId) {
        boolean deleted = paymentService.deletePayment(paymentId);
        if (deleted) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
