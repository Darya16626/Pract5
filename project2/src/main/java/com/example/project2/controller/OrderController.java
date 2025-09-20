package com.example.project2.controller;

import com.example.project2.entity.*;
import com.example.project2.service.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Controller
public class OrderController {
    private final CartService cartService;
    private final UserService userService;
    private final OrderService orderService;
    private final BalanceService balanceService;
    private final ProductService productService;
    private final CustomerProfileService customerProfileService;

    public OrderController(CartService cartService,
                           UserService userService,
                           OrderService orderService,
                           BalanceService balanceService,
                           ProductService productService,
                           CustomerProfileService customerProfileService) {
        this.cartService = cartService;
        this.userService = userService;
        this.orderService = orderService;
        this.balanceService = balanceService;
        this.productService = productService;
        this.customerProfileService = customerProfileService;
    }

    @PostMapping("/order/checkout")
    public String checkout(@AuthenticationPrincipal UserDetails currentUser, Model model) {
        if (currentUser == null) {
            return "redirect:/login";
        }

        User user = userService.findByUsername(currentUser.getUsername());
        if (user == null) {
            model.addAttribute("errorMessage", "Пользователь не найден.");
            return "user/cart";
        }

        CustomerProfile profile = customerProfileService.findByUser(user);
        if (profile == null) {
            model.addAttribute("errorMessage", "Профиль клиента не найден. Пожалуйста, создайте профиль.");
            return "user/cart";
        }

        List<CartItem> cartItems = cartService.getCartItemsWithQuantity(user);
        if (cartItems.isEmpty()) {
            model.addAttribute("errorMessage", "Корзина пуста");
            return "user/cart";
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (CartItem item : cartItems) {
            Product product = item.getProduct();
            int quantity = item.getQuantity();
            if (product.getStock() < quantity) {
                model.addAttribute("errorMessage", "Недостаточно товара на складе: " + product.getName());
                return "user/cart";
            }
            totalAmount = totalAmount.add(product.getPrice().multiply(BigDecimal.valueOf(quantity)));
        }

        BigDecimal currentBalance = balanceService.getCurrentBalance(user);
        if (currentBalance.compareTo(totalAmount) < 0) {
            model.addAttribute("errorMessage", "Недостаточно средств на балансе");
            return "user/cart";
        }

        Order order = new Order();
        order.setCustomerProfile(profile);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus("NEW");

        Set<OrderItem> orderItems = new HashSet<>();
        for (CartItem item : cartItems) {
            Product product = item.getProduct();
            int quantity = item.getQuantity();
            product.setStock(product.getStock() - quantity);
            productService.saveProduct(product);

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(quantity);
            orderItem.setPrice(product.getPrice());
            orderItems.add(orderItem);
        }

        order.setOrderItems(orderItems);
        order.setTotalAmount(totalAmount);
        orderService.saveOrder(order);

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setAmount(totalAmount);
        payment.setPaymentMethod("balance");
        payment.setPaymentDate(LocalDateTime.now());
        orderService.savePayment(payment);

        balanceService.topUpBalance(user, totalAmount.negate());
        cartService.clearCart(user);

        // Перенаправляем пользователя на страницу подтверждения заказа по id
        return "redirect:/order/confirmation/" + order.getId();
    }

    // Метод для отображения страницы с подтверждением заказа и деталями
    @GetMapping("/order/confirmation/{orderId}")
    public String orderConfirmation(@PathVariable Long orderId,
                                    @AuthenticationPrincipal UserDetails currentUser,
                                    Model model) {
        if (currentUser == null) {
            return "redirect:/login";
        }

        Order order = orderService.getAllOrders().stream()
                .filter(o -> o.getId().equals(orderId))
                .findFirst()
                .orElse(null);

        if (order == null) {
            model.addAttribute("errorMessage", "Заказ не найден");
            return "user/orderConfirmation";
        }

        // Проверяем, что текущий пользователь является владельцем этого заказа
        if (!order.getCustomerProfile().getUser().getUsername().equals(currentUser.getUsername())) {
            model.addAttribute("errorMessage", "Доступ запрещен");
            return "user/orderConfirmation";
        }

        model.addAttribute("order", order);
        model.addAttribute("customerLogin", currentUser.getUsername());

        return "user/orderConfirmation";
    }
}
