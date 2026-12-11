package com.dentalclinic.service;

import com.dentalclinic.model.*;
import com.dentalclinic.repository.*;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import static com.dentalclinic.service.ClinicRules.*;

/** Расписание: блокировка защищает от конкурентного создания пересечений. */
@Service
@Transactional
public class ScheduleService {
    private final ScheduleRepository schedules;
    private final DoctorRepository doctors;
    private final AppointmentRepository appointments;
    private final ClinicRules rules;

    public ScheduleService(
            ScheduleRepository s, DoctorRepository d, AppointmentRepository a, ClinicRules r) {
        schedules = s;
        doctors = d;
        appointments = a;
        rules = r;
    }

    public List<Schedule> all() {
        User u = rules.actor();
        return schedules.findAll().stream()
                .filter(
                        s ->
                                u.getRole() != Role.DOCTOR
                                        || s.getDoctor().getUser().getId().equals(u.getId()))
                .toList();
    }

    /** Возвращает только идентификаторы занятых интервалов, без сведений о пациентах. */
    public List<Long> occupiedIds() {
        rules.actor();
        return appointments.findAll().stream().map(a -> a.getSchedule().getId()).toList();
    }

    public List<Schedule> free() {
        rules.roles(Role.PATIENT, Role.RECEPTIONIST);
        return schedules.findAll().stream()
                .filter(
                        s ->
                                start(s).isAfter(LocalDateTime.now())
                                        && !appointments.existsByScheduleId(s.getId()))
                .toList();
    }

    /**
     * Создаёт или изменяет свободный будущий интервал. Под блокировкой отклоняет пересечения одного
     * врача; соседние границы допустимы.
     */
    public void save(Long id, Long doctorId, LocalDate date, LocalTime start, LocalTime end) {
        rules.lock();
        rules.roles(Role.RECEPTIONIST);
        Schedule s = id == null ? new Schedule() : found(schedules.findById(id));
        require(
                id == null || !appointments.existsByScheduleId(id),
                "Занятый интервал нельзя изменять");
        require(
                date != null && start != null && end != null && end.isAfter(start),
                "Окончание должно быть позже начала");
        require(date.atTime(start).isAfter(LocalDateTime.now()), "Расписание в прошлом запрещено");
        s.setDoctor(found(doctors.findById(doctorId)));
        s.setDate(date);
        s.setStartTime(start);
        s.setEndTime(end);
        require(
                schedules.findAll().stream()
                        .noneMatch(
                                x ->
                                        !x.getId().equals(id)
                                                && x.getDoctor().getId().equals(doctorId)
                                                && overlaps(x, s)),
                "Интервалы врача пересекаются");
        schedules.save(s);
    }

    public void delete(Long id) {
        rules.lock();
        rules.roles(Role.RECEPTIONIST);
        Schedule s = found(schedules.findById(id));
        require(!appointments.existsByScheduleId(id), "Занятый интервал нельзя удалить");
        schedules.delete(s);
    }
}
