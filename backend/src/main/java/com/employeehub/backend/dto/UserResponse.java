package com.employeehub.backend.dto;

import com.employeehub.backend.enums.RegistrationStatus;
import com.employeehub.backend.enums.Role;

import java.time.LocalDateTime;

public class UserResponse {

    private Long id;
    private String fullName;
    private String email;
    private Role role;
    private RegistrationStatus status;
    private Long employeeId;
    private LocalDateTime createdAt;

    public UserResponse(
            Long id,
            String fullName,
            String email,
            Role role,
            RegistrationStatus status,
            LocalDateTime createdAt) {

        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.status = status;
        this.createdAt = createdAt;
    }

    public UserResponse(
            Long id,
            String fullName,
            String email,
            Role role,
            RegistrationStatus status,
            Long employeeId,
            LocalDateTime createdAt) {

        this(id, fullName, email, role, status, createdAt);
        this.employeeId = employeeId;
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public Role getRole() {
        return role;
    }

    public RegistrationStatus getStatus() {
        return status;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
