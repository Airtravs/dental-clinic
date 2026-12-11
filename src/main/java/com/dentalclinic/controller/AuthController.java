package com.dentalclinic.controller;

import com.dentalclinic.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import java.time.LocalDate;
import org.springframework.security.core.Authentication;

@Controller
/** Общедоступные формы входа и регистрации. */
public class AuthController {
    private final UserService users;

    public AuthController(UserService u) {
        users = u;
    }

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String register(Model m, Authentication auth) {
        if (auth != null && auth.isAuthenticated()) return "redirect:/";
        m.addAttribute("registration", true);
        return "auth/register";
    }

    @PostMapping("/register")
    public String create(
            @RequestParam String fullName,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String phone,
            @RequestParam LocalDate birthDate,
            Authentication auth) {
        if (auth != null && auth.isAuthenticated()) return "redirect:/";
        users.register(fullName, email, password, phone, birthDate, false);
        return "redirect:/login?registered";
    }
}
