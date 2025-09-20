package com.example.project2.service;

import com.example.project2.entity.Review;
import com.example.project2.entity.ReviewVote;
import com.example.project2.entity.User;

public interface ReviewVoteService {
    void likeReview(Review review, User user);
    void dislikeReview(Review review, User user);
    void removeVote(Review review, User user);
}
