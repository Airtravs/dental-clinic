package com.dentalclinic.model;

import jakarta.persistence.*;
import java.time.*;

/** Сущность таблицы schedule; связи защищены внешними ключами БД. */
@Entity
@Table(name = "schedule")
public class Schedule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public Long getId() {
        return id;
    }

    @ManyToOne(optional = false)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    public Doctor getDoctor() {
        return doctor;
    }

    public void setDoctor(Doctor value) {
        doctor = value;
    }

    @Column(nullable = false)
    private LocalDate date;

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate value) {
        date = value;
    }

    @Column(nullable = false)
    private LocalTime startTime;

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime value) {
        startTime = value;
    }

    @Column(nullable = false)
    private LocalTime endTime;

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime value) {
        endTime = value;
    }
}
