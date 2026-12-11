package com.dentalclinic.service;

import com.dentalclinic.model.*;
import com.dentalclinic.repository.*;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;
import static com.dentalclinic.service.ClinicRules.*;

/** Медицинская история доступна пациенту и лечащим его врачам. */
@Service
@Transactional
public class MedicalRecordService {
    private final MedicalRecordRepository records;
    private final AppointmentRepository appointments;
    private final ClinicRules rules;

    public MedicalRecordService(MedicalRecordRepository r, AppointmentRepository a, ClinicRules c) {
        records = r;
        appointments = a;
        rules = c;
    }

    public List<MedicalRecord> history(Long patientId) {
        rules.roles(Role.PATIENT, Role.DOCTOR);
        User u = rules.actor();
        Long target = u.getRole() == Role.PATIENT ? u.getId() : patientId;
        if (u.getRole() == Role.DOCTOR) {
            require(target != null, "Выберите пациента");
            boolean allowed =
                    appointments.findAll().stream()
                            .anyMatch(
                                    a ->
                                            a.getPatient().getId().equals(target)
                                                    && a.getSchedule()
                                                            .getDoctor()
                                                            .getUser()
                                                            .getId()
                                                            .equals(u.getId()));
            if (!allowed) throw new AccessDeniedException("Нет доступа к истории этого пациента");
        }
        return records.findAll().stream()
                .filter(r -> r.getAppointment().getPatient().getId().equals(target))
                .toList();
    }

    /**
     * Проверяет врача, статус и наступление времени как для GET-формы, так и POST. POST повторяет
     * проверку после транзакционной блокировки, исключая двойное завершение.
     */
    public Appointment completable(Long id) {
        rules.roles(Role.DOCTOR);
        Appointment a = found(appointments.findById(id));
        if (!a.getSchedule().getDoctor().getUser().getId().equals(rules.actor().getId()))
            throw new AccessDeniedException("Нельзя завершить чужой приём");
        require(
                a.getStatus() == AppointmentStatus.BOOKED && !records.existsByAppointmentId(id),
                "Приём уже завершён");
        require(
                !start(a.getSchedule()).isAfter(LocalDateTime.now()),
                "Время приёма ещё не наступило");
        return a;
    }

    /** Атомарно сохраняет единственное заключение и переводит собственный приём в COMPLETED. */
    public void complete(Long id, String diagnosis, String treatment, String recommendations) {
        rules.lock();
        Appointment a = completable(id);
        MedicalRecord m = new MedicalRecord();
        m.setAppointment(a);
        m.setDiagnosis(text(diagnosis, 10000, "Диагноз"));
        m.setTreatment(text(treatment, 10000, "Лечение"));
        m.setRecommendations(text(recommendations, 10000, "Рекомендации"));
        m.setCreatedAt(LocalDateTime.now());
        records.save(m);
        a.setStatus(AppointmentStatus.COMPLETED);
        appointments.save(a);
    }
}
