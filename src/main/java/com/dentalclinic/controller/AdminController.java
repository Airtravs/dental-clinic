package com.dentalclinic.controller;

import com.dentalclinic.model.*;
import com.dentalclinic.service.*;
import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import static com.dentalclinic.controller.WebSupport.*;

/** Учётные записи и роли; медицинские заключения сюда не передаются. */
@Controller
public class AdminController {
    private final UserService users;

    public AdminController(UserService u) {
        users = u;
    }

    @GetMapping("/admin/users")
    public String list(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "") String email,
            @RequestParam(defaultValue = "") String role,
            @RequestParam(defaultValue = "name") String sort,
            @RequestParam(defaultValue = "asc") String dir,
            Model m) {
        var list =
                users.all().stream()
                        .filter(
                                u ->
                                        contains(u.getFullName(), q)
                                                && contains(u.getEmail(), email)
                                                && match(u.getRole(), role))
                        .toList();
        m.addAttribute(
                "items",
                sort(
                        list,
                        "role".equals(sort)
                                ? Comparator.comparing(u -> u.getRole().name())
                                : Comparator.comparing(User::getFullName),
                        dir));
        return "admin/users";
    }

    @PostMapping("/admin/users/{id}/role")
    public String role(
            @PathVariable Long id,
            @RequestParam Role role,
            @RequestParam(defaultValue = "") String specialization,
            RedirectAttributes f) {
        users.role(id, role, specialization);
        return ok(f, "/admin/users");
    }
}
