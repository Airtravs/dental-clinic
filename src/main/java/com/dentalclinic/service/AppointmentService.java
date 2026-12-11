package com.dentalclinic.service;

import com.dentalclinic.model.*;
import com.dentalclinic.repository.*;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;
import static com.dentalclinic.service.ClinicRules.*;

/** Запись и перенос приёмов в одной транзакции под блокировкой PostgreSQL. */
@Service
@Transactional
public class AppointmentService {
    private final AppointmentRepository appointments;
    private final ScheduleRepository schedules;
    private final UserRepository users;
    private final ClinicRules rules;

    public AppointmentService(
            AppointmentRepository a, ScheduleRepository s, UserRepository u, ClinicRules r) {
        appointments = a;
        schedules = s;
        users = u;
        rules = r;
    }

    public List<Appointment> all() {
        User u = rules.actor();
        if (u.getRole() == Role.ADMIN) throw new AccessDeniedException("Приёмы недоступны");
        return appointments.findAll().stream()
                .filter(
                        a ->
                                u.getRole() == Role.RECEPTIONIST
                                        || u.getRole() == Role.PATIENT
                                                && a.getPatient().getId().equals(u.getId())
                                        || u.getRole() == Role.DOCTOR
                                                && a.getSchedule()
                                                        .getDoctor()
                                                        .getUser()
                                                        .getId()
                                                        .equals(u.getId()))
                .toList();
    }

    public Appointment own(Long id) {
        return all().stream()
                .filter(a -> a.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new AccessDeniedException("Приём недоступен"));
    }

    /**
     * Создаёт BOOKED только на свободное будущее время. Блокировка PostgreSQL сериализует
     * конкурирующие записи; проверяются пациент, занятость и пересечения.
     */
    public void book(Long patientId, Long slotId) {
        rules.lock();
        rules.roles(Role.PATIENT, Role.RECEPTIONIST);
        User actor = rules.actor();
        User patient = actor.getRole() == Role.PATIENT ? actor : found(users.findById(patientId));
        require(patient.getRole() == Role.PATIENT, "Выберите пациента");
        Schedule slot = found(schedules.findById(slotId));
        available(patient, slot, null);
        Appointment a = new Appointment();
        a.setPatient(patient);
        a.setSchedule(slot);
        a.setCreatedAt(LocalDateTime.now());
        a.setStatus(AppointmentStatus.BOOKED);
        appointments.saveAndFlush(a);
    }

    /** Проверяет конфликт интервала и пересечение записей пациента, исключая переносимый приём. */
    private void available(User patient, Schedule slot, Long except) {
        require(start(slot).isAfter(LocalDateTime.now()), "Запись в прошлое запрещена");
        require(
                appointments.findAll().stream()
                        .noneMatch(
                                a ->
                                        !a.getId().equals(except)
                                                && (a.getSchedule().getId().equals(slot.getId())
                                                        || a.getPatient()
                                                                        .getId()
                                                                        .equals(patient.getId())
                                                                && overlaps(
                                                                        a.getSchedule(), slot))),
                "Интервал занят или пересекается с другой записью пациента");
    }

    /**
     * Переносит только BOOKED на другой свободный интервал в одной транзакции. Старый интервал
     * освобождается только при успешном сохранении нового.
     */
    public void move(Long id, Long slotId) {
        rules.lock();
        rules.roles(Role.RECEPTIONIST);
        Appointment a = found(appointments.findById(id));
        require(a.getStatus() == AppointmentStatus.BOOKED, "Завершённый приём нельзя переносить");
        Schedule slot = found(schedules.findById(slotId));
        require(
                !slot.getId().equals(a.getSchedule().getId()),
                "Выберите другой свободный интервал");
        available(a.getPatient(), slot, id);
        a.setSchedule(slot);
        appointments.saveAndFlush(a);
    }

    public void delete(Long id) {
        rules.lock();
        rules.roles(Role.RECEPTIONIST);
        Appointment a = found(appointments.findById(id));
        require(a.getStatus() == AppointmentStatus.BOOKED, "Завершённый приём нельзя удалить");
        appointments.delete(a);
        appointments.flush();
    }
}
