package com.employeehub.backend.repository;

import com.employeehub.backend.entity.User;
import com.employeehub.backend.enums.RegistrationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmail(String email);

    boolean existsByEmailIgnoreCase(String email);

    List<User> findByStatus(RegistrationStatus status);

    long countByStatus(RegistrationStatus status);
}
