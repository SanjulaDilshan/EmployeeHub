package com.employeehub.backend.controller;

import com.employeehub.backend.dto.ApiResponse;
import com.employeehub.backend.entity.Employee;
import com.employeehub.backend.exception.ResourceNotFoundException;
import com.employeehub.backend.service.EmployeeService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
@CrossOrigin(origins = "http://localhost:5173")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    // Get all employees
    @GetMapping
    public ResponseEntity<ApiResponse<List<Employee>>> getAllEmployees() {

        List<Employee> employees = employeeService.getAllEmployees();

        return ResponseEntity.ok(
                new ApiResponse<>(true,
                        "Employees retrieved successfully",
                        employees)
        );
    }

    // Get employee by ID
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Employee>> getEmployeeById(
        @PathVariable Long id) {

        Employee employee = employeeService.getEmployeeById(id)
            .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Employee not found with ID: " + id
                    )
            );

    return ResponseEntity.ok(
            new ApiResponse<>(
                    true,
                    "Employee retrieved successfully",
                    employee
            )
    );
}

    // Create employee
    @PostMapping
    public ResponseEntity<ApiResponse<Employee>> createEmployee(
            @Valid @RequestBody Employee employee) {

        Employee savedEmployee = employeeService.createEmployee(employee);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                new ApiResponse<>(true,
                        "Employee created successfully",
                        savedEmployee)
        );
    }

    // Update employee
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Employee>> updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody Employee employee) {

        Employee updatedEmployee =
                employeeService.updateEmployee(id, employee);

        return ResponseEntity.ok(
                new ApiResponse<>(true,
                        "Employee updated successfully",
                        updatedEmployee)
        );
    }

    // Delete employee
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteEmployee(
            @PathVariable Long id) {

        employeeService.deleteEmployee(id);

        return ResponseEntity.ok(
                new ApiResponse<>(true,
                        "Employee deleted successfully",
                        null)
        );
    }
}
