package com.dentalclinic.repository;

import com.dentalclinic.model.*;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

/** Доступ к Schedule через параметризованные операции Spring Data JPA. */
public interface ScheduleRepository extends JpaRepository<Schedule, Long> {
    boolean existsByDoctorId(Long id);
}
