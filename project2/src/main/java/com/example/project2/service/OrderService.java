package com.example.project2.service;

import com.example.project2.entity.Order;
import com.example.project2.entity.Payment;

import java.util.List;

public interface OrderService {
    Order saveOrder(Order order);
    Payment savePayment(Payment payment);
    List<Order> getAllOrders();
}
