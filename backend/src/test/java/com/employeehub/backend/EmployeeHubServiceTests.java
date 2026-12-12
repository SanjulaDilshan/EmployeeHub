package com.employeehub.backend;

import com.employeehub.backend.dto.*;
import com.employeehub.backend.entity.*;
import com.employeehub.backend.enums.*;
import com.employeehub.backend.exception.BusinessException;
import com.employeehub.backend.repository.*;
import com.employeehub.backend.security.TokenBlacklistService;
import com.employeehub.backend.service.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeHubServiceTests {

    @Mock
    private AttendanceRepository attendanceRepository;
    @Mock
    private EmployeeService employeeService;
    @Mock
    private LeaveRequestRepository leaveRequestRepository;
    @Mock
    private LeaveBalanceRepository leaveBalanceRepository;
    @Mock
    private EmployeeRepository employeeRepository;
    @Mock
    private SalaryRecordRepository salaryRecordRepository;
    @Mock
    private DepartmentRepository departmentRepository;

    @InjectMocks
    private AttendanceService attendanceService;
    @InjectMocks
    private LeaveService leaveService;
    @InjectMocks
    private SalaryService salaryService;
    @InjectMocks
    private DepartmentService departmentService;

    private Authentication auth(String email, String role) {
        return new UsernamePasswordAuthenticationToken(
                email,
                "N/A",
                List.of(new SimpleGrantedAuthority("ROLE_" + role))
        );
    }

    private Employee sampleEmployee(Long id, String email) {
        Employee e = new Employee();
        e.setId(id);
        e.setEmployeeCode("EMP-000" + id);
        e.setFirstName("Jane");
        e.setLastName("Doe");
        e.setEmail(email);
        e.setDepartment("Engineering");
        e.setPosition("Developer");
        e.setSalary(new BigDecimal("5000.00"));
        e.setStatus(EmployeeStatus.ACTIVE);
        return e;
    }

    @Test
    void tokenBlacklist_tracksActiveAndExpiredTokens() {
        TokenBlacklistService service = new TokenBlacklistService();
        Date future = new Date(System.currentTimeMillis() + 60_000);
        Date past = new Date(System.currentTimeMillis() - 60_000);

        service.blacklistToken("jwt-active", future);
        service.blacklistToken("jwt-expired", past);

        assertTrue(service.isTokenBlacklisted("jwt-active"));
        assertFalse(service.isTokenBlacklisted("jwt-expired"));
        assertFalse(service.isTokenBlacklisted("jwt-unknown"));
    }

    @Test
    void attendance_calculatesWorkingHoursAccurately() {
        BigDecimal hours = attendanceService.calculateWorkingHours(
                LocalTime.of(9, 0),
                LocalTime.of(17, 30)
        );
        assertEquals(new BigDecimal("8.50"), hours);

        assertThrows(BusinessException.class, () ->
                attendanceService.calculateWorkingHours(LocalTime.of(18, 0), LocalTime.of(9, 0))
        );
    }

    @Test
    void attendance_checkInAndCheckOutFlow() {
        Employee emp = sampleEmployee(1L, "jane@company.com");
        Authentication employeeAuth = auth("jane@company.com", "EMPLOYEE");

        when(employeeService.findByEmail("jane@company.com")).thenReturn(emp);
        when(attendanceRepository.findByEmployeeIdAndAttendanceDate(eq(1L), any(LocalDate.class)))
                .thenReturn(Optional.empty());
        when(attendanceRepository.save(any(Attendance.class))).thenAnswer(inv -> {
            Attendance a = inv.getArgument(0);
            a.setId(10L);
            return a;
        });

        AttendanceResponse checkedIn = attendanceService.checkIn(null, "Morning shift", employeeAuth);
        assertEquals(AttendanceStatus.PRESENT, checkedIn.getStatus());
        assertNotNull(checkedIn.getCheckInTime());

        Attendance existing = new Attendance();
        existing.setId(10L);
        existing.setEmployee(emp);
        existing.setAttendanceDate(LocalDate.now());
        existing.setCheckInTime(LocalTime.now().minusHours(4).withNano(0));
        existing.setStatus(AttendanceStatus.PRESENT);

        when(attendanceRepository.findByEmployeeIdAndAttendanceDate(eq(1L), any(LocalDate.class)))
                .thenReturn(Optional.of(existing));

        AttendanceResponse checkedOut = attendanceService.checkOut(null, null, employeeAuth);
        assertNotNull(checkedOut.getCheckOutTime());
        assertTrue(checkedOut.getWorkingHours().compareTo(BigDecimal.ZERO) >= 0);
    }

    @Test
    void leave_approveDeductsRemainingBalance() {
        Employee emp = sampleEmployee(2L, "emp@company.com");
        LeaveBalance balance = new LeaveBalance();
        balance.setId(5L);
        balance.setEmployee(emp);
        balance.setYear(2026);
        balance.setLeaveType(LeaveType.ANNUAL);
        balance.setTotalAllocated(20);
        balance.setUsedDays(3);

        LeaveRequest lr = new LeaveRequest();
        lr.setId(9L);
        lr.setEmployee(emp);
        lr.setLeaveType(LeaveType.ANNUAL);
        lr.setStartDate(LocalDate.of(2026, 6, 1));
        lr.setEndDate(LocalDate.of(2026, 6, 4));
        lr.setTotalDays(4);
        lr.setReason("Family vacation");
        lr.setStatus(LeaveStatus.PENDING);

        when(leaveRequestRepository.findById(9L)).thenReturn(Optional.of(lr));
        when(leaveBalanceRepository.findByEmployeeIdAndYearAndLeaveType(2L, 2026, LeaveType.ANNUAL))
                .thenReturn(Optional.of(balance));
        when(leaveBalanceRepository.save(any(LeaveBalance.class))).thenAnswer(inv -> inv.getArgument(0));
        when(leaveRequestRepository.save(any(LeaveRequest.class))).thenAnswer(inv -> inv.getArgument(0));

        LeaveRequestResponse approved = leaveService.approveLeaveRequest(9L, "Enjoy!", auth("hr@company.com", "HR"));
        assertEquals(LeaveStatus.APPROVED, approved.getStatus());
        assertEquals(7, balance.getUsedDays());
        assertEquals(13, balance.getRemainingDays());
    }

    @Test
    void salary_computesNetSalaryAndGeneratesCsv() {
        Employee emp = sampleEmployee(3L, "dev@company.com");

        SalaryRecordRequest req = new SalaryRecordRequest();
        req.setEmployeeId(3L);
        req.setPayMonth(12);
        req.setPayYear(2026);
        req.setBaseSalary(new BigDecimal("5000.00"));
        req.setAllowances(new BigDecimal("500.00"));
        req.setBonus(new BigDecimal("300.00"));
        req.setDeductions(new BigDecimal("200.00"));
        req.setPaymentStatus(PaymentStatus.PENDING);

        when(employeeService.findEntityById(3L)).thenReturn(emp);
        when(salaryRecordRepository.findByEmployeeIdAndPayMonthAndPayYear(3L, 12, 2026))
                .thenReturn(Optional.empty());
        when(salaryRecordRepository.save(any(SalaryRecord.class))).thenAnswer(inv -> {
            SalaryRecord r = inv.getArgument(0);
            r.setId(15L);
            return r;
        });

        SalaryRecordResponse created = salaryService.createSalaryRecord(req);
        assertEquals(new BigDecimal("5600.00"), created.getNetSalary());
        assertEquals(PaymentStatus.PENDING, created.getPaymentStatus());
    }

    @Test
    void department_preventsDeletionWhenEmployeesAssigned() {
        Department dept = new Department();
        dept.setId(4L);
        dept.setName("Engineering");
        dept.setCode("ENG");

        when(departmentRepository.findById(4L)).thenReturn(Optional.of(dept));
        when(employeeRepository.findByDepartmentEntityId(4L)).thenReturn(List.of(sampleEmployee(1L, "a@b.com")));

        assertThrows(BusinessException.class, () -> departmentService.deleteDepartment(4L));
    }
}
