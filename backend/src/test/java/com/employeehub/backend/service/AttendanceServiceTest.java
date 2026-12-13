
package com.employeehub.backend.service;

import com.employeehub.backend.dto.AttendanceRecordRequest;
import com.employeehub.backend.dto.AttendanceResponse;
import com.employeehub.backend.dto.AttendanceSummaryResponse;
import com.employeehub.backend.entity.Attendance;
import com.employeehub.backend.entity.Employee;
import com.employeehub.backend.enums.AttendanceStatus;
import com.employeehub.backend.enums.EmployeeStatus;
import com.employeehub.backend.exception.BusinessException;
import com.employeehub.backend.exception.ResourceNotFoundException;
import com.employeehub.backend.repository.AttendanceRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AttendanceServiceTest {

    @Mock
    private AttendanceRepository attendanceRepository;

    @Mock
    private EmployeeService employeeService;

    @InjectMocks
    private AttendanceService attendanceService;

    private Employee employee;
    private Authentication adminAuth;
    private Authentication employeeAuth;

    @BeforeEach
   
void setUp() {
    employee = mock(Employee.class);

    lenient().when(employee.getId()).thenReturn(1L);
    lenient().when(employee.getEmail()).thenReturn("john@example.com");
    lenient().when(employee.getEmployeeCode()).thenReturn("EMP001");
    lenient().when(employee.getFullName()).thenReturn("John Smith");
    lenient().when(employee.getDepartment()).thenReturn("IT");
    lenient().when(employee.getStatus()).thenReturn(EmployeeStatus.ACTIVE);

    adminAuth = createAuthentication(
            "admin@example.com", "ROLE_ADMIN"
    );

    employeeAuth = createAuthentication(
            "john@example.com", "ROLE_EMPLOYEE"
    );
}

    private Authentication createAuthentication(String email, String role) {
        return new UsernamePasswordAuthenticationToken(
                email,
                "password",
                List.of(new SimpleGrantedAuthority(role))
        );
    }

    private Attendance createAttendance(
            AttendanceStatus status,
            LocalTime checkIn,
            LocalTime checkOut,
            BigDecimal workingHours) {

        Attendance attendance = new Attendance();

        attendance.setId(1L);
        attendance.setEmployee(employee);
        attendance.setAttendanceDate(LocalDate.now());
        attendance.setCheckInTime(checkIn);
        attendance.setCheckOutTime(checkOut);
        attendance.setWorkingHours(workingHours);
        attendance.setStatus(status);
        attendance.setNotes("Test attendance");

        return attendance;
    }

    private AttendanceRecordRequest createRequest(
            AttendanceStatus status,
            LocalTime checkIn,
            LocalTime checkOut) {

        AttendanceRecordRequest request = new AttendanceRecordRequest();

        request.setEmployeeId(1L);
        request.setAttendanceDate(LocalDate.now());
        request.setCheckInTime(checkIn);
        request.setCheckOutTime(checkOut);
        request.setStatus(status);
        request.setNotes("Test notes");

        return request;
    }

    // --------------------------------------------------
    // CHECK-IN TESTS
    // --------------------------------------------------

    @Test
    void shouldSuccessfullyCheckInEmployee() {

        when(employeeService.findEntityById(1L))
                .thenReturn(employee);

        when(attendanceRepository.findByEmployeeIdAndAttendanceDate(
                eq(1L), any(LocalDate.class)))
                .thenReturn(Optional.empty());

        when(attendanceRepository.save(any(Attendance.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AttendanceResponse response = attendanceService.checkIn(
                1L, "Morning check-in", adminAuth
        );

        assertNotNull(response);
        assertEquals(1L, response.getEmployeeId());
        assertEquals(AttendanceStatus.PRESENT, response.getStatus());
        assertNotNull(response.getCheckInTime());

        verify(attendanceRepository).save(any(Attendance.class));
    }

    @Test
    void shouldTrimNotesWhenCheckingIn() {

        when(employeeService.findEntityById(1L))
                .thenReturn(employee);

        when(attendanceRepository.findByEmployeeIdAndAttendanceDate(
                eq(1L), any(LocalDate.class)))
                .thenReturn(Optional.empty());

        when(attendanceRepository.save(any(Attendance.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AttendanceResponse response = attendanceService.checkIn(
                1L, "  Arrived early  ", adminAuth
        );

        assertEquals("Arrived early", response.getNotes());
    }

    @Test
    void shouldAllowCheckInWithoutNotes() {

        when(employeeService.findEntityById(1L))
                .thenReturn(employee);

        when(attendanceRepository.findByEmployeeIdAndAttendanceDate(
                eq(1L), any(LocalDate.class)))
                .thenReturn(Optional.empty());

        when(attendanceRepository.save(any(Attendance.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AttendanceResponse response = attendanceService.checkIn(
                1L, null, adminAuth
        );

        assertNotNull(response);
        assertNull(response.getNotes());
    }

    @Test
    void shouldNotAllowInactiveEmployeeToCheckIn() {

        when(employeeService.findEntityById(1L))
                .thenReturn(employee);

        when(employee.getStatus()).thenReturn(EmployeeStatus.INACTIVE);

        assertThrows(
                BusinessException.class,
                () -> attendanceService.checkIn(1L, null, adminAuth)
        );

        verify(attendanceRepository, never()).save(any());
    }

    @Test
    void shouldNotAllowDuplicateCheckIn() {

        Attendance existing = createAttendance(
                AttendanceStatus.PRESENT,
                LocalTime.of(9, 0),
                null,
                BigDecimal.ZERO
        );

        when(employeeService.findEntityById(1L))
                .thenReturn(employee);

        when(attendanceRepository.findByEmployeeIdAndAttendanceDate(
                eq(1L), any(LocalDate.class)))
                .thenReturn(Optional.of(existing));

        assertThrows(
                BusinessException.class,
                () -> attendanceService.checkIn(1L, null, adminAuth)
        );

        verify(attendanceRepository, never()).save(any());
    }

    @Test
    void shouldNotAllowCheckInWhenEmployeeIsMarkedAbsent() {

        Attendance existing = createAttendance(
                AttendanceStatus.ABSENT,
                null,
                null,
                BigDecimal.ZERO
        );

        when(employeeService.findEntityById(1L))
                .thenReturn(employee);

        when(attendanceRepository.findByEmployeeIdAndAttendanceDate(
                eq(1L), any(LocalDate.class)))
                .thenReturn(Optional.of(existing));

        assertThrows(
                BusinessException.class,
                () -> attendanceService.checkIn(1L, null, adminAuth)
        );

        verify(attendanceRepository, never()).save(any());
    }

    @Test
    void employeeShouldNotCheckInForAnotherEmployee() {

        Employee anotherEmployee = mock(Employee.class);

        when(anotherEmployee.getEmail()).thenReturn("another@example.com");

        when(employeeService.findEntityById(2L))
                .thenReturn(anotherEmployee);

        assertThrows(
                AccessDeniedException.class,
                () -> attendanceService.checkIn(2L, null, employeeAuth)
        );

        verify(attendanceRepository, never()).save(any());
    }

    @Test
    void employeeShouldBeAbleToCheckInForThemselves() {

        when(employeeService.findByEmail("john@example.com"))
                .thenReturn(employee);

        when(attendanceRepository.findByEmployeeIdAndAttendanceDate(
                eq(1L), any(LocalDate.class)))
                .thenReturn(Optional.empty());

        when(attendanceRepository.save(any(Attendance.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AttendanceResponse response = attendanceService.checkIn(
                null, null, employeeAuth
        );

        assertNotNull(response);
        assertEquals(1L, response.getEmployeeId());
    }

    // --------------------------------------------------
    // CHECK-OUT TESTS
    // --------------------------------------------------

    @Test
    void shouldSuccessfullyCheckOutEmployee() {

        Attendance attendance = createAttendance(
                AttendanceStatus.PRESENT,
                LocalTime.now().minusHours(2),
                null,
                BigDecimal.ZERO
        );

        when(employeeService.findEntityById(1L))
                .thenReturn(employee);

        when(attendanceRepository.findByEmployeeIdAndAttendanceDate(
                eq(1L), any(LocalDate.class)))
                .thenReturn(Optional.of(attendance));

        when(attendanceRepository.save(any(Attendance.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AttendanceResponse response = attendanceService.checkOut(
                1L, "Finished work", adminAuth
        );

        assertNotNull(response.getCheckOutTime());
        assertNotNull(response.getWorkingHours());
        assertTrue(response.getWorkingHours().compareTo(BigDecimal.ZERO) > 0);
        assertEquals("Finished work", response.getNotes());

        verify(attendanceRepository).save(attendance);
    }

    @Test
    void shouldNotCheckOutWithoutExistingAttendance() {

        when(employeeService.findEntityById(1L))
                .thenReturn(employee);

        when(attendanceRepository.findByEmployeeIdAndAttendanceDate(
                eq(1L), any(LocalDate.class)))
                .thenReturn(Optional.empty());

        assertThrows(
                BusinessException.class,
                () -> attendanceService.checkOut(1L, null, adminAuth)
        );

        verify(attendanceRepository, never()).save(any());
    }

    @Test
    void shouldNotCheckOutEmployeeMarkedAbsent() {

        Attendance attendance = createAttendance(
                AttendanceStatus.ABSENT,
                null,
                null,
                BigDecimal.ZERO
        );

        when(employeeService.findEntityById(1L))
                .thenReturn(employee);

        when(attendanceRepository.findByEmployeeIdAndAttendanceDate(
                eq(1L), any(LocalDate.class)))
                .thenReturn(Optional.of(attendance));

        assertThrows(
                BusinessException.class,
                () -> attendanceService.checkOut(1L, null, adminAuth)
        );

        verify(attendanceRepository, never()).save(any());
    }

    @Test
    void shouldNotCheckOutWithoutCheckInTime() {

        Attendance attendance = createAttendance(
                AttendanceStatus.PRESENT,
                null,
                null,
                BigDecimal.ZERO
        );

        when(employeeService.findEntityById(1L))
                .thenReturn(employee);

        when(attendanceRepository.findByEmployeeIdAndAttendanceDate(
                eq(1L), any(LocalDate.class)))
                .thenReturn(Optional.of(attendance));

        assertThrows(
                BusinessException.class,
                () -> attendanceService.checkOut(1L, null, adminAuth)
        );

        verify(attendanceRepository, never()).save(any());
    }

    @Test
    void shouldNotAllowDuplicateCheckOut() {

        Attendance attendance = createAttendance(
                AttendanceStatus.PRESENT,
                LocalTime.of(9, 0),
                LocalTime.of(17, 0),
                new BigDecimal("8.00")
        );

        when(employeeService.findEntityById(1L))
                .thenReturn(employee);

        when(attendanceRepository.findByEmployeeIdAndAttendanceDate(
                eq(1L), any(LocalDate.class)))
                .thenReturn(Optional.of(attendance));

        assertThrows(
                BusinessException.class,
                () -> attendanceService.checkOut(1L, null, adminAuth)
        );

        verify(attendanceRepository, never()).save(any());
    }

    // --------------------------------------------------
    // RECORD ATTENDANCE TESTS
    // --------------------------------------------------

    @Test
    void shouldSuccessfullyRecordAttendance() {

        AttendanceRecordRequest request = createRequest(
                AttendanceStatus.PRESENT,
                LocalTime.of(9, 0),
                LocalTime.of(17, 0)
        );

        when(employeeService.findEntityById(1L))
                .thenReturn(employee);

        when(attendanceRepository.findByEmployeeIdAndAttendanceDate(
                1L, request.getAttendanceDate()))
                .thenReturn(Optional.empty());

        when(attendanceRepository.save(any(Attendance.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AttendanceResponse response =
                attendanceService.recordAttendance(request);

        assertNotNull(response);
        assertEquals(AttendanceStatus.PRESENT, response.getStatus());
        assertEquals(new BigDecimal("8.00"), response.getWorkingHours());
    }

    @Test
    void shouldRecordAbsentAttendanceWithoutTimes() {

        AttendanceRecordRequest request = createRequest(
                AttendanceStatus.ABSENT,
                LocalTime.of(9, 0),
                LocalTime.of(17, 0)
        );

        when(employeeService.findEntityById(1L))
                .thenReturn(employee);

        when(attendanceRepository.findByEmployeeIdAndAttendanceDate(
                1L, request.getAttendanceDate()))
                .thenReturn(Optional.empty());

        when(attendanceRepository.save(any(Attendance.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AttendanceResponse response =
                attendanceService.recordAttendance(request);

        assertEquals(AttendanceStatus.ABSENT, response.getStatus());
        assertNull(response.getCheckInTime());
        assertNull(response.getCheckOutTime());
        assertEquals(BigDecimal.ZERO.setScale(2), response.getWorkingHours());
    }

    @Test
    void shouldRejectCheckOutTimeWithoutCheckInTime() {

        AttendanceRecordRequest request = createRequest(
                AttendanceStatus.PRESENT,
                null,
                LocalTime.of(17, 0)
        );

        when(employeeService.findEntityById(1L))
                .thenReturn(employee);

        when(attendanceRepository.findByEmployeeIdAndAttendanceDate(
                1L, request.getAttendanceDate()))
                .thenReturn(Optional.empty());

        assertThrows(
                BusinessException.class,
                () -> attendanceService.recordAttendance(request)
        );

        verify(attendanceRepository, never()).save(any());
    }

    @Test
    void shouldUpdateExistingAttendanceRecord() {

        Attendance existing = createAttendance(
                AttendanceStatus.PRESENT,
                LocalTime.of(9, 0),
                LocalTime.of(17, 0),
                new BigDecimal("8.00")
        );

        AttendanceRecordRequest request = createRequest(
                AttendanceStatus.HALF_DAY,
                LocalTime.of(9, 0),
                LocalTime.of(13, 0)
        );

        when(attendanceRepository.findById(1L))
                .thenReturn(Optional.of(existing));

        when(attendanceRepository.save(any(Attendance.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AttendanceResponse response =
                attendanceService.updateAttendance(1L, request);

        assertEquals(AttendanceStatus.HALF_DAY, response.getStatus());
        assertEquals(new BigDecimal("4.00"), response.getWorkingHours());
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonExistingAttendance() {

        AttendanceRecordRequest request = createRequest(
                AttendanceStatus.PRESENT,
                LocalTime.of(9, 0),
                LocalTime.of(17, 0)
        );

        when(attendanceRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> attendanceService.updateAttendance(999L, request)
        );

        verify(attendanceRepository, never()).save(any());
    }

    // --------------------------------------------------
    // ATTENDANCE HISTORY TESTS
    // --------------------------------------------------

    @Test
    void shouldGetAttendanceHistoryForAdmin() {

        Attendance attendance = createAttendance(
                AttendanceStatus.PRESENT,
                LocalTime.of(9, 0),
                LocalTime.of(17, 0),
                new BigDecimal("8.00")
        );

        when(attendanceRepository.findFiltered(
                isNull(), isNull(), isNull(), isNull()))
                .thenReturn(List.of(attendance));

        List<AttendanceResponse> result =
                attendanceService.getAttendanceHistory(
                        null, null, null, null, adminAuth
                );

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getEmployeeId());
        assertEquals("John Smith", result.get(0).getEmployeeName());
    }

    @Test
    void shouldRestrictEmployeeToTheirOwnAttendanceHistory() {

        Attendance attendance = createAttendance(
                AttendanceStatus.PRESENT,
                LocalTime.of(9, 0),
                LocalTime.of(17, 0),
                new BigDecimal("8.00")
        );

        when(employeeService.findOptionalByEmail("john@example.com"))
                .thenReturn(Optional.of(employee));

        when(attendanceRepository.findFiltered(
                eq(1L), isNull(), isNull(), isNull()))
                .thenReturn(List.of(attendance));

        List<AttendanceResponse> result =
                attendanceService.getAttendanceHistory(
                        2L, null, null, null, employeeAuth
                );

        assertEquals(1, result.size());

        verify(attendanceRepository).findFiltered(
                1L, null, null, null
        );
    }

    @Test
    void shouldReturnEmptyHistoryWhenEmployeeProfileDoesNotExist() {

        when(employeeService.findOptionalByEmail("john@example.com"))
                .thenReturn(Optional.empty());

        List<AttendanceResponse> result =
                attendanceService.getAttendanceHistory(
                        null, null, null, null, employeeAuth
                );

        assertTrue(result.isEmpty());

        verify(attendanceRepository, never()).findFiltered(
                any(), any(), any(), any()
        );
    }

    // --------------------------------------------------
    // TODAY'S ATTENDANCE TESTS
    // --------------------------------------------------

    @Test
    void shouldGetMyTodayAttendance() {

        Attendance attendance = createAttendance(
                AttendanceStatus.PRESENT,
                LocalTime.of(9, 0),
                null,
                BigDecimal.ZERO
        );

        when(employeeService.findOptionalByEmail("john@example.com"))
                .thenReturn(Optional.of(employee));

        when(attendanceRepository.findByEmployeeIdAndAttendanceDate(
                eq(1L), any(LocalDate.class)))
                .thenReturn(Optional.of(attendance));

        AttendanceResponse response =
                attendanceService.getMyTodayAttendance(employeeAuth);

        assertNotNull(response);
        assertEquals(AttendanceStatus.PRESENT, response.getStatus());
    }

    @Test
    void shouldReturnNullWhenNoTodayAttendanceExists() {

        when(employeeService.findOptionalByEmail("john@example.com"))
                .thenReturn(Optional.of(employee));

        when(attendanceRepository.findByEmployeeIdAndAttendanceDate(
                eq(1L), any(LocalDate.class)))
                .thenReturn(Optional.empty());

        AttendanceResponse response =
                attendanceService.getMyTodayAttendance(employeeAuth);

        assertNull(response);
    }

    @Test
    void shouldReturnNullWhenEmployeeProfileDoesNotExistForToday() {

        when(employeeService.findOptionalByEmail("john@example.com"))
                .thenReturn(Optional.empty());

        AttendanceResponse response =
                attendanceService.getMyTodayAttendance(employeeAuth);

        assertNull(response);

        verify(attendanceRepository, never())
                .findByEmployeeIdAndAttendanceDate(any(), any());
    }

    // --------------------------------------------------
    // ATTENDANCE SUMMARY TESTS
    // --------------------------------------------------

    @Test
    void shouldCalculateAttendanceSummary() {

        List<Attendance> records = List.of(
                createAttendance(
                        AttendanceStatus.PRESENT,
                        null, null, new BigDecimal("8.00")
                ),
                createAttendance(
                        AttendanceStatus.ABSENT,
                        null, null, BigDecimal.ZERO
                ),
                createAttendance(
                        AttendanceStatus.HALF_DAY,
                        null, null, new BigDecimal("4.00")
                ),
                createAttendance(
                        AttendanceStatus.LATE,
                        null, null, new BigDecimal("7.00")
                ),
                createAttendance(
                        AttendanceStatus.ON_LEAVE,
                        null, null, BigDecimal.ZERO
                )
        );

        when(attendanceRepository.findFiltered(
                isNull(), isNull(), isNull(), isNull()))
                .thenReturn(records);

        AttendanceSummaryResponse summary =
                attendanceService.getAttendanceSummary(
                        null, null, null, adminAuth
                );

        assertEquals(5, summary.getTotalRecords());
        assertEquals(1, summary.getPresentDays());
        assertEquals(1, summary.getAbsentDays());
        assertEquals(1, summary.getHalfDays());
        assertEquals(1, summary.getLateDays());
        assertEquals(1, summary.getOnLeaveDays());

        assertEquals(
                new BigDecimal("19.00"),
                summary.getTotalWorkingHours()
        );

        assertEquals(
                new BigDecimal("6.33"),
                summary.getAverageWorkingHours()
        );
    }

    @Test
    void shouldReturnZeroSummaryWhenEmployeeProfileDoesNotExist() {

        when(employeeService.findOptionalByEmail("john@example.com"))
                .thenReturn(Optional.empty());

        AttendanceSummaryResponse summary =
                attendanceService.getAttendanceSummary(
                        null, null, null, employeeAuth
                );

        assertEquals(0, summary.getTotalRecords());
        assertEquals(0, summary.getPresentDays());
        assertEquals(0, summary.getAbsentDays());
        assertEquals(BigDecimal.ZERO, summary.getTotalWorkingHours());
        assertEquals(BigDecimal.ZERO, summary.getAverageWorkingHours());

        verify(attendanceRepository, never()).findFiltered(
                any(), any(), any(), any()
        );
    }

    // --------------------------------------------------
    // WORKING HOURS CALCULATION TESTS
    // --------------------------------------------------

    @Test
    void shouldCalculateWorkingHoursCorrectly() {

        BigDecimal result = attendanceService.calculateWorkingHours(
                LocalTime.of(9, 0),
                LocalTime.of(17, 0)
        );

        assertEquals(new BigDecimal("8.00"), result);
    }

    @Test
    void shouldCalculateWorkingHoursWithMinutes() {

        BigDecimal result = attendanceService.calculateWorkingHours(
                LocalTime.of(9, 15),
                LocalTime.of(17, 45)
        );

        assertEquals(new BigDecimal("8.50"), result);
    }

    @Test
    void shouldReturnZeroWhenCheckInTimeIsNull() {

        BigDecimal result = attendanceService.calculateWorkingHours(
                null,
                LocalTime.of(17, 0)
        );

        assertEquals(new BigDecimal("0.00"), result);
    }

    @Test
    void shouldReturnZeroWhenCheckOutTimeIsNull() {

        BigDecimal result = attendanceService.calculateWorkingHours(
                LocalTime.of(9, 0),
                null
        );

        assertEquals(new BigDecimal("0.00"), result);
    }

    @Test
    void shouldRejectCheckOutEarlierThanCheckIn() {

        assertThrows(
                BusinessException.class,
                () -> attendanceService.calculateWorkingHours(
                        LocalTime.of(17, 0),
                        LocalTime.of(9, 0)
                )
        );
    }
}
