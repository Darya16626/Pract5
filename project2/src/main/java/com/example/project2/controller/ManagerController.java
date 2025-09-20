package com.example.project2.controller;

import com.example.project2.entity.Product;
import com.example.project2.service.OrderService;
import com.example.project2.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/manager")
public class ManagerController {

    private final OrderService orderService;
    private final ProductService productService;

    public ManagerController(OrderService orderService, ProductService productService) {
        this.orderService = orderService;
        this.productService = productService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        // Список товаров для таблицы
        List<Product> products = productService.getAllProducts();
        model.addAttribute("products", products);

        // Подготовка списка названий и остатков для диаграммы
        List<String> productNames = products.stream()
                .map(Product::getName)
                .collect(Collectors.toList());

        List<Integer> productStocks = products.stream()
                .map(p -> Optional.ofNullable(p.getStock()).orElse(0))
                .collect(Collectors.toList());

        // Подсчет товаров по цветам
        Map<String, Long> colorCountMap = products.stream()
                .filter(p -> p.getColor() != null && !p.getColor().isEmpty())
                .collect(Collectors.groupingBy(Product::getColor, Collectors.counting()));

        List<String> productColors = new ArrayList<>(colorCountMap.keySet());
        List<Long> colorCounts = new ArrayList<>(colorCountMap.values());

        model.addAttribute("productNames", productNames);
        model.addAttribute("productStocks", productStocks);
        model.addAttribute("productColors", productColors);
        model.addAttribute("colorCounts", colorCounts);

        return "manager/dashboard";
    }
}
