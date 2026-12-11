package com.dentalclinic.service;

import com.dentalclinic.model.*;
import com.dentalclinic.repository.*;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Показатели и шесть календарных месяцев вычисляются из записей PostgreSQL. */
@Service
@Transactional(readOnly = true)
public class StatisticsService {
    private final UserRepository users;
    private final DoctorRepository doctors;
    private final AppointmentRepository appointments;
    private final ClinicRules rules;

    public StatisticsService(
            UserRepository u, DoctorRepository d, AppointmentRepository a, ClinicRules r) {
        users = u;
        doctors = d;
        appointments = a;
        rules = r;
    }

    /**
     * Шесть показателей из БД; среднее ожидание — минуты от создания до назначенного начала только
     * завершённых приёмов, выводимые в часах.
     */
    public Map<String, Object> data() {
        rules.roles(Role.ADMIN);
        List<Appointment> all = appointments.findAll(),
                done =
                        all.stream()
                                .filter(a -> a.getStatus() == AppointmentStatus.COMPLETED)
                                .toList();
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("Пользователи", users.count());
        m.put("Пациенты", users.countByRole(Role.PATIENT));
        m.put("Стоматологи", doctors.count());
        m.put("Записи на приём", all.size());
        m.put("Завершённые приёмы", done.size());
        m.put(
                "Среднее ожидание",
                done.isEmpty()
                        ? "Нет данных"
                        : String.format(
                                Locale.ROOT,
                                "%.1f ч",
                                done.stream()
                                                .mapToLong(
                                                        a ->
                                                                Duration.between(
                                                                                a.getCreatedAt(),
                                                                                ClinicRules.start(
                                                                                        a
                                                                                                .getSchedule()))
                                                                        .toMinutes())
                                                .average()
                                                .orElse(0)
                                        / 60));
        return m;
    }

    /** Заполняет все шесть календарных месяцев, включая месяцы с нулевым числом приёмов. */
    public Map<String, Long> months() {
        rules.roles(Role.ADMIN);
        Map<String, Long> m = new LinkedHashMap<>();
        List<Appointment> all = appointments.findAll();
        for (int i = 5; i >= 0; i--) {
            YearMonth month = YearMonth.now().minusMonths(i);
            m.put(
                    month.format(
                            java.time.format.DateTimeFormatter.ofPattern(
                                    "LLLL yyyy", Locale.forLanguageTag("ru"))),
                    all.stream()
                            .filter(
                                    a ->
                                            a.getStatus() == AppointmentStatus.COMPLETED
                                                    && YearMonth.from(a.getSchedule().getDate())
                                                            .equals(month))
                            .count());
        }
        return m;
    }
}
