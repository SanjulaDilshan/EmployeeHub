package com.employeehub.backend.service;

import com.employeehub.backend.dto.AdminCreateUserRequest;
import com.employeehub.backend.dto.UserResponse;
import com.employeehub.backend.entity.Employee;
import com.employeehub.backend.entity.User;
import com.employeehub.backend.enums.RegistrationStatus;
import com.employeehub.backend.enums.Role;
import com.employeehub.backend.exception.BusinessException;
import com.employeehub.backend.exception.DuplicateResourceException;
import com.employeehub.backend.exception.ResourceNotFoundException;
import com.employeehub.backend.repository.EmployeeRepository;
import com.employeehub.backend.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            EmployeeRepository employeeRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User registerUser(User user) {
        String normalizedEmail = user.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException(
                    "Email is already registered"
            );
        }

        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(Role.EMPLOYEE);
        user.setStatus(RegistrationStatus.PENDING);

        return userRepository.save(user);
    }

    public User createUserByAdmin(AdminCreateUserRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("Email is already registered");
        }

        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());
        user.setStatus(RegistrationStatus.APPROVED);

        return userRepository.save(user);
    }

    public List<User> getPendingRegistrations() {
        return userRepository.findByStatus(RegistrationStatus.PENDING);
    }

    public List<User> getAllUsers(RegistrationStatus status) {
        if (status != null) {
            return userRepository.findByStatus(status);
        }
        return userRepository.findAll();
    }

    public User getByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    public User approveRegistration(Long id, Role role) {
        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Registration request not found with ID: " + id
                        )
                );

        if (user.getStatus() != RegistrationStatus.PENDING) {
            throw new IllegalStateException(
                    "This registration request has already been processed"
            );
        }

        if (role == Role.ADMIN) {
            throw new IllegalArgumentException(
                    "Cannot assign ADMIN role through registration approval"
            );
        }

        user.setRole(role);
        user.setStatus(RegistrationStatus.APPROVED);

        return userRepository.save(user);
    }

    public User rejectRegistration(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Registration request not found with ID: " + id
                        )
                );

        if (user.getStatus() != RegistrationStatus.PENDING) {
            throw new IllegalStateException(
                    "This registration request has already been processed"
            );
        }

        user.setStatus(RegistrationStatus.REJECTED);

        return userRepository.save(user);
    }

    public User updateUserRole(Long id, Role newRole, String actingAdminEmail) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));

        if (user.getEmail().equalsIgnoreCase(actingAdminEmail) && newRole != Role.ADMIN) {
            throw new BusinessException("You cannot demote your own ADMIN account");
        }

        user.setRole(newRole);
        return userRepository.save(user);
    }

    public User updateUserStatus(Long id, RegistrationStatus newStatus, String actingAdminEmail) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));

        if (user.getEmail().equalsIgnoreCase(actingAdminEmail) && newStatus != RegistrationStatus.APPROVED) {
            throw new BusinessException("You cannot deactivate your own account");
        }

        user.setStatus(newStatus);
        return userRepository.save(user);
    }

    public void changePassword(String email, String currentPassword, String newPassword) {
        User user = getByEmail(email);

        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new BusinessException("Current password is incorrect");
        }

        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            throw new BusinessException("New password must be different from current password");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    public UserResponse toResponse(User user) {
        Long employeeId = employeeRepository.findByEmailIgnoreCase(user.getEmail())
                .map(Employee::getId)
                .orElse(null);

        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getStatus(),
                employeeId,
                user.getCreatedAt()
        );
    }
}
