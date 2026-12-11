package com.dentalclinic.config;

import com.dentalclinic.model.*;
import com.dentalclinic.repository.*;
import com.dentalclinic.service.ClinicRules;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Component;
import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.jdbc.core.JdbcTemplate;

/** Атомарное заполнение только пустой базы. Удалённые демоданные не восстанавливаются. */
@Component
public class AppInitializer implements CommandLineRunner {
    private final UserRepository users;
    private final DoctorRepository doctors;
    private final ScheduleRepository schedules;
    private final AppointmentRepository appointments;
    private final MedicalRecordRepository records;
    private final ClinicRules rules;
    private final PasswordEncoder encoder;
    private final JdbcTemplate jdbc;

    @Value("${app.demo.enabled}")
    private boolean enabled;

    @Value("${app.demo.password}")
    private String password;

    public AppInitializer(
            UserRepository u,
            DoctorRepository d,
            ScheduleRepository s,
            AppointmentRepository a,
            MedicalRecordRepository m,
            ClinicRules r,
            PasswordEncoder e,
            JdbcTemplate j) {
        users = u;
        doctors = d;
        schedules = s;
        appointments = a;
        records = m;
        rules = r;
        encoder = e;
        jdbc = j;
    }

    /** Заполняет только пустую users в одной транзакции; существующие записи не меняются. */
    @Override
    @Transactional
    public void run(String... args) {
        rules.lock();
        jdbc.execute(
                "CREATE UNIQUE INDEX IF NOT EXISTS users_email_lower_uk ON users (lower(email))");
        if (!enabled || users.count() != 0) return;
        ClinicRules.require(
                password.length() >= 6
                        && password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length <= 72,
                "Задайте DEMO_PASSWORD от 6 символов до 72 байт");
        String hash = encoder.encode(password);
        String[] names = {
            "Орлов Алексей Игоревич",
            "Соколова Анна Павловна",
            "Морозова Елена Андреевна",
            "Волков Дмитрий Олегович",
            "Лебедева Ирина Викторовна",
            "Кузнецов Артём Сергеевич",
            "Попова Мария Ильинична",
            "Смирнов Павел Денисович",
            "Новикова Ольга Романовна",
            "Петров Никита Львович",
            "Фёдорова Дарья Игоревна",
            "Егоров Иван Петрович",
            "Васильева София Олеговна",
            "Зайцев Максим Андреевич",
            "Павлова Алина Сергеевна"
        };
        List<User> list = new ArrayList<>();
        List<Doctor> docs = new ArrayList<>();
        for (int i = 0; i < 15; i++) {
            User u = new User();
            u.setFullName(names[i]);
            u.setEmail(
                    i == 0
                            ? "admin@dental.test"
                            : i == 1
                                    ? "reception@dental.test"
                                    : i < 5
                                            ? "doctor" + (i - 1) + "@dental.test"
                                            : "patient" + (i - 4) + "@dental.test");
            u.setPassword(hash);
            u.setPhone("+700000000" + String.format("%02d", i));
            u.setBirthDate(LocalDate.of(1980 + i, 1 + i % 12, 1 + i % 25));
            u.setRole(
                    i == 0
                            ? Role.ADMIN
                            : i == 1 ? Role.RECEPTIONIST : i < 5 ? Role.DOCTOR : Role.PATIENT);
            users.save(u);
            list.add(u);
            if (i >= 2 && i < 5) {
                Doctor d = new Doctor();
                d.setUser(u);
                d.setSpecialization(
                        new String[] {
                                    "Стоматолог-терапевт", "Стоматолог-хирург", "Стоматолог-ортопед"
                                }
                                [i - 2]);
                doctors.save(d);
                docs.add(d);
            }
        }
        LocalDate today = LocalDate.now();
        for (int i = 0; i < 60; i++) {
            Schedule s = new Schedule();
            s.setDoctor(docs.get(i % 3));
            s.setDate(i < 20 ? completedDate(today, i) : today.plusDays(1 + (i - 20) / 6));
            s.setStartTime(LocalTime.of(i < 20 ? 9 + i / 6 : 9 + (i - 20) % 6, 0));
            s.setEndTime(s.getStartTime().plusMinutes(30));
            schedules.save(s);
            if (i < 30) {
                Appointment a = new Appointment();
                a.setPatient(list.get(5 + i % 10));
                a.setSchedule(s);
                a.setCreatedAt(
                        i < 20 ? s.getDate().minusDays(3).atTime(10, 0) : LocalDateTime.now());
                a.setStatus(i < 20 ? AppointmentStatus.COMPLETED : AppointmentStatus.BOOKED);
                appointments.save(a);
                if (i < 20) {
                    MedicalRecord m = new MedicalRecord();
                    m.setAppointment(a);
                    m.setDiagnosis(
                            i % 2 == 0
                                    ? "Демонстрационный диагноз: кариес дентина"
                                    : "Демонстрационный диагноз: зубные отложения");
                    m.setTreatment(
                            i % 2 == 0
                                    ? "Проведено пломбирование"
                                    : "Выполнена профессиональная гигиена");
                    m.setRecommendations(
                            "Гигиена полости рта дважды в день. Контрольный осмотр через 6 месяцев.");
                    m.setCreatedAt(s.getDate().atTime(s.getEndTime()));
                    records.save(m);
                }
            }
        }
    }

    /**
     * Дата завершённого демоприёма: строго до today и внутри последних шести месяцев. В первый день
     * месяца текущий месяц остаётся без завершённых демоприёмов.
     */
    public static LocalDate completedDate(LocalDate today, int index) {
        YearMonth month = YearMonth.from(today).minusMonths(index % 6);
        if (index % 6 == 0 && today.getDayOfMonth() == 1) month = month.minusMonths(1);
        return month.atDay(Math.min(Math.max(1, today.getDayOfMonth() - 1), month.lengthOfMonth()));
    }
}
