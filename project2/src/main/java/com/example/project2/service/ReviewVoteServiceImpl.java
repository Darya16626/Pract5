package com.example.project2.service;

import com.example.project2.entity.Review;
import com.example.project2.entity.ReviewVote;
import com.example.project2.entity.User;
import com.example.project2.repository.ReviewVoteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class ReviewVoteServiceImpl implements ReviewVoteService {

    private final ReviewVoteRepository reviewVoteRepository;

    public ReviewVoteServiceImpl(ReviewVoteRepository reviewVoteRepository) {
        this.reviewVoteRepository = reviewVoteRepository;
    }

    @Override
    @Transactional
    public void likeReview(Review review, User user) {
        Optional<ReviewVote> existing = reviewVoteRepository.findByReviewAndUser(review, user);
        if (existing.isPresent()) {
            ReviewVote vote = existing.get();
            if (!vote.isLike()) {
                vote.setLike(true);
                reviewVoteRepository.save(vote);
            } else {
                reviewVoteRepository.delete(vote);
            }
        } else {
            ReviewVote vote = new ReviewVote();
            vote.setReview(review);
            vote.setUser(user);
            vote.setLike(true);
            reviewVoteRepository.save(vote);
        }
    }

    @Override
    @Transactional
    public void dislikeReview(Review review, User user) {
        Optional<ReviewVote> existing = reviewVoteRepository.findByReviewAndUser(review, user);
        if (existing.isPresent()) {
            ReviewVote vote = existing.get();
            if (vote.isLike()) {
                vote.setLike(false);
                reviewVoteRepository.save(vote);
            } else {
                reviewVoteRepository.delete(vote);
            }
        } else {
            ReviewVote vote = new ReviewVote();
            vote.setReview(review);
            vote.setUser(user);
            vote.setLike(false);
            reviewVoteRepository.save(vote);
        }
    }

    @Override
    @Transactional
    public void removeVote(Review review, User user) {
        reviewVoteRepository.findByReviewAndUser(review, user).ifPresent(reviewVoteRepository::delete);
    }
}
