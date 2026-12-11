package com.dentalclinic.model;

import jakarta.persistence.*;
import java.time.*;

/** Сущность таблицы users; связи защищены внешними ключами БД. */
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public Long getId() {
        return id;
    }

    @Column(nullable = false, length = 150)
    private String fullName;

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String value) {
        fullName = value;
    }

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    public String getEmail() {
        return email;
    }

    public void setEmail(String value) {
        email = value;
    }

    @Column(nullable = false, length = 255)
    private String password;

    public String getPassword() {
        return password;
    }

    public void setPassword(String value) {
        password = value;
    }

    @Column(nullable = false, length = 20)
    private String phone;

    public String getPhone() {
        return phone;
    }

    public void setPhone(String value) {
        phone = value;
    }

    @Column(nullable = false)
    private LocalDate birthDate;

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate value) {
        birthDate = value;
    }

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Role role;

    public Role getRole() {
        return role;
    }

    public void setRole(Role value) {
        role = value;
    }
}
