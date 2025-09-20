package com.example.project2.controller;

import com.example.project2.entity.User;
import com.example.project2.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/clients")
public class AdminClientController {

    private final UserService userService;

    public AdminClientController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String listClients(Model model) {
        List<User> clients = userService.getAllUsers()
                .stream()
                .filter(user -> user.getRoles().stream()
                        .noneMatch(role -> role.getName().equals("ROLE_ADMIN") || role.getName().equals("ROLE_MANAGER")))
                .collect(Collectors.toList());
        model.addAttribute("clients", clients);
        return "admin/clients";
    }

    @GetMapping("/new")
    public String newClientForm(Model model) {
        model.addAttribute("user", new User());
        return "admin/client-form";
    }

    @PostMapping("/new")
    public String saveNewClient(@Valid @ModelAttribute("user") User user,
                                BindingResult bindingResult,
                                Model model) {
        if (bindingResult.hasErrors()) {
            return "admin/client-form";
        }
        userService.createUser(user);
        return "redirect:/admin/clients";
    }

    @GetMapping("/edit/{id}")
    public String editClientForm(@PathVariable Long id, Model model) {
        User user = userService.getUserById(id)
                .orElseThrow(() -> new IllegalArgumentException("Неверный ID клиента:" + id));
        model.addAttribute("user", user);
        return "admin/client-form";
    }

    @PostMapping("/edit/{id}")
    public String updateClient(@PathVariable Long id,
                               @Valid @ModelAttribute("user") User user,
                               BindingResult bindingResult,
                               Model model) {
        if (bindingResult.hasErrors()) {
            return "admin/client-form";
        }
        userService.updateUser(id, user);
        return "redirect:/admin/clients";
    }

    @PostMapping("/delete/{id}")
    public String deleteClient(@PathVariable Long id) {
        userService.deleteUser(id);
        return "redirect:/admin/clients";
    }
}
