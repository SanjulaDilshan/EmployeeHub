package com.employeehub.backend.controller;

import com.employeehub.backend.dto.ApiResponse;
import com.employeehub.backend.dto.SalaryRecordRequest;
import com.employeehub.backend.dto.SalaryRecordResponse;
import com.employeehub.backend.dto.SalaryReportResponse;
import com.employeehub.backend.enums.PaymentStatus;
import com.employeehub.backend.service.SalaryService;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/salaries")
public class SalaryController {

    private final SalaryService salaryService;

    public SalaryController(SalaryService salaryService) {
        this.salaryService = salaryService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<SalaryRecordResponse>>> getSalaryHistory(
            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) Integer payMonth,
            @RequestParam(required = false) Integer payYear,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) PaymentStatus paymentStatus,
            Authentication authentication) {

        List<SalaryRecordResponse> history = salaryService.getSalaryHistory(
                employeeId, payMonth, payYear, departmentId, paymentStatus, authentication
        );
        return ResponseEntity.ok(new ApiResponse<>(true, "Salary history retrieved successfully", history));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public ResponseEntity<ApiResponse<SalaryRecordResponse>> createSalaryRecord(
            @Valid @RequestBody SalaryRecordRequest request) {

        SalaryRecordResponse created = salaryService.createSalaryRecord(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Salary record created successfully", created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public ResponseEntity<ApiResponse<SalaryRecordResponse>> updateSalaryRecord(
            @PathVariable Long id,
            @Valid @RequestBody SalaryRecordRequest request) {

        SalaryRecordResponse updated = salaryService.updateSalaryRecord(id, request);
        return ResponseEntity.ok(new ApiResponse<>(true, "Salary record updated successfully", updated));
    }

    @PatchMapping("/{id}/mark-paid")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public ResponseEntity<ApiResponse<SalaryRecordResponse>> markAsPaid(
            @PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate paymentDate) {

        SalaryRecordResponse updated = salaryService.markAsPaid(id, paymentDate);
        return ResponseEntity.ok(new ApiResponse<>(true, "Salary marked as paid", updated));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public ResponseEntity<ApiResponse<Void>> deleteSalaryRecord(@PathVariable Long id) {
        salaryService.deleteSalaryRecord(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Salary record deleted successfully", null));
    }

    @GetMapping("/reports")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public ResponseEntity<ApiResponse<SalaryReportResponse>> generateSalaryReport(
            @RequestParam(required = false) Integer payMonth,
            @RequestParam(required = false) Integer payYear,
            @RequestParam(required = false) Long departmentId) {

        SalaryReportResponse report = salaryService.generateSalaryReport(payMonth, payYear, departmentId);
        return ResponseEntity.ok(new ApiResponse<>(true, "Salary report generated successfully", report));
    }

    @GetMapping("/reports/csv")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public ResponseEntity<String> exportSalaryReportCsv(
            @RequestParam(required = false) Integer payMonth,
            @RequestParam(required = false) Integer payYear,
            @RequestParam(required = false) Long departmentId) {

        String csv = salaryService.generateSalaryReportCsv(payMonth, payYear, departmentId);
        String filename = "salary-report"
                + (payYear != null ? "-" + payYear : "")
                + (payMonth != null ? String.format("-%02d", payMonth) : "")
                + ".csv";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv);
    }
}
