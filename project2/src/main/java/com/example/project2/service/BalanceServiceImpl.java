package com.example.project2.service;

import com.example.project2.entity.TopUpTransaction;
import com.example.project2.entity.User;
import com.example.project2.repository.TopUpTransactionRepository;
import com.example.project2.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class BalanceServiceImpl implements BalanceService {

    private final TopUpTransactionRepository topUpTransactionRepository;
    private final UserRepository userRepository;

    public BalanceServiceImpl(TopUpTransactionRepository topUpTransactionRepository,
                              UserRepository userRepository) {
        this.topUpTransactionRepository = topUpTransactionRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getCurrentBalance(User user) {
        return topUpTransactionRepository.findByUserOrderByTransactionDateAsc(user)
                .stream()
                .map(TopUpTransaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TopUpTransaction> getTopUpHistory(User user) {
        return topUpTransactionRepository.findByUserOrderByTransactionDateAsc(user);
    }

    @Override
    public void topUpBalance(User user, BigDecimal amount) {
        BigDecimal currentBalance = getCurrentBalance(user);
        BigDecimal newBalance = currentBalance.add(amount);
        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Недостаточно средств на балансе");
        }
        TopUpTransaction tx = new TopUpTransaction();
        tx.setUser(user);
        tx.setAmount(amount); // положительное для пополнения, отрицательное для списания
        tx.setTransactionDate(LocalDateTime.now());
        topUpTransactionRepository.save(tx);
    }

}
