package com.dentalclinic.service;

import com.dentalclinic.model.*;
import com.dentalclinic.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.userdetails.UserDetails;
import java.time.*;
import java.util.*;
import java.nio.charset.StandardCharsets;
import static com.dentalclinic.service.ClinicRules.*;

/** Регистрация, личные данные и согласованное изменение ролей. */
@Service
@Transactional
public class UserService {
    private final UserRepository users;
    private final DoctorRepository doctors;
    private final AppointmentRepository appointments;
    private final ClinicRules rules;
    private final PasswordEncoder encoder;
    private final SessionRegistry sessions;

    public UserService(
            UserRepository u,
            DoctorRepository d,
            AppointmentRepository a,
            ClinicRules r,
            PasswordEncoder e,
            SessionRegistry s) {
        users = u;
        doctors = d;
        appointments = a;
        rules = r;
        encoder = e;
        sessions = s;
    }

    public List<User> all() {
        rules.roles(Role.ADMIN, Role.RECEPTIONIST);
        return users.findAll();
    }

    public User me() {
        return rules.actor();
    }

    private void details(User u, String name, String phone, LocalDate birth) {
        u.setFullName(text(name, 150, "ФИО"));
        String p = text(phone, 20, "Телефон");
        require(
                p.matches("\\+?[0-9() -]{7,20}") && p.replaceAll("[^0-9]", "").length() >= 7,
                "Некорректный телефон");
        require(birth != null && !birth.isAfter(LocalDate.now()), "Некорректная дата рождения");
        u.setPhone(p);
        u.setBirthDate(birth);
    }

    /** Саморегистрация всегда создаёт PATIENT, роль из запроса не принимается. */
    public User register(
            String name,
            String email,
            String password,
            String phone,
            LocalDate birth,
            boolean reception) {
        rules.lock();
        if (reception) rules.roles(Role.RECEPTIONIST);
        String mail = text(email, 255, "Почта").toLowerCase(Locale.ROOT);
        require(mail.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"), "Некорректная почта");
        require(users.findByEmailIgnoreCase(mail).isEmpty(), "Эта почта уже зарегистрирована");
        require(
                password != null
                        && password.length() >= 6
                        && password.getBytes(StandardCharsets.UTF_8).length <= 72,
                "Пароль: от 6 символов до 72 байт UTF-8");
        User u = new User();
        details(u, name, phone, birth);
        u.setEmail(mail);
        u.setPassword(encoder.encode(password));
        u.setRole(Role.PATIENT);
        return users.save(u);
    }

    public void profile(String name, String phone, LocalDate birth) {
        rules.lock();
        User u = rules.actor();
        details(u, name, phone, birth);
        users.save(u);
    }

    /** Завершает старые сессии после commit; откат роли не должен завершать сессии. */
    public void expire(User user) {
        String email = user.getEmail();
        Runnable expire =
                () -> {
                    for (Object p : sessions.getAllPrincipals())
                        if (p instanceof UserDetails d && d.getUsername().equalsIgnoreCase(email))
                            sessions.getAllSessions(p, false).forEach(s -> s.expireNow());
                };
        if (org.springframework.transaction.support.TransactionSynchronizationManager
                .isSynchronizationActive()) {
            org.springframework.transaction.support.TransactionSynchronizationManager
                    .registerSynchronization(
                            new org.springframework.transaction.support
                                    .TransactionSynchronization() {
                                @Override
                                public void afterCommit() {
                                    expire.run();
                                }
                            });
        } else expire.run();
    }

    public void role(Long id, Role role, String specialization) {
        rules.lock();
        rules.roles(Role.ADMIN);
        User u = found(users.findById(id));
        require(!u.getId().equals(rules.actor().getId()), "Нельзя изменить собственную роль");
        require(role != null, "Выберите роль");
        require(
                !doctors.existsByUserId(id),
                "Измените или удалите профиль стоматолога в разделе стоматологов");
        require(
                !appointments.existsByPatientId(id) || role == Role.PATIENT,
                "У пациента есть связанные записи");
        if (role == Role.DOCTOR) {
            Doctor d = new Doctor();
            d.setUser(u);
            d.setSpecialization(text(specialization, 100, "Специализация"));
            u.setRole(role);
            users.save(u);
            doctors.save(d);
        } else {
            u.setRole(role);
            users.save(u);
        }
        expire(u);
    }
}
