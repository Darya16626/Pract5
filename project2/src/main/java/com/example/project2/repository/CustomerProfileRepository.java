package com.example.project2.repository;

import com.example.project2.entity.CustomerProfile;
import com.example.project2.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerProfileRepository extends JpaRepository<CustomerProfile, Long> {
    CustomerProfile findByUser(User user);
}
