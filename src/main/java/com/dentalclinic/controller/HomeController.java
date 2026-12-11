package com.dentalclinic.controller;

import com.dentalclinic.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Стартовая страница зависит от роли пользователя. */
@Controller
public class HomeController {
    private final UserService users;

    public HomeController(UserService u) {
        users = u;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:"
                + switch (users.me().getRole()) {
                    case ADMIN -> "/admin/users";
                    case RECEPTIONIST -> "/reception/patients";
                    case DOCTOR -> "/appointments";
                    default -> "/doctors";
                };
    }
}
