package com.example.project2.service;

import com.example.project2.entity.Product;
import com.example.project2.entity.User;
import com.example.project2.entity.CartItem;

import java.util.List;
import java.util.Set;

public interface CartService {
    void addProductToCart(User user, Product product, int quantity); // с количеством
    List<CartItem> getCartItemsWithQuantity(User user);
    void removeProductFromCart(User user, Long productId);
    void updateProductQuantity(User user, Long productId, int quantity);
    void clearCart(User user);
    Set<Product> getProductsInCart(User user);
}
