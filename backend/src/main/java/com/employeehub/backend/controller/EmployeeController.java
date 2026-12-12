package com.employeehub.backend.controller;

import com.employeehub.backend.dto.ApiResponse;
import com.employeehub.backend.dto.EmployeeRequest;
import com.employeehub.backend.dto.EmployeeResponse;
import com.employeehub.backend.enums.EmployeeStatus;
import com.employeehub.backend.service.EmployeeService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<EmployeeResponse>>> getAllEmployees(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) EmployeeStatus status,
            Authentication authentication) {

        boolean isEmployeeOnly = isEmployeeOnly(authentication);
        List<EmployeeResponse> employees = employeeService.getAllEmployees(
                search,
                departmentId,
                department,
                status,
                isEmployeeOnly,
                authentication.getName()
        );

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Employees retrieved successfully", employees)
        );
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<EmployeeResponse>> getMyProfile(Authentication authentication) {
        EmployeeResponse profile = employeeService.getMyProfile(authentication.getName());
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Employee profile retrieved successfully", profile)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeResponse>> getEmployeeById(
            @PathVariable Long id,
            Authentication authentication) {

        boolean isEmployeeOnly = isEmployeeOnly(authentication);
        EmployeeResponse employee = employeeService.getEmployeeById(
                id,
                isEmployeeOnly,
                authentication.getName()
        );

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Employee retrieved successfully", employee)
        );
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public ResponseEntity<ApiResponse<EmployeeResponse>> createEmployee(
            @Valid @RequestBody EmployeeRequest request) {

        EmployeeResponse savedEmployee = employeeService.createEmployee(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                new ApiResponse<>(true, "Employee created successfully", savedEmployee)
        );
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public ResponseEntity<ApiResponse<EmployeeResponse>> updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeRequest request) {

        EmployeeResponse updatedEmployee = employeeService.updateEmployee(id, request);

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Employee updated successfully", updatedEmployee)
        );
    }

    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public ResponseEntity<ApiResponse<EmployeeResponse>> deactivateEmployee(@PathVariable Long id) {
        EmployeeResponse updated = employeeService.updateEmployeeStatus(id, EmployeeStatus.INACTIVE);
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Employee deactivated successfully", updated)
        );
    }

    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public ResponseEntity<ApiResponse<EmployeeResponse>> activateEmployee(@PathVariable Long id) {
        EmployeeResponse updated = employeeService.updateEmployeeStatus(id, EmployeeStatus.ACTIVE);
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Employee activated successfully", updated)
        );
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public ResponseEntity<ApiResponse<EmployeeResponse>> updateEmployeeStatus(
            @PathVariable Long id,
            @RequestBody Map<String, EmployeeStatus> body) {

        EmployeeStatus status = body.get("status");
        if (status == null) {
            throw new IllegalArgumentException("Status is required");
        }
        EmployeeResponse updated = employeeService.updateEmployeeStatus(id, status);
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Employee status updated successfully", updated)
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public ResponseEntity<ApiResponse<Void>> deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Employee deleted successfully", null)
        );
    }

    private boolean isEmployeeOnly(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_HR"));
    }
}
