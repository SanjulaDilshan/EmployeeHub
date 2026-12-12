package com.employeehub.backend.dto;

import jakarta.validation.constraints.Size;

public class AttendanceCheckRequest {

    private Long employeeId;

    @Size(max = 500, message = "Notes cannot exceed 500 characters")
    private String notes;

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
