package com.example.project2.controller;

import com.example.project2.entity.Product;
import com.example.project2.entity.Review;
import com.example.project2.entity.User;
import com.example.project2.service.CategoryService;
import com.example.project2.service.ProductService;
import com.example.project2.service.ReviewService;
import com.example.project2.service.ReviewVoteService;
import com.example.project2.service.UserService;
import com.example.project2.service.CartService;
import com.example.project2.service.FavoriteService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/products")
public class ClientProductController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final ReviewService reviewService;
    private final ReviewVoteService reviewVoteService;
    private final UserService userService;
    private final CartService cartService;
    private final FavoriteService favoriteService;

    private static final List<String> ALL_COLORS = Arrays.asList(
            "Красный", "Синий", "Фиолетовый", "Зелёный", "Жёлтый",
            "Оранжевый", "Чёрный", "Белый", "Розовый", "Коричневый"
    );

    public ClientProductController(ProductService productService,
                                   CategoryService categoryService,
                                   ReviewService reviewService,
                                   ReviewVoteService reviewVoteService,
                                   UserService userService,
                                   CartService cartService,
                                   FavoriteService favoriteService) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.reviewService = reviewService;
        this.reviewVoteService = reviewVoteService;
        this.userService = userService;
        this.cartService = cartService;
        this.favoriteService = favoriteService;
    }

    @GetMapping
    public String listProducts(Model model,
                               @RequestParam(required = false) Long categoryId,
                               @RequestParam(required = false) BigDecimal minPrice,
                               @RequestParam(required = false) BigDecimal maxPrice,
                               @RequestParam(required = false) String color,
                               @RequestParam(required = false) String keyword) {
        List<Product> products = productService.getAllProducts();
        if (keyword != null && !keyword.trim().isEmpty()) {
            String kwLower = keyword.trim().toLowerCase();
            products = products.stream()
                    .filter(p -> p.getName() != null && p.getName().toLowerCase().contains(kwLower))
                    .collect(Collectors.toList());
        }
        if (categoryId != null) {
            products = products.stream()
                    .filter(p -> p.getCategory() != null && p.getCategory().getId().equals(categoryId))
                    .collect(Collectors.toList());
        }
        if (minPrice != null) {
            products = products.stream()
                    .filter(p -> p.getPrice() != null && p.getPrice().compareTo(minPrice) >= 0)
                    .collect(Collectors.toList());
        }
        if (maxPrice != null) {
            products = products.stream()
                    .filter(p -> p.getPrice() != null && p.getPrice().compareTo(maxPrice) <= 0)
                    .collect(Collectors.toList());
        }
        if (color != null && !color.isEmpty()) {
            String cLower = color.toLowerCase();
            products = products.stream()
                    .filter(p -> p.getColor() != null && p.getColor().toLowerCase().equals(cLower))
                    .collect(Collectors.toList());
        }
        model.addAttribute("products", products);
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("colors", ALL_COLORS);
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("selectedColor", color);
        model.addAttribute("keyword", keyword);
        return "user/products";
    }

    @GetMapping("/{id}")
    public String viewProductDetails(@PathVariable Long id, Model model, @AuthenticationPrincipal UserDetails currentUser) {
        Product product = productService.getProductById(id)
                .orElseThrow(() -> new IllegalArgumentException("Товар не найден: " + id));
        List<Review> reviews = reviewService.getReviewsByProductId(id);
        double averageRating = product.getAverageRating();
        model.addAttribute("product", product);
        model.addAttribute("reviews", reviews);
        model.addAttribute("averageRating", averageRating);
        model.addAttribute("loggedUser", currentUser);
        model.addAttribute("newReview", new Review());
        return "user/product-details";
    }

    @PostMapping("/{id}/reviews")
    public String addReview(@PathVariable Long id,
                            @ModelAttribute("newReview") Review newReview,
                            @AuthenticationPrincipal UserDetails currentUser) {
        if (currentUser == null) {
            return "redirect:/login";
        }
        Product product = productService.getProductById(id)
                .orElseThrow(() -> new IllegalArgumentException("Товар не найден: " + id));
        newReview.setProduct(product);
        User user = userService.findByUsername(currentUser.getUsername());
        newReview.setUser(user);
        newReview.setCreatedAt(java.time.LocalDateTime.now());
        reviewService.saveReview(newReview);
        return "redirect:/products/" + id;
    }

    @PostMapping("/{id}/add-to-cart")
    public String addToCart(@PathVariable Long id, @AuthenticationPrincipal UserDetails currentUser) {
        if(currentUser == null) {
            return "redirect:/login";
        }
        Product product = productService.getProductById(id)
                .orElseThrow(() -> new IllegalArgumentException("Товар не найден: " + id));
        User user = userService.findByUsername(currentUser.getUsername());
        cartService.addProductToCart(user, product, 1); // Передаем 3 аргумента, количество = 1 по умолчанию
        return "redirect:/products";
    }

    @PostMapping("/{id}/add-to-favorites")
    public String addToFavorites(@PathVariable Long id, @AuthenticationPrincipal UserDetails currentUser) {
        if (currentUser == null) {
            return "redirect:/login";
        }
        Product product = productService.getProductById(id)
                .orElseThrow(() -> new IllegalArgumentException("Товар не найден: " + id));
        User user = userService.findByUsername(currentUser.getUsername());
        favoriteService.addProductToFavorites(user, product);
        return "redirect:/products";
    }
}




