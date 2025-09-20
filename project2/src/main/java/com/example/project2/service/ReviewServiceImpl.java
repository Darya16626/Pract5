package com.example.project2.service;

import com.example.project2.entity.Review;
import com.example.project2.entity.User;
import com.example.project2.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserService userService;

    public ReviewServiceImpl(ReviewRepository reviewRepository, UserService userService) {
        this.reviewRepository = reviewRepository;
        this.userService = userService;
    }

    @Override
    public List<Review> getReviewsByProductId(Long productId) {
        return reviewRepository.findByProductId(productId);
    }

    @Override
    public Review saveReview(Review review) {
        return reviewRepository.save(review);
    }

    @Override
    @Transactional
    public void deleteReview(Long reviewId, String username) {
        Optional<Review> opt = reviewRepository.findById(reviewId);
        if (opt.isPresent()) {
            Review review = opt.get();
            if (review.getUser().getUsername().equals(username)) {
                reviewRepository.delete(review);
            } else {
                throw new SecurityException("Можно удалять только свои отзывы");
            }
        }
    }

    @Override
    public Optional<Review> findById(Long id) {
        return reviewRepository.findById(id);
    }
}
