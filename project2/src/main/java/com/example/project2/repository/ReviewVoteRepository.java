package com.example.project2.repository;

import com.example.project2.entity.ReviewVote;
import com.example.project2.entity.User;
import com.example.project2.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReviewVoteRepository extends JpaRepository<ReviewVote, Long> {
    Optional<ReviewVote> findByReviewAndUser(Review review, User user);
}
