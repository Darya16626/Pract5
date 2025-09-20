package com.example.project2.service;

import com.example.project2.entity.Product;
import com.example.project2.entity.User;
import java.util.Set;

public interface FavoriteService {
    void addProductToFavorites(User user, Product product);
    Set<Product> getFavoriteProducts(User user);
    void removeProductFromFavorites(User user, Long productId);
}