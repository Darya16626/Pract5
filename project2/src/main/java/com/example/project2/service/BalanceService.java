package com.example.project2.service;

import com.example.project2.entity.TopUpTransaction;
import com.example.project2.entity.User;

import java.math.BigDecimal;
import java.util.List;

public interface BalanceService {
    BigDecimal getCurrentBalance(User user);
    List<TopUpTransaction> getTopUpHistory(User user);
    void topUpBalance(User user, BigDecimal amount);
}
