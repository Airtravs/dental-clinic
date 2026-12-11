package com.dentalclinic.controller;

import com.dentalclinic.model.*;
import com.dentalclinic.service.*;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import static com.dentalclinic.controller.WebSupport.*;

/** Личные данные и база пациентов регистратуры. */
@Controller
public class UserController {
    private final UserService users;

    public UserController(UserService u) {
        users = u;
    }

    @GetMapping("/profile")
    public String profile(Model m) {
        m.addAttribute("user", users.me());
        return "auth/profile";
    }

    @PostMapping("/profile")
    public String profile(
            @RequestParam String fullName,
            @RequestParam String phone,
            @RequestParam LocalDate birthDate,
            RedirectAttributes f) {
        users.profile(fullName, phone, birthDate);
        return ok(f, "/profile");
    }

    @GetMapping("/reception/patients")
    public String patients(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "") String phone,
            @RequestParam(defaultValue = "") String birthDate,
            @RequestParam(defaultValue = "name") String sort,
            @RequestParam(defaultValue = "asc") String dir,
            Model m) {
        var list =
                users.all().stream()
                        .filter(
                                u ->
                                        u.getRole() == Role.PATIENT
                                                && contains(u.getFullName(), q)
                                                && contains(u.getPhone(), phone)
                                                && match(u.getBirthDate(), birthDate))
                        .toList();
        m.addAttribute(
                "items",
                sort(
                        list,
                        "birth".equals(sort)
                                ? Comparator.comparing(User::getBirthDate)
                                : Comparator.comparing(User::getFullName),
                        dir));
        return "reception/patients";
    }

    @GetMapping("/reception/patients/new")
    public String form(Model m) {
        m.addAttribute("registration", false);
        return "auth/register";
    }

    @PostMapping("/reception/patients/new")
    public String create(
            @RequestParam String fullName,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String phone,
            @RequestParam LocalDate birthDate,
            RedirectAttributes f) {
        users.register(fullName, email, password, phone, birthDate, true);
        return ok(f, "/reception/patients");
    }
}
