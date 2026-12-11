package com.employeehub.backend.service;

import com.employeehub.backend.entity.User;
import com.employeehub.backend.enums.RegistrationStatus;
import com.employeehub.backend.enums.Role;
import com.employeehub.backend.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User registerUser(User user) {

        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email is already registered");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Public registrations always receive these defaults.
        user.setRole(Role.EMPLOYEE);
        user.setStatus(RegistrationStatus.PENDING);

        return userRepository.save(user);
    }
}