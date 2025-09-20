package com.example.project2.repository;

import com.example.project2.entity.TopUpTransaction;
import com.example.project2.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TopUpTransactionRepository extends JpaRepository<TopUpTransaction, Long> {
    List<TopUpTransaction> findByUserOrderByTransactionDateAsc(User user);
}
