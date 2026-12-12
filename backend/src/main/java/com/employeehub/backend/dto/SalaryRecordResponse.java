package com.employeehub.backend.dto;

import com.employeehub.backend.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class SalaryRecordResponse {

    private Long id;
    private Long employeeId;
    private String employeeCode;
    private String employeeName;
    private String department;
    private String position;
    private Integer payMonth;
    private Integer payYear;
    private BigDecimal baseSalary;
    private BigDecimal allowances;
    private BigDecimal bonus;
    private BigDecimal deductions;
    private BigDecimal netSalary;
    private PaymentStatus paymentStatus;
    private LocalDate paymentDate;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public SalaryRecordResponse() {
    }

    public SalaryRecordResponse(
            Long id,
            Long employeeId,
            String employeeCode,
            String employeeName,
            String department,
            String position,
            Integer payMonth,
            Integer payYear,
            BigDecimal baseSalary,
            BigDecimal allowances,
            BigDecimal bonus,
            BigDecimal deductions,
            BigDecimal netSalary,
            PaymentStatus paymentStatus,
            LocalDate paymentDate,
            String notes,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {

        this.id = id;
        this.employeeId = employeeId;
        this.employeeCode = employeeCode;
        this.employeeName = employeeName;
        this.department = department;
        this.position = position;
        this.payMonth = payMonth;
        this.payYear = payYear;
        this.baseSalary = baseSalary;
        this.allowances = allowances;
        this.bonus = bonus;
        this.deductions = deductions;
        this.netSalary = netSalary;
        this.paymentStatus = paymentStatus;
        this.paymentDate = paymentDate;
        this.notes = notes;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public String getDepartment() {
        return department;
    }

    public String getPosition() {
        return position;
    }

    public Integer getPayMonth() {
        return payMonth;
    }

    public Integer getPayYear() {
        return payYear;
    }

    public BigDecimal getBaseSalary() {
        return baseSalary;
    }

    public BigDecimal getAllowances() {
        return allowances;
    }

    public BigDecimal getBonus() {
        return bonus;
    }

    public BigDecimal getDeductions() {
        return deductions;
    }

    public BigDecimal getNetSalary() {
        return netSalary;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public String getNotes() {
        return notes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
