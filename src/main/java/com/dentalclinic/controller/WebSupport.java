package com.dentalclinic.controller;

import java.util.*;
import java.util.function.Function;
import java.time.*;
import com.dentalclinic.model.*;
import com.dentalclinic.service.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import org.springframework.security.core.Authentication;

/** Общая навигация и безопасные параметры фильтрации без SQL-конкатенации. */
@ControllerAdvice
public class WebSupport {
    private final UserService users;

    public WebSupport(UserService u) {
        users = u;
    }

    @ModelAttribute
    public void common(Model m, Authentication auth) {
        if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser"))
            m.addAttribute("current", users.me());
    }

    public static boolean contains(String value, String q) {
        return q == null
                || q.isBlank()
                || value.toLowerCase(Locale.ROOT).contains(q.trim().toLowerCase(Locale.ROOT));
    }

    public static boolean match(Object value, String q) {
        return q == null || q.isBlank() || String.valueOf(value).equals(q);
    }

    public static <T> List<T> sort(List<T> list, Comparator<T> comparator, String direction) {
        return list.stream()
                .sorted("desc".equals(direction) ? comparator.reversed() : comparator)
                .toList();
    }

    public static String ok(
            org.springframework.web.servlet.mvc.support.RedirectAttributes f, String url) {
        f.addFlashAttribute("success", "Изменения сохранены");
        return "redirect:" + url;
    }

    public static String slot(Schedule s) {
        return s.getDate()
                + " · "
                + s.getStartTime()
                + "–"
                + s.getEndTime()
                + " · "
                + s.getDoctor().getUser().getFullName();
    }
}
