package com.example.project2.repository;

import com.example.project2.entity.CartItem;
import com.example.project2.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByUser(User user);
    CartItem findByUserAndProduct(User user, com.example.project2.entity.Product product);
    CartItem findByUserAndProductId(User user, Long productId);
    void deleteByUser(User user);
    void deleteByUserAndProductId(User user, Long productId);
}
