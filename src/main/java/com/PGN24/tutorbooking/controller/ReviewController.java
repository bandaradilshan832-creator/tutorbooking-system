package com.PGN24.tutorbooking.controller;

import com.PGN24.tutorbooking.model.Review;
import com.PGN24.tutorbooking.model.PublicReview;     // For request body mapping if needed
import com.PGN24.tutorbooking.model.VerifiedReview; // For request body mapping if needed
import com.PGN24.tutorbooking.service.ReviewService;
// Make sure TutorService is available if needed for updating tutor ratings
// import com.tutorbooking.service.TutorService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    @Autowired
    public ReviewController(ReviewService reviewService /*, TutorService tutorService */) {
        this.reviewService = reviewService;

    }
    @PostMapping
    public ResponseEntity<Review> createReview(@RequestBody Map<String, Object> reviewDetails) {
        String reviewType = (String) reviewDetails.get("reviewType");
        if (reviewType == null) {

            reviewType = PublicReview.TYPE_IDENTIFIER;
        }

        Review reviewToCreate = null;
        String reviewId = (String) reviewDetails.getOrDefault("reviewId", null);
        String studentId = (String) reviewDetails.get("studentId");
        String tutorId = (String) reviewDetails.get("tutorId");

        int rating = 0;
        Object ratingObj = reviewDetails.get("rating");
        if (ratingObj instanceof Number) {
            rating = ((Number) ratingObj).intValue();
        } else {
            return ResponseEntity.badRequest().body(null);
        }

        String comment = (String) reviewDetails.get("comment");
        String reviewDate = (String) reviewDetails.getOrDefault("reviewDate", null);


        if (PublicReview.TYPE_IDENTIFIER.equalsIgnoreCase(reviewType)) {
            reviewToCreate = new PublicReview(reviewId, studentId, tutorId, rating, comment, reviewDate);
        } else if (VerifiedReview.TYPE_IDENTIFIER.equalsIgnoreCase(reviewType)) {
            boolean isVerified = (Boolean) reviewDetails.getOrDefault("isVerifiedByAdmin", false);
            String adminVerifierId = (String) reviewDetails.get("adminVerifierId");
            reviewToCreate = new VerifiedReview(reviewId, studentId, tutorId, rating, comment, reviewDate, isVerified, adminVerifierId);
        } else {
            return ResponseEntity.badRequest().body(null);
        }

        Review createdReview = reviewService.createReview(reviewToCreate);
        if (createdReview != null) {

            return ResponseEntity.status(HttpStatus.CREATED).body(createdReview);
        }
        return ResponseEntity.badRequest().build();
    }

    @GetMapping("/{reviewId}")
    public ResponseEntity<Review> getReviewById(@PathVariable String reviewId) {
        Optional<Review> reviewOpt = reviewService.getReviewById(reviewId);
        return reviewOpt.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<Review>> getAllReviews() {
        List<Review> reviews = reviewService.getAllReviews();
        return ResponseEntity.ok(reviews);
    }

    @GetMapping("/tutor/{tutorId}")
    public ResponseEntity<List<Review>> getReviewsByTutorId(@PathVariable String tutorId) {
        List<Review> reviews = reviewService.getReviewsByTutorId(tutorId);
        return ResponseEntity.ok(reviews);
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Review>> getReviewsByStudentId(@PathVariable String studentId) {
        List<Review> reviews = reviewService.getReviewsByStudentId(studentId);
        return ResponseEntity.ok(reviews);
    }

    @PutMapping("/{reviewId}")
    public ResponseEntity<Review> updateReview(@PathVariable String reviewId, @RequestBody Review reviewDetails) {

        Optional<Review> existingReviewOpt = reviewService.getReviewById(reviewId);
        if (existingReviewOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        reviewDetails.setReviewId(reviewId);

        Review updatedReview = reviewService.updateReview(reviewId, reviewDetails);

        if (updatedReview != null) {

            return ResponseEntity.ok(updatedReview);
        }
        return ResponseEntity.badRequest().build();
    }

    @DeleteMapping("/{reviewId}")
    public ResponseEntity<Void> deleteReview(@PathVariable String reviewId) {

        boolean deleted = reviewService.deleteReview(reviewId);
        if (deleted) {

            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
