package com.dentalclinic.model;

import jakarta.persistence.*;
import java.time.*;

/** Сущность таблицы doctors; связи защищены внешними ключами БД. */
@Entity
@Table(name = "doctors")
public class Doctor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public Long getId() {
        return id;
    }

    @OneToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    public User getUser() {
        return user;
    }

    public void setUser(User value) {
        user = value;
    }

    @Column(nullable = false, length = 100)
    private String specialization;

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String value) {
        specialization = value;
    }
}
