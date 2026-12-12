package com.employeehub.backend.service;

import com.employeehub.backend.dto.*;
import com.employeehub.backend.dto.DashboardSummaryResponse.*;
import com.employeehub.backend.entity.*;
import com.employeehub.backend.enums.*;
import com.employeehub.backend.repository.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

@Service
public class DashboardService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;
    private final AttendanceRepository attendanceRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final SalaryRecordRepository salaryRecordRepository;
    private final EmployeeService employeeService;
    private final AttendanceService attendanceService;
    private final LeaveService leaveService;
    private final SalaryService salaryService;

    public DashboardService(
            EmployeeRepository employeeRepository,
            DepartmentRepository departmentRepository,
            UserRepository userRepository,
            AttendanceRepository attendanceRepository,
            LeaveRequestRepository leaveRequestRepository,
            SalaryRecordRepository salaryRecordRepository,
            EmployeeService employeeService,
            AttendanceService attendanceService,
            LeaveService leaveService,
            SalaryService salaryService) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.userRepository = userRepository;
        this.attendanceRepository = attendanceRepository;
        this.leaveRequestRepository = leaveRequestRepository;
        this.salaryRecordRepository = salaryRecordRepository;
        this.employeeService = employeeService;
        this.attendanceService = attendanceService;
        this.leaveService = leaveService;
        this.salaryService = salaryService;
    }

    public DashboardSummaryResponse getDashboardSummary(Authentication auth) {
        boolean isAdminOrHr = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_HR"));
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        DashboardSummaryResponse response = new DashboardSummaryResponse();

        List<Employee> allEmployees = employeeRepository.findAll();
        long activeCount = allEmployees.stream().filter(e -> e.getStatus() == EmployeeStatus.ACTIVE).count();
        long inactiveCount = allEmployees.size() - activeCount;

        response.setTotalEmployees(allEmployees.size());
        response.setActiveEmployees(activeCount);
        response.setInactiveEmployees(inactiveCount);

        List<Department> departments = departmentRepository.findAll();
        response.setTotalDepartments(departments.size());
        response.setPendingRegistrations(isAdmin ? userRepository.countByStatus(RegistrationStatus.PENDING) : 0L);

        // Department statistics
        List<DepartmentStat> deptStats = new ArrayList<>();
        for (Department dept : departments) {
            List<Employee> deptEmployees = allEmployees.stream()
                    .filter(e -> (e.getDepartmentEntity() != null && e.getDepartmentEntity().getId().equals(dept.getId()))
                            || (e.getDepartmentEntity() == null && dept.getName().equalsIgnoreCase(e.getDepartment())))
                    .toList();

            long dActive = deptEmployees.stream().filter(e -> e.getStatus() == EmployeeStatus.ACTIVE).count();
            long dInactive = deptEmployees.size() - dActive;

            BigDecimal totalSalary = null;
            BigDecimal avgSalary = null;
            if (isAdminOrHr) {
                totalSalary = deptEmployees.stream()
                        .map(e -> e.getSalary() != null ? e.getSalary() : BigDecimal.ZERO)
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
                        .setScale(2, RoundingMode.HALF_UP);
                avgSalary = !deptEmployees.isEmpty()
                        ? totalSalary.divide(BigDecimal.valueOf(deptEmployees.size()), 2, RoundingMode.HALF_UP)
                        : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            }

            deptStats.add(new DepartmentStat(
                    dept.getId(),
                    dept.getName(),
                    dept.getCode(),
                    deptEmployees.size(),
                    dActive,
                    dInactive,
                    totalSalary,
                    avgSalary
            ));
        }
        response.setDepartmentStats(deptStats);

        // Attendance summary
        LocalDate today = LocalDate.now();
        LocalDate monthStart = today.withDayOfMonth(1);
        if (isAdminOrHr) {
            response.setAttendanceSummary(buildAttendanceSummary(today, monthStart, null));
            response.setLeaveSummary(buildLeaveSummary(today, null));
            response.setSalarySummary(buildSalarySummary(allEmployees, today.getMonthValue(), today.getYear()));
        } else {
            Long myEmpId = employeeService.findOptionalByEmail(auth.getName())
                    .map(Employee::getId)
                    .orElse(-1L);
            response.setAttendanceSummary(buildAttendanceSummary(today, monthStart, myEmpId));
            response.setLeaveSummary(buildLeaveSummary(today, myEmpId));
            response.setSalarySummary(null);
        }

        // Personal summary (for any user whose email matches an Employee)
        Optional<Employee> ownEmpOpt = employeeService.findOptionalByEmail(auth.getName());
        if (ownEmpOpt.isPresent()) {
            Employee ownEmp = ownEmpOpt.get();
            EmployeeResponse profile = employeeService.toResponse(ownEmp, false);
            AttendanceResponse todayAtt = attendanceService.getMyTodayAttendance(auth);
            AttendanceSummaryResponse monthAtt = attendanceService.getAttendanceSummary(
                    ownEmp.getId(), monthStart, today, auth
            );
            List<LeaveBalanceResponse> balances = leaveService.getLeaveBalances(
                    ownEmp.getId(), today.getYear(), auth
            );
            List<SalaryRecord> ownSalaries = salaryRecordRepository.findFiltered(
                    ownEmp.getId(), null, null, null, null
            );
            SalaryRecordResponse latestSalary = ownSalaries.isEmpty()
                    ? null
                    : salaryService.toResponse(ownSalaries.get(0));

            response.setPersonalSummary(new PersonalDashboardSummary(
                    profile, todayAtt, monthAtt, balances, latestSalary
            ));
        }

        return response;
    }

    private AttendanceDashboardSummary buildAttendanceSummary(LocalDate today, LocalDate monthStart, Long employeeId) {
        List<Attendance> todayRecords = employeeId == null
                ? attendanceRepository.findByAttendanceDate(today)
                : attendanceRepository.findFiltered(employeeId, today, today, null);

        long present = 0;
        long late = 0;
        long halfDay = 0;
        long absent = 0;
        long onLeave = 0;
        BigDecimal totalTodayHours = BigDecimal.ZERO;
        long timedToday = 0;

        for (Attendance a : todayRecords) {
            switch (a.getStatus()) {
                case PRESENT -> present++;
                case LATE -> late++;
                case HALF_DAY -> halfDay++;
                case ABSENT -> absent++;
                case ON_LEAVE -> onLeave++;
            }
            if (a.getWorkingHours() != null && a.getWorkingHours().compareTo(BigDecimal.ZERO) > 0) {
                totalTodayHours = totalTodayHours.add(a.getWorkingHours());
                timedToday++;
            }
        }

        BigDecimal avgToday = timedToday > 0
                ? totalTodayHours.divide(BigDecimal.valueOf(timedToday), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        List<Attendance> monthRecords = attendanceRepository.findFiltered(employeeId, monthStart, today, null);
        BigDecimal totalMonthHours = BigDecimal.ZERO;
        long timedMonth = 0;
        for (Attendance a : monthRecords) {
            if (a.getWorkingHours() != null && a.getWorkingHours().compareTo(BigDecimal.ZERO) > 0) {
                totalMonthHours = totalMonthHours.add(a.getWorkingHours());
                timedMonth++;
            }
        }
        BigDecimal avgMonth = timedMonth > 0
                ? totalMonthHours.divide(BigDecimal.valueOf(timedMonth), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        return new AttendanceDashboardSummary(
                today,
                todayRecords.size(),
                present,
                late,
                halfDay,
                absent,
                onLeave,
                avgToday,
                avgMonth
        );
    }

    private LeaveDashboardSummary buildLeaveSummary(LocalDate today, Long employeeId) {
        List<LeaveRequest> requests = leaveRequestRepository.findFiltered(employeeId, null, null);

        long pending = 0;
        long approved = 0;
        long rejected = 0;
        long cancelled = 0;
        Map<String, Long> byType = new LinkedHashMap<>();
        for (LeaveType type : LeaveType.values()) {
            byType.put(type.name(), 0L);
        }

        for (LeaveRequest r : requests) {
            switch (r.getStatus()) {
                case PENDING -> pending++;
                case APPROVED -> approved++;
                case REJECTED -> rejected++;
                case CANCELLED -> cancelled++;
            }
            byType.merge(r.getLeaveType().name(), 1L, Long::sum);
        }

        long currentlyOnLeave = employeeId == null
                ? leaveRequestRepository.countEmployeesOnLeave(today)
                : requests.stream()
                        .filter(r -> r.getStatus() == LeaveStatus.APPROVED
                                && !r.getStartDate().isAfter(today)
                                && !r.getEndDate().isBefore(today))
                        .count();

        return new LeaveDashboardSummary(
                requests.size(),
                pending,
                approved,
                rejected,
                cancelled,
                currentlyOnLeave,
                byType
        );
    }

    private SalaryDashboardSummary buildSalarySummary(List<Employee> employees, int month, int year) {
        BigDecimal totalPool = BigDecimal.ZERO;
        BigDecimal highest = BigDecimal.ZERO;
        for (Employee e : employees) {
            if (e.getSalary() != null) {
                totalPool = totalPool.add(e.getSalary());
                if (e.getSalary().compareTo(highest) > 0) {
                    highest = e.getSalary();
                }
            }
        }
        BigDecimal avgEmployeeSalary = !employees.isEmpty()
                ? totalPool.divide(BigDecimal.valueOf(employees.size()), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        List<SalaryRecord> monthRecords = salaryRecordRepository.findFiltered(null, month, year, null, null);
        BigDecimal currentMonthNet = BigDecimal.ZERO;
        long paidCount = 0;
        long pendingCount = 0;
        for (SalaryRecord s : monthRecords) {
            currentMonthNet = currentMonthNet.add(s.getNetSalary());
            if (s.getPaymentStatus() == PaymentStatus.PAID) {
                paidCount++;
            } else {
                pendingCount++;
            }
        }

        return new SalaryDashboardSummary(
                month,
                year,
                totalPool.setScale(2, RoundingMode.HALF_UP),
                avgEmployeeSalary,
                highest.setScale(2, RoundingMode.HALF_UP),
                currentMonthNet.setScale(2, RoundingMode.HALF_UP),
                paidCount,
                pendingCount
        );
    }
}
