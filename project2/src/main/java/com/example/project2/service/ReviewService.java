package com.example.project2.service;

import com.example.project2.entity.Review;
import com.example.project2.entity.User;

import java.util.List;
import java.util.Optional;

public interface ReviewService {
    List<Review> getReviewsByProductId(Long productId);
    Review saveReview(Review review);
    void deleteReview(Long reviewId, String username); // удаление проверяет владельца
    Optional<Review> findById(Long id);
}
