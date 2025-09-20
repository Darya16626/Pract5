package com.example.project2.service;

import com.example.project2.entity.Product;
import com.example.project2.entity.User;
import com.example.project2.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Service
@Transactional
public class FavoriteServiceImpl implements FavoriteService {

    private final UserRepository userRepository;

    public FavoriteServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void addProductToFavorites(User user, Product product) {
        if (user.getFavoriteProducts() == null) {
            user.setFavoriteProducts(new HashSet<>());
        }
        user.getFavoriteProducts().add(product);
        userRepository.save(user);
    }
    @Override
    public void removeProductFromFavorites(User user, Long productId) {
        if (user.getFavoriteProducts() != null) {
            user.getFavoriteProducts().removeIf(product -> product.getId().equals(productId));
            userRepository.save(user);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Set<Product> getFavoriteProducts(User user) {
        Set<Product> favorites = user.getFavoriteProducts();
        return favorites == null ? Collections.emptySet() : favorites;
    }
}

