package com.employeehub.backend.controller;

import com.employeehub.backend.dto.AdminCreateUserRequest;
import com.employeehub.backend.dto.ApiResponse;
import com.employeehub.backend.dto.RegistrationApprovalRequest;
import com.employeehub.backend.dto.UpdateUserStatusRequest;
import com.employeehub.backend.dto.UserResponse;
import com.employeehub.backend.entity.User;
import com.employeehub.backend.enums.RegistrationStatus;
import com.employeehub.backend.enums.Role;
import com.employeehub.backend.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserService userService;

    public AdminController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/registrations/pending")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getPendingRegistrations() {
        List<UserResponse> users = userService.getPendingRegistrations()
                .stream()
                .map(userService::toResponse)
                .toList();

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Pending registration requests retrieved successfully",
                        users
                )
        );
    }

    @PutMapping("/registrations/{id}/approve")
    public ResponseEntity<ApiResponse<String>> approveRegistration(
            @PathVariable Long id,
            @Valid @RequestBody RegistrationApprovalRequest request) {

        Role role = request.getRole();
        userService.approveRegistration(id, role);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Registration approved successfully",
                        null
                )
        );
    }

    @PutMapping("/registrations/{id}/reject")
    public ResponseEntity<ApiResponse<String>> rejectRegistration(
            @PathVariable Long id) {

        userService.rejectRegistration(id);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Registration rejected successfully",
                        null
                )
        );
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers(
            @RequestParam(required = false) RegistrationStatus status) {

        List<UserResponse> users = userService.getAllUsers(status)
                .stream()
                .map(userService::toResponse)
                .toList();

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Users retrieved successfully", users)
        );
    }

    @PostMapping("/users")
    public ResponseEntity<ApiResponse<UserResponse>> createUser(
            @Valid @RequestBody AdminCreateUserRequest request) {

        User created = userService.createUserByAdmin(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                new ApiResponse<>(true, "User created successfully", userService.toResponse(created))
        );
    }

    @PutMapping("/users/{id}/role")
    public ResponseEntity<ApiResponse<UserResponse>> updateUserRole(
            @PathVariable Long id,
            @Valid @RequestBody RegistrationApprovalRequest request,
            Authentication authentication) {

        User updated = userService.updateUserRole(id, request.getRole(), authentication.getName());
        return ResponseEntity.ok(
                new ApiResponse<>(true, "User role updated successfully", userService.toResponse(updated))
        );
    }

    @PutMapping("/users/{id}/status")
    public ResponseEntity<ApiResponse<UserResponse>> updateUserStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserStatusRequest request,
            Authentication authentication) {

        User updated = userService.updateUserStatus(id, request.getStatus(), authentication.getName());
        return ResponseEntity.ok(
                new ApiResponse<>(true, "User status updated successfully", userService.toResponse(updated))
        );
    }
}
