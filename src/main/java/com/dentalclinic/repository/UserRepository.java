package com.dentalclinic.repository;

import com.dentalclinic.model.*;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

/** Доступ к User через параметризованные операции Spring Data JPA. */
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmailIgnoreCase(String email);

    long countByRole(Role role);
}
