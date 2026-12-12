package com.employeehub.backend.dto;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public class AssignEmployeesRequest {

    @NotEmpty(message = "At least one employee ID is required")
    private List<Long> employeeIds;

    public List<Long> getEmployeeIds() {
        return employeeIds;
    }

    public void setEmployeeIds(List<Long> employeeIds) {
        this.employeeIds = employeeIds;
    }
}
