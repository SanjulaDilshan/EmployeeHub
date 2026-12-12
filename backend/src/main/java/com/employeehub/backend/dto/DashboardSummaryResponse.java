package com.employeehub.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class DashboardSummaryResponse {

    private long totalEmployees;
    private long activeEmployees;
    private long inactiveEmployees;
    private long totalDepartments;
    private long pendingRegistrations;
    private List<DepartmentStat> departmentStats;
    private AttendanceDashboardSummary attendanceSummary;
    private LeaveDashboardSummary leaveSummary;
    private SalaryDashboardSummary salarySummary;
    private PersonalDashboardSummary personalSummary;

    public long getTotalEmployees() {
        return totalEmployees;
    }

    public void setTotalEmployees(long totalEmployees) {
        this.totalEmployees = totalEmployees;
    }

    public long getActiveEmployees() {
        return activeEmployees;
    }

    public void setActiveEmployees(long activeEmployees) {
        this.activeEmployees = activeEmployees;
    }

    public long getInactiveEmployees() {
        return inactiveEmployees;
    }

    public void setInactiveEmployees(long inactiveEmployees) {
        this.inactiveEmployees = inactiveEmployees;
    }

    public long getTotalDepartments() {
        return totalDepartments;
    }

    public void setTotalDepartments(long totalDepartments) {
        this.totalDepartments = totalDepartments;
    }

    public long getPendingRegistrations() {
        return pendingRegistrations;
    }

    public void setPendingRegistrations(long pendingRegistrations) {
        this.pendingRegistrations = pendingRegistrations;
    }

    public List<DepartmentStat> getDepartmentStats() {
        return departmentStats;
    }

    public void setDepartmentStats(List<DepartmentStat> departmentStats) {
        this.departmentStats = departmentStats;
    }

    public AttendanceDashboardSummary getAttendanceSummary() {
        return attendanceSummary;
    }

    public void setAttendanceSummary(AttendanceDashboardSummary attendanceSummary) {
        this.attendanceSummary = attendanceSummary;
    }

    public LeaveDashboardSummary getLeaveSummary() {
        return leaveSummary;
    }

    public void setLeaveSummary(LeaveDashboardSummary leaveSummary) {
        this.leaveSummary = leaveSummary;
    }

    public SalaryDashboardSummary getSalarySummary() {
        return salarySummary;
    }

    public void setSalarySummary(SalaryDashboardSummary salarySummary) {
        this.salarySummary = salarySummary;
    }

    public PersonalDashboardSummary getPersonalSummary() {
        return personalSummary;
    }

    public void setPersonalSummary(PersonalDashboardSummary personalSummary) {
        this.personalSummary = personalSummary;
    }

    public static class DepartmentStat {
        private Long departmentId;
        private String departmentName;
        private String departmentCode;
        private long totalEmployees;
        private long activeEmployees;
        private long inactiveEmployees;
        private BigDecimal totalSalary;
        private BigDecimal averageSalary;

        public DepartmentStat(
                Long departmentId,
                String departmentName,
                String departmentCode,
                long totalEmployees,
                long activeEmployees,
                long inactiveEmployees,
                BigDecimal totalSalary,
                BigDecimal averageSalary) {
            this.departmentId = departmentId;
            this.departmentName = departmentName;
            this.departmentCode = departmentCode;
            this.totalEmployees = totalEmployees;
            this.activeEmployees = activeEmployees;
            this.inactiveEmployees = inactiveEmployees;
            this.totalSalary = totalSalary;
            this.averageSalary = averageSalary;
        }

        public Long getDepartmentId() {
            return departmentId;
        }

        public String getDepartmentName() {
            return departmentName;
        }

        public String getDepartmentCode() {
            return departmentCode;
        }

        public long getTotalEmployees() {
            return totalEmployees;
        }

        public long getActiveEmployees() {
            return activeEmployees;
        }

        public long getInactiveEmployees() {
            return inactiveEmployees;
        }

        public BigDecimal getTotalSalary() {
            return totalSalary;
        }

        public BigDecimal getAverageSalary() {
            return averageSalary;
        }
    }

    public static class AttendanceDashboardSummary {
        private LocalDate date;
        private long totalRecordsToday;
        private long presentCount;
        private long lateCount;
        private long halfDayCount;
        private long absentCount;
        private long onLeaveCount;
        private BigDecimal averageWorkingHoursToday;
        private BigDecimal monthAverageWorkingHours;

        public AttendanceDashboardSummary(
                LocalDate date,
                long totalRecordsToday,
                long presentCount,
                long lateCount,
                long halfDayCount,
                long absentCount,
                long onLeaveCount,
                BigDecimal averageWorkingHoursToday,
                BigDecimal monthAverageWorkingHours) {
            this.date = date;
            this.totalRecordsToday = totalRecordsToday;
            this.presentCount = presentCount;
            this.lateCount = lateCount;
            this.halfDayCount = halfDayCount;
            this.absentCount = absentCount;
            this.onLeaveCount = onLeaveCount;
            this.averageWorkingHoursToday = averageWorkingHoursToday;
            this.monthAverageWorkingHours = monthAverageWorkingHours;
        }

        public LocalDate getDate() {
            return date;
        }

        public long getTotalRecordsToday() {
            return totalRecordsToday;
        }

        public long getPresentCount() {
            return presentCount;
        }

        public long getLateCount() {
            return lateCount;
        }

        public long getHalfDayCount() {
            return halfDayCount;
        }

        public long getAbsentCount() {
            return absentCount;
        }

        public long getOnLeaveCount() {
            return onLeaveCount;
        }

        public BigDecimal getAverageWorkingHoursToday() {
            return averageWorkingHoursToday;
        }

        public BigDecimal getMonthAverageWorkingHours() {
            return monthAverageWorkingHours;
        }
    }

    public static class LeaveDashboardSummary {
        private long totalRequests;
        private long pendingRequests;
        private long approvedRequests;
        private long rejectedRequests;
        private long cancelledRequests;
        private long currentlyOnLeave;
        private Map<String, Long> byType;

        public LeaveDashboardSummary(
                long totalRequests,
                long pendingRequests,
                long approvedRequests,
                long rejectedRequests,
                long cancelledRequests,
                long currentlyOnLeave,
                Map<String, Long> byType) {
            this.totalRequests = totalRequests;
            this.pendingRequests = pendingRequests;
            this.approvedRequests = approvedRequests;
            this.rejectedRequests = rejectedRequests;
            this.cancelledRequests = cancelledRequests;
            this.currentlyOnLeave = currentlyOnLeave;
            this.byType = byType;
        }

        public long getTotalRequests() {
            return totalRequests;
        }

        public long getPendingRequests() {
            return pendingRequests;
        }

        public long getApprovedRequests() {
            return approvedRequests;
        }

        public long getRejectedRequests() {
            return rejectedRequests;
        }

        public long getCancelledRequests() {
            return cancelledRequests;
        }

        public long getCurrentlyOnLeave() {
            return currentlyOnLeave;
        }

        public Map<String, Long> getByType() {
            return byType;
        }
    }

    public static class SalaryDashboardSummary {
        private int payMonth;
        private int payYear;
        private BigDecimal totalBaseSalaryPool;
        private BigDecimal averageEmployeeSalary;
        private BigDecimal highestSalary;
        private BigDecimal currentMonthNetPayroll;
        private long currentMonthPaidCount;
        private long currentMonthPendingCount;

        public SalaryDashboardSummary(
                int payMonth,
                int payYear,
                BigDecimal totalBaseSalaryPool,
                BigDecimal averageEmployeeSalary,
                BigDecimal highestSalary,
                BigDecimal currentMonthNetPayroll,
                long currentMonthPaidCount,
                long currentMonthPendingCount) {
            this.payMonth = payMonth;
            this.payYear = payYear;
            this.totalBaseSalaryPool = totalBaseSalaryPool;
            this.averageEmployeeSalary = averageEmployeeSalary;
            this.highestSalary = highestSalary;
            this.currentMonthNetPayroll = currentMonthNetPayroll;
            this.currentMonthPaidCount = currentMonthPaidCount;
            this.currentMonthPendingCount = currentMonthPendingCount;
        }

        public int getPayMonth() {
            return payMonth;
        }

        public int getPayYear() {
            return payYear;
        }

        public BigDecimal getTotalBaseSalaryPool() {
            return totalBaseSalaryPool;
        }

        public BigDecimal getAverageEmployeeSalary() {
            return averageEmployeeSalary;
        }

        public BigDecimal getHighestSalary() {
            return highestSalary;
        }

        public BigDecimal getCurrentMonthNetPayroll() {
            return currentMonthNetPayroll;
        }

        public long getCurrentMonthPaidCount() {
            return currentMonthPaidCount;
        }

        public long getCurrentMonthPendingCount() {
            return currentMonthPendingCount;
        }
    }

    public static class PersonalDashboardSummary {
        private EmployeeResponse employeeProfile;
        private AttendanceResponse todayAttendance;
        private AttendanceSummaryResponse monthAttendanceSummary;
        private List<LeaveBalanceResponse> leaveBalances;
        private SalaryRecordResponse latestSalary;

        public PersonalDashboardSummary(
                EmployeeResponse employeeProfile,
                AttendanceResponse todayAttendance,
                AttendanceSummaryResponse monthAttendanceSummary,
                List<LeaveBalanceResponse> leaveBalances,
                SalaryRecordResponse latestSalary) {
            this.employeeProfile = employeeProfile;
            this.todayAttendance = todayAttendance;
            this.monthAttendanceSummary = monthAttendanceSummary;
            this.leaveBalances = leaveBalances;
            this.latestSalary = latestSalary;
        }

        public EmployeeResponse getEmployeeProfile() {
            return employeeProfile;
        }

        public AttendanceResponse getTodayAttendance() {
            return todayAttendance;
        }

        public AttendanceSummaryResponse getMonthAttendanceSummary() {
            return monthAttendanceSummary;
        }

        public List<LeaveBalanceResponse> getLeaveBalances() {
            return leaveBalances;
        }

        public SalaryRecordResponse getLatestSalary() {
            return latestSalary;
        }
    }
}
