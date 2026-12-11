package com.dentalclinic.model;

import jakarta.persistence.*;
import java.time.*;

/** Сущность таблицы medical_records; связи защищены внешними ключами БД. */
@Entity
@Table(name = "medical_records")
public class MedicalRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public Long getId() {
        return id;
    }

    @OneToOne(optional = false)
    @JoinColumn(name = "appointment_id", nullable = false, unique = true)
    private Appointment appointment;

    public Appointment getAppointment() {
        return appointment;
    }

    public void setAppointment(Appointment value) {
        appointment = value;
    }

    @Column(nullable = false, columnDefinition = "TEXT")
    private String diagnosis;

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String value) {
        diagnosis = value;
    }

    @Column(nullable = false, columnDefinition = "TEXT")
    private String treatment;

    public String getTreatment() {
        return treatment;
    }

    public void setTreatment(String value) {
        treatment = value;
    }

    @Column(nullable = false, columnDefinition = "TEXT")
    private String recommendations;

    public String getRecommendations() {
        return recommendations;
    }

    public void setRecommendations(String value) {
        recommendations = value;
    }

    @Column(nullable = false)
    private LocalDateTime createdAt;

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime value) {
        createdAt = value;
    }
}
