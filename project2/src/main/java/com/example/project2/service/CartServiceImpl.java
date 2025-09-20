package com.example.project2.service;

import com.example.project2.entity.CartItem;
import com.example.project2.entity.Product;
import com.example.project2.entity.User;
import com.example.project2.repository.CartItemRepository;
import com.example.project2.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class CartServiceImpl implements CartService {

    private final UserRepository userRepository;
    private final CartItemRepository cartItemRepository;

    public CartServiceImpl(UserRepository userRepository, CartItemRepository cartItemRepository) {
        this.userRepository = userRepository;
        this.cartItemRepository = cartItemRepository;
    }

    @Override
    public void addProductToCart(User user, Product product, int quantity) {
        CartItem existingItem = cartItemRepository.findByUserAndProduct(user, product);
        if (existingItem != null) {
            existingItem.setQuantity(existingItem.getQuantity() + quantity);
            cartItemRepository.save(existingItem);
        } else {
            CartItem newItem = new CartItem();
            newItem.setUser(user);
            newItem.setProduct(product);
            newItem.setQuantity(quantity);
            cartItemRepository.save(newItem);
        }
    }

    @Override
    public List<CartItem> getCartItemsWithQuantity(User user) {
        return cartItemRepository.findByUser(user);
    }

    @Override
    public void removeProductFromCart(User user, Long productId) {
        cartItemRepository.deleteByUserAndProductId(user, productId);
    }

    @Override
    public void updateProductQuantity(User user, Long productId, int quantity) {
        CartItem item = cartItemRepository.findByUserAndProductId(user, productId);
        if (item != null) {
            if(quantity > 0) {
                item.setQuantity(quantity);
                cartItemRepository.save(item);
            } else {
                cartItemRepository.delete(item);
            }
        }
    }

    @Override
    public void clearCart(User user) {
        cartItemRepository.deleteByUser(user);
    }

    @Override
    public Set<Product> getProductsInCart(User user) {
        List<CartItem> items = cartItemRepository.findByUser(user);
        if(items == null || items.isEmpty()) {
            return Collections.emptySet();
        }
        Set<Product> products = new HashSet<>();
        for(CartItem item : items) {
            products.add(item.getProduct());
        }
        return products;
    }
}

