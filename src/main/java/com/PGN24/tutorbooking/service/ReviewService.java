package com.PGN24.tutorbooking.service;

import com.PGN24.tutorbooking.model.Review;
import com.PGN24.tutorbooking.model.PublicReview;
import com.PGN24.tutorbooking.model.VerifiedReview;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.Objects;
import java.util.ArrayList;

@Service
public class ReviewService {
    private static final String REVIEW_FILE = "reviews.txt";
    private final FileService fileService;

    public ReviewService() {
        this.fileService = new FileService();
    }

    public Review createReview(Review review) {
        if (review.getStudentId() == null || review.getStudentId().trim().isEmpty() ||
                review.getTutorId() == null || review.getTutorId().trim().isEmpty() ||
                review.getRating() < 1 || review.getRating() > 5) {
            System.err.println("Review creation failed: Student ID, Tutor ID, and a valid rating (1-5) are required.");
            return null;
        }

        if (review.getReviewId() == null || review.getReviewId().trim().isEmpty()) {
            review.setReviewId("review-" + UUID.randomUUID().toString());
        }
        if (review.getReviewDate() == null || review.getReviewDate().trim().isEmpty()){
            review.setReviewDate(new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));
        }

        fileService.appendToFile(REVIEW_FILE, review.toString());
        return review;
    }
    public Optional<Review> getReviewById(String reviewId) {
        if (reviewId == null || reviewId.trim().isEmpty()) {
            return Optional.empty();
        }
        return fileService.readFile(REVIEW_FILE).stream()
                .map(this::parseReviewFromString) // Polymorphic parsing
                .filter(Objects::nonNull)
                .filter(r -> reviewId.equals(r.getReviewId()))
                .findFirst();
    }

    public List<Review> getAllReviews() {
        return fileService.readFile(REVIEW_FILE).stream()
                .map(this::parseReviewFromString)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    public List<Review> getReviewsByTutorId(String tutorId) {
        if (tutorId == null || tutorId.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return fileService.readFile(REVIEW_FILE).stream()
                .map(this::parseReviewFromString)
                .filter(Objects::nonNull)
                .filter(r -> tutorId.equals(r.getTutorId()))
                .collect(Collectors.toList());
    }

    public List<Review> getReviewsByStudentId(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return fileService.readFile(REVIEW_FILE).stream()
                .map(this::parseReviewFromString)
                .filter(Objects::nonNull)
                .filter(r -> studentId.equals(r.getStudentId()))
                .collect(Collectors.toList());
    }
    public Review updateReview(String reviewId, Review updatedReviewDetails) {
        Optional<Review> existingReviewOpt = getReviewById(reviewId);
        if (existingReviewOpt.isEmpty()) {
            System.err.println("Update failed: Review with ID '" + reviewId + "' not found.");
            return null;
        }

        Review existingReview = existingReviewOpt.get();
        if (!existingReview.getReviewTypeIdentifier().equals(updatedReviewDetails.getReviewTypeIdentifier())) {
            System.err.println("Update failed: Review type cannot be changed.");
            return null;
        }

        String oldReviewString = existingReview.toString();

        if (updatedReviewDetails.getRating() >= 1 && updatedReviewDetails.getRating() <= 5) {
            existingReview.setRating(updatedReviewDetails.getRating());
        }
        if (updatedReviewDetails.getComment() != null) {
            existingReview.setComment(updatedReviewDetails.getComment());
        }
        existingReview.setReviewDate(new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));

        if (existingReview instanceof VerifiedReview && updatedReviewDetails instanceof VerifiedReview) {
            VerifiedReview existingVerified = (VerifiedReview) existingReview;
            VerifiedReview updatedVerified = (VerifiedReview) updatedReviewDetails;
            existingVerified.setVerifiedByAdmin(updatedVerified.isVerifiedByAdmin());
            existingVerified.setAdminVerifierId(updatedVerified.getAdminVerifierId());
        }

        fileService.updateLineInFile(REVIEW_FILE, oldReviewString, existingReview.toString());
        return existingReview;
    }
    public boolean deleteReview(String reviewId) {
        Optional<Review> reviewOpt = getReviewById(reviewId);
        if (reviewOpt.isPresent()) {
            fileService.deleteLineFromFile(REVIEW_FILE, reviewOpt.get().toString());

            return true;
        }
        System.err.println("Deletion failed: Review with ID '" + reviewId + "' not found.");
        return false;
    }

    private Review parseReviewFromString(String csvLine) {
        if (csvLine == null || csvLine.isEmpty()) {
            return null;
        }
        String[] parts = csvLine.split(",", -1);

        if (parts.length < 7) {
            System.err.println("Invalid review CSV line (too few parts): " + csvLine);
            return null;
        }
        String typeIdentifier = parts[6];

        if (PublicReview.TYPE_IDENTIFIER.equals(typeIdentifier)) {
            return PublicReview.fromStringParts(parts);
        } else if (VerifiedReview.TYPE_IDENTIFIER.equals(typeIdentifier)) {
            return VerifiedReview.fromStringParts(parts);
        } else {

            System.err.println("Unknown review type identifier in CSV: " + typeIdentifier + " in line: " + csvLine);

            return null;
        }
    }
}

