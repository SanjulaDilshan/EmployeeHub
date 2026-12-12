package com.employeehub.backend.dto;

import java.math.BigDecimal;
import java.util.List;

public class SalaryReportResponse {

    private Integer payMonth;
    private Integer payYear;
    private long totalRecords;
    private long paidCount;
    private long pendingCount;
    private BigDecimal totalBaseSalary;
    private BigDecimal totalAllowances;
    private BigDecimal totalBonus;
    private BigDecimal totalDeductions;
    private BigDecimal totalNetPayroll;
    private BigDecimal averageNetSalary;
    private List<DepartmentSalaryBreakdown> departmentBreakdowns;
    private List<SalaryRecordResponse> records;

    public SalaryReportResponse() {
    }

    public SalaryReportResponse(
            Integer payMonth,
            Integer payYear,
            long totalRecords,
            long paidCount,
            long pendingCount,
            BigDecimal totalBaseSalary,
            BigDecimal totalAllowances,
            BigDecimal totalBonus,
            BigDecimal totalDeductions,
            BigDecimal totalNetPayroll,
            BigDecimal averageNetSalary,
            List<DepartmentSalaryBreakdown> departmentBreakdowns,
            List<SalaryRecordResponse> records) {

        this.payMonth = payMonth;
        this.payYear = payYear;
        this.totalRecords = totalRecords;
        this.paidCount = paidCount;
        this.pendingCount = pendingCount;
        this.totalBaseSalary = totalBaseSalary;
        this.totalAllowances = totalAllowances;
        this.totalBonus = totalBonus;
        this.totalDeductions = totalDeductions;
        this.totalNetPayroll = totalNetPayroll;
        this.averageNetSalary = averageNetSalary;
        this.departmentBreakdowns = departmentBreakdowns;
        this.records = records;
    }

    public Integer getPayMonth() {
        return payMonth;
    }

    public Integer getPayYear() {
        return payYear;
    }

    public long getTotalRecords() {
        return totalRecords;
    }

    public long getPaidCount() {
        return paidCount;
    }

    public long getPendingCount() {
        return pendingCount;
    }

    public BigDecimal getTotalBaseSalary() {
        return totalBaseSalary;
    }

    public BigDecimal getTotalAllowances() {
        return totalAllowances;
    }

    public BigDecimal getTotalBonus() {
        return totalBonus;
    }

    public BigDecimal getTotalDeductions() {
        return totalDeductions;
    }

    public BigDecimal getTotalNetPayroll() {
        return totalNetPayroll;
    }

    public BigDecimal getAverageNetSalary() {
        return averageNetSalary;
    }

    public List<DepartmentSalaryBreakdown> getDepartmentBreakdowns() {
        return departmentBreakdowns;
    }

    public List<SalaryRecordResponse> getRecords() {
        return records;
    }

    public static class DepartmentSalaryBreakdown {
        private String departmentName;
        private long headcount;
        private BigDecimal totalBaseSalary;
        private BigDecimal totalAllowances;
        private BigDecimal totalBonus;
        private BigDecimal totalDeductions;
        private BigDecimal totalNetSalary;

        public DepartmentSalaryBreakdown(
                String departmentName,
                long headcount,
                BigDecimal totalBaseSalary,
                BigDecimal totalAllowances,
                BigDecimal totalBonus,
                BigDecimal totalDeductions,
                BigDecimal totalNetSalary) {
            this.departmentName = departmentName;
            this.headcount = headcount;
            this.totalBaseSalary = totalBaseSalary;
            this.totalAllowances = totalAllowances;
            this.totalBonus = totalBonus;
            this.totalDeductions = totalDeductions;
            this.totalNetSalary = totalNetSalary;
        }

        public String getDepartmentName() {
            return departmentName;
        }

        public long getHeadcount() {
            return headcount;
        }

        public BigDecimal getTotalBaseSalary() {
            return totalBaseSalary;
        }

        public BigDecimal getTotalAllowances() {
            return totalAllowances;
        }

        public BigDecimal getTotalBonus() {
            return totalBonus;
        }

        public BigDecimal getTotalDeductions() {
            return totalDeductions;
        }

        public BigDecimal getTotalNetSalary() {
            return totalNetSalary;
        }
    }
}
