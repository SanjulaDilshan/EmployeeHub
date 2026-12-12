
package com.employeehub.backend.controller;

import com.employeehub.backend.dto.ApiResponse;
import com.employeehub.backend.dto.AttendanceCheckRequest;
import com.employeehub.backend.dto.AttendanceRecordRequest;
import com.employeehub.backend.dto.AttendanceResponse;
import com.employeehub.backend.dto.AttendanceSummaryResponse;
import com.employeehub.backend.enums.AttendanceStatus;
import com.employeehub.backend.service.AttendanceService;

import jakarta.validation.Valid;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    // Employee check-in
    @PostMapping("/check-in")
    public ResponseEntity<ApiResponse<AttendanceResponse>> checkIn(
            @RequestBody(required = false) AttendanceCheckRequest request,
            Authentication authentication) {

        Long employeeId = request == null ? null : request.getEmployeeId();
        String notes = request == null ? null : request.getNotes();

        AttendanceResponse response =
                attendanceService.checkIn(employeeId, notes, authentication);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(
                        true,
                        "Checked in successfully",
                        response
                ));
    }

    // Employee check-out
    @PostMapping("/check-out")
    public ResponseEntity<ApiResponse<AttendanceResponse>> checkOut(
            @RequestBody(required = false) AttendanceCheckRequest request,
            Authentication authentication) {

        Long employeeId = request == null ? null : request.getEmployeeId();
        String notes = request == null ? null : request.getNotes();

        AttendanceResponse response =
                attendanceService.checkOut(employeeId, notes, authentication);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Checked out successfully",
                        response
                )
        );
    }

    // Admin/HR manually records attendance
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public ResponseEntity<ApiResponse<AttendanceResponse>> recordAttendance(
            @Valid @RequestBody AttendanceRecordRequest request) {

        AttendanceResponse saved =
                attendanceService.recordAttendance(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(
                        true,
                        "Attendance recorded successfully",
                        saved
                ));
    }

    // Admin/HR updates attendance
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public ResponseEntity<ApiResponse<AttendanceResponse>> updateAttendance(
            @PathVariable Long id,
            @Valid @RequestBody AttendanceRecordRequest request) {

        AttendanceResponse updated =
                attendanceService.updateAttendance(id, request);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Attendance updated successfully",
                        updated
                )
        );
    }

    // Get attendance history
    @GetMapping
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getAttendanceHistory(
            @RequestParam(required = false) Long employeeId,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate,

            @RequestParam(required = false)
            AttendanceStatus status,

            Authentication authentication) {

        List<AttendanceResponse> history =
                attendanceService.getAttendanceHistory(
                        employeeId,
                        startDate,
                        endDate,
                        status,
                        authentication
                );

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Attendance history retrieved successfully",
                        history
                )
        );
    }

    // Get logged-in employee's attendance for today
    @GetMapping("/today")
    public ResponseEntity<ApiResponse<AttendanceResponse>> getMyTodayAttendance(
            Authentication authentication) {

        AttendanceResponse today =
                attendanceService.getMyTodayAttendance(authentication);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Today's attendance status retrieved successfully",
                        today
                )
        );
    }

    // Get attendance summary
    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<AttendanceSummaryResponse>> getAttendanceSummary(
            @RequestParam(required = false) Long employeeId,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate,

            Authentication authentication) {

        AttendanceSummaryResponse summary =
                attendanceService.getAttendanceSummary(
                        employeeId,
                        startDate,
                        endDate,
                        authentication
                );

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Attendance summary retrieved successfully",
                        summary
                )
        );
    }
}
