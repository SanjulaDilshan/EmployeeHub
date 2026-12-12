package com.employeehub.backend.dto;

import java.time.LocalDateTime;

public class DepartmentResponse {

    private Long id;
    private String name;
    private String code;
    private String description;
    private String managerName;
    private boolean active;
    private long totalEmployees;
    private long activeEmployees;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public DepartmentResponse() {
    }

    public DepartmentResponse(
            Long id,
            String name,
            String code,
            String description,
            String managerName,
            boolean active,
            long totalEmployees,
            long activeEmployees,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {

        this.id = id;
        this.name = name;
        this.code = code;
        this.description = description;
        this.managerName = managerName;
        this.active = active;
        this.totalEmployees = totalEmployees;
        this.activeEmployees = activeEmployees;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public String getManagerName() {
        return managerName;
    }

    public boolean isActive() {
        return active;
    }

    public long getTotalEmployees() {
        return totalEmployees;
    }

    public long getActiveEmployees() {
        return activeEmployees;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
