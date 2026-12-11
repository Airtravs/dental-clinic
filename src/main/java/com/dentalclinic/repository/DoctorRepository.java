package com.dentalclinic.repository;

import com.dentalclinic.model.*;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

/** Доступ к Doctor через параметризованные операции Spring Data JPA. */
public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    Optional<Doctor> findByUserId(Long id);

    boolean existsByUserId(Long id);
}
