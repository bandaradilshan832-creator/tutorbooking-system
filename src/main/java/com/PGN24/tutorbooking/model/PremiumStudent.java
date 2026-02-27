package com.PGN24.tutorbooking.model;

import java.util.List;
import java.util.Objects;
import java.util.ArrayList;
import java.util.Arrays;

public class PremiumStudent extends Student {

    public static final String TYPE_IDENTIFIER = "PREMIUM";
    private double discountPercentage; // Example field for PremiumStudent

    public PremiumStudent() {
        super();
        this.studentTypeIdentifier = TYPE_IDENTIFIER;
        this.discountPercentage = 10.0;
    }

    public PremiumStudent(String studentId, String name, List<String> preferredSubjects, String availability, String learningPreference, double discountPercentage) {
        super(studentId, name, preferredSubjects, availability, learningPreference, TYPE_IDENTIFIER);
        this.discountPercentage = discountPercentage;
    }

    public double getDiscountPercentage() {
        return discountPercentage;
    }

    public void setDiscountPercentage(double discountPercentage) {
        this.discountPercentage = discountPercentage;
    }

    public static PremiumStudent fromStringParts(String[] parts) {

        if (parts.length >= 7 && TYPE_IDENTIFIER.equals(parts[5])) { // Check type
            List<String> preferredSubjects = new ArrayList<>();
            if (parts[2] != null && !parts[2].isEmpty()) {
                preferredSubjects.addAll(Arrays.asList(parts[2].split(";")));
            }
            double discount = 0.0;
            try {
                discount = Double.parseDouble(parts[6]);
            } catch (NumberFormatException e) {
                System.err.println("Invalid discount format for PremiumStudent: " + parts[6]);

            }
            return new PremiumStudent(parts[0], parts[1], preferredSubjects, parts[3], parts[4], discount);
        }
        return null;
    }
    @Override
    public String toString() {
        return String.join(",",
                super.toString(),
                String.valueOf(this.discountPercentage)
        );
    }

    @Override
    public String getMembershipType() {
        return "Premium Student (Enjoys " + discountPercentage + "% discount)";
    }
}