package com.dentalclinic.service;

import com.dentalclinic.model.*;
import com.dentalclinic.repository.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import static com.dentalclinic.service.ClinicRules.*;

/** Справочник врачей и атомарное управление профилями. */
@Service
@Transactional
public class DoctorService {
    private final DoctorRepository doctors;
    private final ScheduleRepository schedules;
    private final UserRepository users;
    private final AppointmentRepository appointments;
    private final ClinicRules rules;
    private final UserService userService;

    public DoctorService(
            DoctorRepository d,
            ScheduleRepository s,
            UserRepository u,
            AppointmentRepository a,
            ClinicRules r,
            UserService us) {
        doctors = d;
        schedules = s;
        users = u;
        appointments = a;
        rules = r;
        userService = us;
    }

    public List<Doctor> all() {
        rules.actor();
        return doctors.findAll();
    }

    public void save(Long id, Long userId, String specialization) {
        rules.lock();
        rules.roles(Role.ADMIN);
        Doctor d = id == null ? new Doctor() : found(doctors.findById(id));
        if (id == null) {
            User u = found(users.findById(userId));
            require(!u.getId().equals(rules.actor().getId()), "Нельзя изменить собственную роль");
            require(!doctors.existsByUserId(userId), "Профиль врача уже существует");
            require(!appointments.existsByPatientId(userId), "У пользователя есть записи пациента");
            d.setUser(u);
        }
        d.setSpecialization(text(specialization, 100, "Специализация"));
        d.getUser().setRole(Role.DOCTOR);
        users.save(d.getUser());
        doctors.save(d);
        userService.expire(d.getUser());
    }

    public void delete(Long id) {
        rules.lock();
        rules.roles(Role.ADMIN);
        Doctor d = found(doctors.findById(id));
        require(!schedules.existsByDoctorId(id), "Нельзя удалить врача со связанным расписанием");
        User u = d.getUser();
        doctors.delete(d);
        doctors.flush();
        u.setRole(Role.PATIENT);
        users.save(u);
        userService.expire(u);
    }
}
