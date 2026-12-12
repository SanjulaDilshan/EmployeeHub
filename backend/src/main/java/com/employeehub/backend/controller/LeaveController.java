package com.employeehub.backend.controller;

import com.employeehub.backend.dto.ApiResponse;
import com.employeehub.backend.dto.LeaveBalanceResponse;
import com.employeehub.backend.dto.LeaveBalanceUpdateRequest;
import com.employeehub.backend.dto.LeaveRequestResponse;
import com.employeehub.backend.dto.LeaveReviewRequest;
import com.employeehub.backend.dto.LeaveSubmitRequest;
import com.employeehub.backend.enums.LeaveStatus;
import com.employeehub.backend.enums.LeaveType;
import com.employeehub.backend.service.LeaveService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leaves")
public class LeaveController {

    private final LeaveService leaveService;

    public LeaveController(LeaveService leaveService) {
        this.leaveService = leaveService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<LeaveRequestResponse>> submitLeaveRequest(
            @Valid @RequestBody LeaveSubmitRequest request,
            Authentication authentication) {

        LeaveRequestResponse created = leaveService.submitLeaveRequest(request, authentication);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Leave request submitted successfully", created));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<LeaveRequestResponse>>> getLeaveHistory(
            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) LeaveStatus status,
            @RequestParam(required = false) LeaveType leaveType,
            Authentication authentication) {

        List<LeaveRequestResponse> history = leaveService.getLeaveHistory(
                employeeId, status, leaveType, authentication
        );
        return ResponseEntity.ok(new ApiResponse<>(true, "Leave history retrieved successfully", history));
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public ResponseEntity<ApiResponse<LeaveRequestResponse>> approveLeaveRequest(
            @PathVariable Long id,
            @RequestBody(required = false) LeaveReviewRequest request,
            Authentication authentication) {

        String comment = request != null ? request.getComment() : null;
        LeaveRequestResponse updated = leaveService.approveLeaveRequest(id, comment, authentication);
        return ResponseEntity.ok(new ApiResponse<>(true, "Leave request approved successfully", updated));
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public ResponseEntity<ApiResponse<LeaveRequestResponse>> rejectLeaveRequest(
            @PathVariable Long id,
            @RequestBody(required = false) LeaveReviewRequest request,
            Authentication authentication) {

        String comment = request != null ? request.getComment() : null;
        LeaveRequestResponse updated = leaveService.rejectLeaveRequest(id, comment, authentication);
        return ResponseEntity.ok(new ApiResponse<>(true, "Leave request rejected successfully", updated));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<LeaveRequestResponse>> cancelLeaveRequest(
            @PathVariable Long id,
            Authentication authentication) {

        LeaveRequestResponse updated = leaveService.cancelLeaveRequest(id, authentication);
        return ResponseEntity.ok(new ApiResponse<>(true, "Leave request cancelled successfully", updated));
    }

    @GetMapping("/balances")
    public ResponseEntity<ApiResponse<List<LeaveBalanceResponse>>> getLeaveBalances(
            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) Integer year,
            Authentication authentication) {

        List<LeaveBalanceResponse> balances = leaveService.getLeaveBalances(employeeId, year, authentication);
        return ResponseEntity.ok(new ApiResponse<>(true, "Leave balances retrieved successfully", balances));
    }

    @PutMapping("/balances")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public ResponseEntity<ApiResponse<LeaveBalanceResponse>> updateLeaveAllocation(
            @Valid @RequestBody LeaveBalanceUpdateRequest request) {

        LeaveBalanceResponse updated = leaveService.updateLeaveAllocation(request);
        return ResponseEntity.ok(new ApiResponse<>(true, "Leave allocation updated successfully", updated));
    }
}
