package org.example.reviewservice.controller;

import org.example.reviewservice.entity.Review;
import org.example.reviewservice.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/reviews")
public class ReviewController {
    @Autowired
    private ReviewService reviewService;

    @PostMapping("/add")
    public ResponseEntity<?> addReview(@RequestHeader("Authorization") String token, @RequestBody Map<String, String> request) {
        try {
            Long locationId = Long.parseLong(request.get("locationId"));
            int rating = Integer.parseInt(request.get("rating"));
            String comment = request.get("comment");

            Review review = reviewService.addReview(token, locationId, rating, comment);
            return ResponseEntity.ok(review);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/delete/{reviewId}")
    public ResponseEntity<?> deleteReview(@RequestHeader("Authorization") String token, @PathVariable Long reviewId) {
        try {
            reviewService.deleteReview(reviewId, token);
            return ResponseEntity.ok("Отзыв успешно удален.");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/my")
    public ResponseEntity<?> getMyReviews(@RequestHeader("Authorization") String token) {
        try {
            return ResponseEntity.ok(reviewService.getUserReviews(token));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
