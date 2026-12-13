
package com.employeehub.backend.service;

import com.employeehub.backend.entity.Employee;
import com.employeehub.backend.exception.BusinessException;
import com.employeehub.backend.exception.ResourceNotFoundException;
import com.employeehub.backend.repository.AttendanceRepository;
import com.employeehub.backend.repository.EmployeeRepository;
import com.employeehub.backend.repository.LeaveBalanceRepository;
import com.employeehub.backend.repository.LeaveRequestRepository;
import com.employeehub.backend.repository.SalaryRecordRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private DepartmentService departmentService;

    @Mock
    private AttendanceRepository attendanceRepository;

    @Mock
    private LeaveRequestRepository leaveRequestRepository;

    @Mock
    private LeaveBalanceRepository leaveBalanceRepository;

    @Mock
    private SalaryRecordRepository salaryRecordRepository;

    @InjectMocks
    private EmployeeService employeeService;

    // Test 1: Find employee by ID successfully
    @Test
    void shouldFindEmployeeById() {

        Employee employee = mock(Employee.class);

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        Employee result = employeeService.findEntityById(1L);

        assertNotNull(result);
        assertEquals(employee, result);

        verify(employeeRepository).findById(1L);
    }

    // Test 2: Employee ID does not exist
    @Test
    void shouldThrowExceptionWhenEmployeeIdNotFound() {

        when(employeeRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> employeeService.findEntityById(999L)
        );

        verify(employeeRepository).findById(999L);
    }

    // Test 3: Find employee by email successfully
    @Test
    void shouldFindEmployeeByEmail() {

        Employee employee = mock(Employee.class);

        when(employeeRepository.findByEmailIgnoreCase("john@example.com"))
                .thenReturn(Optional.of(employee));

        Employee result = employeeService.findByEmail("john@example.com");

        assertNotNull(result);
        assertEquals(employee, result);

        verify(employeeRepository)
                .findByEmailIgnoreCase("john@example.com");
    }

    // Test 4: Email does not belong to an employee
    @Test
    void shouldThrowExceptionWhenEmployeeEmailNotFound() {

        when(employeeRepository.findByEmailIgnoreCase("unknown@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> employeeService.findByEmail("unknown@example.com")
        );

        verify(employeeRepository)
                .findByEmailIgnoreCase("unknown@example.com");
    }

    // Test 5: Find optional employee by email
    @Test
    void shouldReturnOptionalEmployeeByEmail() {

        Employee employee = mock(Employee.class);

        when(employeeRepository.findByEmailIgnoreCase("john@example.com"))
                .thenReturn(Optional.of(employee));

        Optional<Employee> result =
                employeeService.findOptionalByEmail("john@example.com");

        assertTrue(result.isPresent());
        assertEquals(employee, result.get());
    }

    // Test 6: Optional employee is empty when email does not exist
    @Test
    void shouldReturnEmptyOptionalForUnknownEmail() {

        when(employeeRepository.findByEmailIgnoreCase("unknown@example.com"))
                .thenReturn(Optional.empty());

        Optional<Employee> result =
                employeeService.findOptionalByEmail("unknown@example.com");

        assertTrue(result.isEmpty());
    }

    // Test 7: Prevent deleting an employee with attendance records
    @Test
    void shouldPreventDeletingEmployeeWithAttendanceRecords() {

        Employee employee = mock(Employee.class);

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(attendanceRepository.existsByEmployeeId(1L))
                .thenReturn(true);

        assertThrows(
                BusinessException.class,
                () -> employeeService.deleteEmployee(1L)
        );

        verify(employeeRepository, never()).delete(any(Employee.class));
    }

    // Test 8: Prevent deleting an employee with leave records
    @Test
    void shouldPreventDeletingEmployeeWithLeaveRecords() {

        Employee employee = mock(Employee.class);

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(attendanceRepository.existsByEmployeeId(1L))
                .thenReturn(false);

        when(leaveRequestRepository.existsByEmployeeId(1L))
                .thenReturn(true);

        assertThrows(
                BusinessException.class,
                () -> employeeService.deleteEmployee(1L)
        );

        verify(employeeRepository, never()).delete(any(Employee.class));
    }

    // Test 9: Prevent deleting an employee with salary records
    @Test
    void shouldPreventDeletingEmployeeWithSalaryRecords() {

        Employee employee = mock(Employee.class);

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(attendanceRepository.existsByEmployeeId(1L))
                .thenReturn(false);

        when(leaveRequestRepository.existsByEmployeeId(1L))
                .thenReturn(false);

        when(salaryRecordRepository.existsByEmployeeId(1L))
                .thenReturn(true);

        assertThrows(
                BusinessException.class,
                () -> employeeService.deleteEmployee(1L)
        );

        verify(employeeRepository, never()).delete(any(Employee.class));
    }

    // Test 10: Successfully delete an employee without linked records
    @Test
    void shouldDeleteEmployeeWithoutLinkedRecords() {

        Employee employee = mock(Employee.class);

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(attendanceRepository.existsByEmployeeId(1L))
                .thenReturn(false);

        when(leaveRequestRepository.existsByEmployeeId(1L))
                .thenReturn(false);

        when(salaryRecordRepository.existsByEmployeeId(1L))
                .thenReturn(false);

        when(leaveBalanceRepository.existsByEmployeeId(1L))
                .thenReturn(false);

        assertDoesNotThrow(
                () -> employeeService.deleteEmployee(1L)
        );

        verify(employeeRepository).delete(employee);
    }

    // Test 11: Do not delete an employee that does not exist
    @Test
    void shouldNotDeleteEmployeeWhenIdDoesNotExist() {

        when(employeeRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> employeeService.deleteEmployee(999L)
        );

        verify(employeeRepository, never()).delete(any(Employee.class));
    }
}
