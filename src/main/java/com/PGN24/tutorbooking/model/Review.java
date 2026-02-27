package com.PGN24.tutorbooking.model;
import java.util.Objects;

/**
 * Base class for reviews. Can be extended for different types of reviews.
 * Demonstrates Encapsulation for common review attributes.
 * Designed for Inheritance and Polymorphism.
 */
public class Review {

    private String reviewId;
    private String studentId;
    private String tutorId;
    private int rating;
    private String comment;
    private String reviewDate;
    private String reviewTypeIdentifier;

    public Review() {}

    public Review(String reviewId, String studentId, String tutorId, int rating, String comment, String reviewDate, String reviewTypeIdentifier) {
        this.reviewId = reviewId;
        this.studentId = studentId;
        this.tutorId = tutorId;
        this.rating = rating;
        this.comment = comment;
        this.reviewDate = reviewDate;
        this.reviewTypeIdentifier = reviewTypeIdentifier;
    }

    public String getReviewId() {
        return reviewId;
    }

    public void setReviewId(String reviewId) {
        this.reviewId = reviewId;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getTutorId() {
        return tutorId;
    }

    public void setTutorId(String tutorId) {
        this.tutorId = tutorId;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public String getReviewDate() {
        return reviewDate;
    }

    public void setReviewDate(String reviewDate) {
        this.reviewDate = reviewDate;
    }

    public String getReviewTypeIdentifier() {
        return reviewTypeIdentifier;
    }

    protected void setReviewTypeIdentifier(String reviewTypeIdentifier) {
        this.reviewTypeIdentifier = reviewTypeIdentifier;
    }

    public String getDisplayDetails() {
        return "Review by Student " + studentId + " for Tutor " + tutorId + ": " + rating + " stars. Comment: " + comment;
    }

    @Override
    public String toString() {
        return String.join(",",
                Objects.toString(reviewId, ""),
                Objects.toString(studentId, ""),
                Objects.toString(tutorId, ""),
                String.valueOf(rating),
                Objects.toString(comment, "").replace(",", ";"), // Replace commas in comment to avoid CSV issues
                Objects.toString(reviewDate, ""),
                Objects.toString(reviewTypeIdentifier, "PUBLIC") // Default if not set by subclass
        );
    }

    public static Review fromString(String csvLine) {
        if (csvLine == null || csvLine.isEmpty()) {
            return null;
        }
        String[] parts = csvLine.split(",", -1);

        if (parts.length >= 7) {
            try {
                int rating = Integer.parseInt(parts[3]);

                String typeIdentifier = parts[6];

                return new Review(parts[0], parts[1], parts[2], rating, parts[4].replace(";", ","), parts[5], typeIdentifier);
            } catch (NumberFormatException e) {
                System.err.println("Invalid rating format in review CSV: " + parts[3]);
                return null;
            }
        }
        System.err.println("Invalid review CSV line: " + csvLine + " (Expected at least 7 parts, got " + parts.length + ")");
        return null;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Review review = (Review) o;
        return Objects.equals(reviewId, review.reviewId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(reviewId);
    }
}
