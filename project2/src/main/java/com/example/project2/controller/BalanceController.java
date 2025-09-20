package com.example.project2.controller;

import com.example.project2.entity.TopUpTransaction;
import com.example.project2.entity.User;
import com.example.project2.service.BalanceService;
import com.example.project2.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/balance")
public class BalanceController {

    private final BalanceService balanceService;
    private final UserService userService;

    public BalanceController(BalanceService balanceService, UserService userService) {
        this.balanceService = balanceService;
        this.userService = userService;
    }

    @GetMapping
    public String showBalance(@AuthenticationPrincipal UserDetails currentUser, Model model) {
        if (currentUser == null) {
            return "redirect:/login";
        }

        User user = userService.findByUsername(currentUser.getUsername());

        BigDecimal currentBalance = balanceService.getCurrentBalance(user);
        model.addAttribute("currentBalance", currentBalance);

        List<TopUpTransaction> history = balanceService.getTopUpHistory(user);
        // Преобразуем данные для диаграммы (даты и суммы)
        List<String> dates = history.stream()
                .map(tx -> tx.getTransactionDate().toLocalDate().toString())
                .collect(Collectors.toList());
        List<BigDecimal> amounts = history.stream()
                .map(TopUpTransaction::getAmount)
                .collect(Collectors.toList());

        model.addAttribute("topUpDates", dates);
        model.addAttribute("topUpAmounts", amounts);

        return "user/balance";  // путь к balance.html
    }

    @PostMapping("/top-up")
    public String topUpBalance(@AuthenticationPrincipal UserDetails currentUser,
                               @RequestParam BigDecimal amount,
                               Model model) {
        if (currentUser == null) {
            return "redirect:/login";
        }
        User user = userService.findByUsername(currentUser.getUsername());

        try {
            balanceService.topUpBalance(user, amount);
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return showBalance(currentUser, model);
        }

        return "redirect:/balance";
    }
}
