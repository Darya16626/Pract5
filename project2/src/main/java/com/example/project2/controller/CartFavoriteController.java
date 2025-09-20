package com.example.project2.controller;

import com.example.project2.entity.CartItem;
import com.example.project2.entity.Product;
import com.example.project2.entity.User;
import com.example.project2.service.BalanceService;
import com.example.project2.service.CartService;
import com.example.project2.service.FavoriteService;
import com.example.project2.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@Controller
public class CartFavoriteController {

    private final CartService cartService;
    private final FavoriteService favoriteService;
    private final UserService userService;
    private final BalanceService balanceService;

    public CartFavoriteController(CartService cartService, FavoriteService favoriteService, UserService userService, BalanceService balanceService) {
        this.cartService = cartService;
        this.favoriteService = favoriteService;
        this.userService = userService;
        this.balanceService = balanceService;
    }

    @GetMapping("/cart")
    public String viewCart(@AuthenticationPrincipal UserDetails currentUser, Model model) {
        if (currentUser == null) {
            return "redirect:/login";
        }
        User user = userService.findByUsername(currentUser.getUsername());
        List<CartItem> cartItems = cartService.getCartItemsWithQuantity(user);
        BigDecimal currentBalance = balanceService.getCurrentBalance(user);

        // Подсчёт общей суммы с учётом количества
        BigDecimal totalPrice = cartItems.stream()
                .map(item -> item.getProduct().getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("cartItems", cartItems);
        model.addAttribute("currentBalance", currentBalance);
        model.addAttribute("totalPrice", totalPrice);
        model.addAttribute("errorMessage", null); // или ваша логика ошибок
        return "user/cart";
    }



    @PostMapping("/cart/update-quantity")
    public String updateCartQuantity(@AuthenticationPrincipal UserDetails currentUser,
                                     @RequestParam Long productId,
                                     @RequestParam int quantity) {
        if (currentUser == null) {
            return "redirect:/login";
        }
        User user = userService.findByUsername(currentUser.getUsername());
        cartService.updateProductQuantity(user, productId, quantity);
        return "redirect:/cart";
    }


    @PostMapping("/cart/remove")
    public String removeFromCart(@AuthenticationPrincipal UserDetails currentUser,
                                 @RequestParam Long productId) {
        if (currentUser == null) {
            return "redirect:/login";
        }
        User user = userService.findByUsername(currentUser.getUsername());
        cartService.removeProductFromCart(user, productId);
        return "redirect:/cart";
    }

    @GetMapping("/favorites")
    public String viewFavorites(@AuthenticationPrincipal UserDetails currentUser, Model model) {
        if (currentUser == null) {
            return "redirect:/login";
        }
        User user = userService.findByUsername(currentUser.getUsername());
        Set<Product> favoriteProducts = favoriteService.getFavoriteProducts(user);
        model.addAttribute("favoriteProducts", favoriteProducts);
        return "user/favorites";
    }

    @PostMapping("/favorites/remove")
    public String removeFromFavorites(@AuthenticationPrincipal UserDetails currentUser,
                                      @RequestParam Long productId) {
        if (currentUser == null) {
            return "redirect:/login";
        }
        User user = userService.findByUsername(currentUser.getUsername());
        favoriteService.removeProductFromFavorites(user, productId);
        return "redirect:/favorites";
    }
}


