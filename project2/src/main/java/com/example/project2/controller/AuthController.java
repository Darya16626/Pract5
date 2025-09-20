package com.example.project2.controller;

import com.example.project2.dto.UserDTO;
import com.example.project2.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String registrationForm(Model model) {
        // Важно: добавляем в модель объект userDto, на который ссылается форма
        model.addAttribute("userDto", new UserDTO());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("userDto") UserDTO userDto,
                               BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            return "register";
        }
        try {
            userService.registerNewUser(userDto, "ROLE_USER");
        } catch (RuntimeException e) {
            model.addAttribute("registrationError", e.getMessage());
            return "register";
        }
        return "redirect:/login?registered=true";
    }

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String error,
                            @RequestParam(required = false) String logout,
                            @RequestParam(required = false) String registered,
                            @RequestParam(required = false) String timeout,
                            Model model) {
        if (error != null) {
            model.addAttribute("loginError", "Неверное имя пользователя или пароль");
        }
        if (logout != null) {
            model.addAttribute("logoutMsg", "Вы вышли из системы");
        }
        if (registered != null) {
            model.addAttribute("regMsg", "Регистрация прошла успешно. Пожалуйста, войдите.");
        }
        if (timeout != null) {
            model.addAttribute("timeoutMsg", "Сессия истекла, пожалуйста войдите заново.");
        }
        return "login";
    }

    @GetMapping("/default")
    public String postLoginRedirect(Authentication authentication) {
        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return "redirect:/admin/dashboard";
        } else if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_MANAGER"))) {
            // Менеджеры перенаправлены на /manager/dashboard
            return "redirect:/manager/dashboard";
        } else if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_USER"))) {
            return "redirect:/user/dashboard";
        } else {
            return "redirect:/login?accessDenied=true";
        }
    }
}

