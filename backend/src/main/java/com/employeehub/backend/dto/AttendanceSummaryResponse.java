package com.employeehub.backend.dto;

import java.math.BigDecimal;

public class AttendanceSummaryResponse {

    private long totalRecords;
    private long presentDays;
    private long absentDays;
    private long halfDays;
    private long lateDays;
    private long onLeaveDays;
    private BigDecimal totalWorkingHours;
    private BigDecimal averageWorkingHours;

    public AttendanceSummaryResponse() {
    }

    public AttendanceSummaryResponse(
            long totalRecords,
            long presentDays,
            long absentDays,
            long halfDays,
            long lateDays,
            long onLeaveDays,
            BigDecimal totalWorkingHours,
            BigDecimal averageWorkingHours) {

        this.totalRecords = totalRecords;
        this.presentDays = presentDays;
        this.absentDays = absentDays;
        this.halfDays = halfDays;
        this.lateDays = lateDays;
        this.onLeaveDays = onLeaveDays;
        this.totalWorkingHours = totalWorkingHours;
        this.averageWorkingHours = averageWorkingHours;
    }

    public long getTotalRecords() {
        return totalRecords;
    }

    public long getPresentDays() {
        return presentDays;
    }

    public long getAbsentDays() {
        return absentDays;
    }

    public long getHalfDays() {
        return halfDays;
    }

    public long getLateDays() {
        return lateDays;
    }

    public long getOnLeaveDays() {
        return onLeaveDays;
    }

    public BigDecimal getTotalWorkingHours() {
        return totalWorkingHours;
    }

    public BigDecimal getAverageWorkingHours() {
        return averageWorkingHours;
    }
}
