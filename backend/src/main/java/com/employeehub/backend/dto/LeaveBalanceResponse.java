package com.employeehub.backend.dto;

import com.employeehub.backend.enums.LeaveType;

import java.time.LocalDateTime;

public class LeaveBalanceResponse {

    private Long id;
    private Long employeeId;
    private String employeeCode;
    private String employeeName;
    private Integer year;
    private LeaveType leaveType;
    private Integer totalAllocated;
    private Integer usedDays;
    private Integer remainingDays;
    private LocalDateTime updatedAt;

    public LeaveBalanceResponse() {
    }

    public LeaveBalanceResponse(
            Long id,
            Long employeeId,
            String employeeCode,
            String employeeName,
            Integer year,
            LeaveType leaveType,
            Integer totalAllocated,
            Integer usedDays,
            Integer remainingDays,
            LocalDateTime updatedAt) {

        this.id = id;
        this.employeeId = employeeId;
        this.employeeCode = employeeCode;
        this.employeeName = employeeName;
        this.year = year;
        this.leaveType = leaveType;
        this.totalAllocated = totalAllocated;
        this.usedDays = usedDays;
        this.remainingDays = remainingDays;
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

    public Integer getYear() {
        return year;
    }

    public LeaveType getLeaveType() {
        return leaveType;
    }

    public Integer getTotalAllocated() {
        return totalAllocated;
    }

    public Integer getUsedDays() {
        return usedDays;
    }

    public Integer getRemainingDays() {
        return remainingDays;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
