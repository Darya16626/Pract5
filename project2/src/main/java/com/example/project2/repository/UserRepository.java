package com.example.project2.repository;

import com.example.project2.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    // Новый метод с fetch join для загрузки CustomerProfile вместе с User
    @Query("select u from User u left join fetch u.customerProfile where u.username = :username")
    Optional<User> findByUsernameWithCustomerProfile(@Param("username") String username);
}
