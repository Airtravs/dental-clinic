package com.dentalclinic.service;

import com.dentalclinic.model.*;
import com.dentalclinic.repository.*;
import org.springframework.stereotype.Component;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.time.*;
import java.util.*;

/** Общие проверки и транзакционная блокировка записи в PostgreSQL. */
@Component
public class ClinicRules {
    private final JdbcTemplate jdbc;
    private final UserRepository users;

    public ClinicRules(JdbcTemplate jdbc, UserRepository users) {
        this.jdbc = jdbc;
        this.users = users;
    }

    /**
     * Все изменения сериализуются одной advisory-блокировкой до конца транзакции. При READ
     * COMMITTED следующая проверка видит результат предыдущей транзакции.
     */
    public void lock() {
        jdbc.execute("SELECT pg_advisory_xact_lock(73421001)");
    }

    public User actor() {
        return users.findByEmailIgnoreCase(
                        SecurityContextHolder.getContext().getAuthentication().getName())
                .orElseThrow(() -> new AccessDeniedException("Требуется вход"));
    }

    /** Проверяет актуальную роль из БД, включая запросы, начатые до её смены. */
    public void roles(Role... allowed) {
        if (!Arrays.asList(allowed).contains(actor().getRole()))
            throw new AccessDeniedException("Действие недоступно для вашей роли");
    }

    public static void require(boolean ok, String message) {
        if (!ok) throw new IllegalArgumentException(message);
    }

    public static <T> T found(Optional<T> value) {
        return value.orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Объект не найден"));
    }

    public static String text(String value, int max, String label) {
        require(value != null && !value.isBlank(), label + ": заполните поле");
        String v = value.trim();
        require(v.length() <= max, label + ": превышена допустимая длина");
        return v;
    }

    public static LocalDateTime start(Schedule s) {
        return s.getDate().atTime(s.getStartTime());
    }

    /** Полуоткрытые интервалы [начало, конец): совпадение границ не является пересечением. */
    public static boolean overlaps(Schedule a, Schedule b) {
        return a.getDate().equals(b.getDate())
                && a.getStartTime().isBefore(b.getEndTime())
                && b.getStartTime().isBefore(a.getEndTime());
    }
}
