package com.example.project2.service;

import com.example.project2.dto.UserDTO;
import com.example.project2.entity.User;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.List;
import java.util.Optional;

public interface UserService extends UserDetailsService {
    User findByUsername(String username);

    // Новый метод для загрузки пользователя вместе с профилем клиента
    User findByUsernameWithProfile(String username);

    User registerNewUser(UserDTO userDTO, String roleName);

    User createUser(User user);

    Optional<User> getUserById(Long id);

    List<User> getAllUsers();

    User updateUser(Long id, User user);

    void deleteUser(Long id);
}
