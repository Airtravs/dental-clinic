package com.dentalclinic.repository;

import com.dentalclinic.model.*;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

/** Доступ к MedicalRecord через параметризованные операции Spring Data JPA. */
public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Long> {
    boolean existsByAppointmentId(Long id);
}
