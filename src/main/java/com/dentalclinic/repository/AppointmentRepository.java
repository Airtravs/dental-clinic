package com.dentalclinic.repository;

import com.dentalclinic.model.*;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

/** Доступ к Appointment через параметризованные операции Spring Data JPA. */
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    boolean existsByScheduleId(Long id);

    boolean existsByPatientId(Long id);

    Optional<Appointment> findByScheduleId(Long id);
}
