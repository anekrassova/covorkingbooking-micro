package org.example.reviewservice.service;

import org.example.reviewservice.entity.Review;
import org.example.reviewservice.feign.UserClient;
import org.example.reviewservice.repository.ReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReviewService {
    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private UserClient userClient;

    private Long getUserIdFromToken(String token) {
        return userClient.getUserIdFromToken(token);
    }

    public Review addReview(String token, Long locationId, int rating, String comment) {
        Long userId = getUserIdFromToken(token);


        if (reviewRepository.existsByUserIdAndLocationId(userId, locationId)) {
            throw new RuntimeException("Вы уже оставили отзыв для этой локации.");
        }

        Review review = new Review();
        review.setUserId(userId);
        review.setLocationId(locationId);
        review.setRating(rating);
        review.setComment(comment);

        return reviewRepository.save(review);
    }

    public void deleteReview(Long reviewId, String token) {
        Long userId = getUserIdFromToken(token);

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Отзыв не найден"));

        if (!review.getUserId().equals(userId)) {
            throw new RuntimeException("Вы можете удалить только свой отзыв.");
        }

        reviewRepository.delete(review);
    }

    public List<Review> getUserReviews(String token) {
        Long userId = getUserIdFromToken(token);

        return reviewRepository.findAllByUserId(userId);
    }
}
