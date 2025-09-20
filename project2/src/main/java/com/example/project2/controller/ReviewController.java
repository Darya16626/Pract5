package com.example.project2.controller;

import com.example.project2.entity.Product;
import com.example.project2.entity.Review;
import com.example.project2.entity.User;
import com.example.project2.service.ProductService;
import com.example.project2.service.ReviewService;
import com.example.project2.service.ReviewVoteService;
import com.example.project2.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/reviews")
public class ReviewController {

    private final ReviewService reviewService;
    private final ReviewVoteService reviewVoteService;
    private final ProductService productService;
    private final UserService userService;

    public ReviewController(ReviewService reviewService, ReviewVoteService reviewVoteService,
                            ProductService productService, UserService userService) {
        this.reviewService = reviewService;
        this.reviewVoteService = reviewVoteService;
        this.productService = productService;
        this.userService = userService;
    }

    @PostMapping("/add")
    public String addReview(@Valid @ModelAttribute("newReview") Review newReview, BindingResult result,
                            @RequestParam("productId") Long productId,
                            @AuthenticationPrincipal UserDetails currentUser) {
        if (result.hasErrors()) {
            return "redirect:/products/" + productId;
        }
        Product product = productService.getProductById(productId).orElseThrow(() -> new IllegalArgumentException("Товар не найден"));
        User user = userService.findByUsername(currentUser.getUsername());

        newReview.setProduct(product);
        newReview.setUser(user);
        newReview.setCreatedAt(java.time.LocalDateTime.now());

        reviewService.saveReview(newReview);

        return "redirect:/products/" + productId;
    }

    @PostMapping("/{id}/delete")
    public String deleteReview(@PathVariable Long id, @AuthenticationPrincipal UserDetails currentUser) {
        Review review = reviewService.findById(id).orElseThrow(() -> new IllegalArgumentException("Отзыв не найден"));
        if (!review.getUser().getUsername().equals(currentUser.getUsername())) {
            throw new SecurityException("Нельзя удалять чужие отзывы");
        }
        Long productId = review.getProduct().getId();
        reviewService.deleteReview(id, currentUser.getUsername());
        return "redirect:/products/" + productId;
    }

    @PostMapping("/{id}/like")
    public String likeReview(@PathVariable Long id, @AuthenticationPrincipal UserDetails currentUser) {
        Review review = reviewService.findById(id).orElseThrow(() -> new IllegalArgumentException("Отзыв не найден"));
        User user = userService.findByUsername(currentUser.getUsername());
        reviewVoteService.likeReview(review, user);
        return "redirect:/products/" + review.getProduct().getId();
    }

    @PostMapping("/{id}/dislike")
    public String dislikeReview(@PathVariable Long id, @AuthenticationPrincipal UserDetails currentUser) {
        Review review = reviewService.findById(id).orElseThrow(() -> new IllegalArgumentException("Отзыв не найден"));
        User user = userService.findByUsername(currentUser.getUsername());
        reviewVoteService.dislikeReview(review, user);
        return "redirect:/products/" + review.getProduct().getId();
    }
}

