package com.PGN24.tutorbooking.model;

import java.util.Objects;

public class PublicReview extends Review {

    public static final String TYPE_IDENTIFIER = "PUBLIC";

    public PublicReview() {
        super();
        setReviewTypeIdentifier(TYPE_IDENTIFIER);
    }

    public PublicReview(String reviewId, String studentId, String tutorId, int rating, String comment, String reviewDate) {
        super(reviewId, studentId, tutorId, rating, comment, reviewDate, TYPE_IDENTIFIER);
    }

    @Override
    public String getDisplayDetails() {
        return "[Public] " + super.getDisplayDetails();
    }

    @Override
    public String toString() {
        return super.toString();
    }

    public static PublicReview fromStringParts(String[] parts) {
        if (parts.length == 7) {
            try {
                int rating = Integer.parseInt(parts[3]);

                return new PublicReview(parts[0], parts[1], parts[2], rating, parts[4].replace(";", ","), parts[5]);
            } catch (NumberFormatException e) {
                System.err.println("Invalid rating format in PublicReview CSV: " + parts[3]);
                return null;
            }
        }
        System.err.println("Invalid PublicReview CSV parts length: " + parts.length + " (Expected 7)");
        return null;
}
}