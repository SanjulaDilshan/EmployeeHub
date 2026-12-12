package com.employeehub.backend.controller;

import com.employeehub.backend.dto.ApiResponse;
import com.employeehub.backend.dto.AssignEmployeesRequest;
import com.employeehub.backend.dto.DepartmentRequest;
import com.employeehub.backend.dto.DepartmentResponse;
import com.employeehub.backend.dto.EmployeeResponse;
import com.employeehub.backend.service.DepartmentService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<DepartmentResponse>>> getAllDepartments() {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Departments retrieved successfully", departmentService.getAllDepartments())
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DepartmentResponse>> getDepartmentById(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Department retrieved successfully", departmentService.getDepartmentById(id))
        );
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public ResponseEntity<ApiResponse<DepartmentResponse>> createDepartment(
            @Valid @RequestBody DepartmentRequest request) {

        DepartmentResponse created = departmentService.createDepartment(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Department created successfully", created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public ResponseEntity<ApiResponse<DepartmentResponse>> updateDepartment(
            @PathVariable Long id,
            @Valid @RequestBody DepartmentRequest request) {

        DepartmentResponse updated = departmentService.updateDepartment(id, request);
        return ResponseEntity.ok(new ApiResponse<>(true, "Department updated successfully", updated));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public ResponseEntity<ApiResponse<Void>> deleteDepartment(@PathVariable Long id) {
        departmentService.deleteDepartment(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Department deleted successfully", null));
    }

    @GetMapping("/{id}/employees")
    public ResponseEntity<ApiResponse<List<EmployeeResponse>>> getDepartmentEmployees(
            @PathVariable Long id,
            Authentication authentication) {

        boolean isEmployeeOnly = authentication.getAuthorities().stream()
                .noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_HR"));

        List<EmployeeResponse> employees = departmentService.getDepartmentEmployees(id, isEmployeeOnly);
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Department employees retrieved successfully", employees)
        );
    }

    @PostMapping("/{id}/employees")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public ResponseEntity<ApiResponse<DepartmentResponse>> assignEmployees(
            @PathVariable Long id,
            @Valid @RequestBody AssignEmployeesRequest request) {

        DepartmentResponse updated = departmentService.assignEmployees(id, request.getEmployeeIds());
        return ResponseEntity.ok(new ApiResponse<>(true, "Employees assigned to department successfully", updated));
    }
}
