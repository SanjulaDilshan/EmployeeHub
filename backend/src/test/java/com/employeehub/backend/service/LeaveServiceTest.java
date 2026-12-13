
package com.employeehub.backend.service;

import com.employeehub.backend.dto.LeaveBalanceResponse;
import com.employeehub.backend.dto.LeaveBalanceUpdateRequest;
import com.employeehub.backend.dto.LeaveRequestResponse;
import com.employeehub.backend.dto.LeaveSubmitRequest;
import com.employeehub.backend.entity.Employee;
import com.employeehub.backend.entity.LeaveBalance;
import com.employeehub.backend.entity.LeaveRequest;
import com.employeehub.backend.enums.EmployeeStatus;
import com.employeehub.backend.enums.LeaveStatus;
import com.employeehub.backend.enums.LeaveType;
import com.employeehub.backend.exception.BusinessException;
import com.employeehub.backend.exception.ResourceNotFoundException;
import com.employeehub.backend.repository.EmployeeRepository;
import com.employeehub.backend.repository.LeaveBalanceRepository;
import com.employeehub.backend.repository.LeaveRequestRepository;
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

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LeaveServiceTest {

    @Mock
    private LeaveRequestRepository leaveRequestRepository;

    @Mock
    private LeaveBalanceRepository leaveBalanceRepository;

    @Mock
    private EmployeeService employeeService;

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private LeaveService leaveService;

    private Employee employee;
    private LeaveBalance balance;

    private Authentication adminAuth;
    private Authentication hrAuth;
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

        balance = new LeaveBalance();
        balance.setId(1L);
        balance.setEmployee(employee);
        balance.setYear(2026);
        balance.setLeaveType(LeaveType.ANNUAL);
        balance.setTotalAllocated(20);
        balance.setUsedDays(0);

        adminAuth = createAuthentication("admin@example.com", "ROLE_ADMIN");
        hrAuth = createAuthentication("hr@example.com", "ROLE_HR");
        employeeAuth = createAuthentication("john@example.com", "ROLE_EMPLOYEE");
    }

    private Authentication createAuthentication(String email, String role) {
        return new UsernamePasswordAuthenticationToken(
                email,
                null,
                List.of(new SimpleGrantedAuthority(role))
        );
    }

    private LeaveSubmitRequest createSubmitRequest() {
        LeaveSubmitRequest request = new LeaveSubmitRequest();
        request.setLeaveType(LeaveType.ANNUAL);
        request.setStartDate(LocalDate.of(2026, 12, 20));
        request.setEndDate(LocalDate.of(2026, 12, 22));
        request.setReason(" Family vacation ");
        return request;
    }

    private LeaveRequest createLeaveRequest(LeaveStatus status) {
        LeaveRequest request = new LeaveRequest();
        request.setId(1L);
        request.setEmployee(employee);
        request.setLeaveType(LeaveType.ANNUAL);
        request.setStartDate(LocalDate.of(2026, 12, 20));
        request.setEndDate(LocalDate.of(2026, 12, 22));
        request.setTotalDays(3);
        request.setReason("Family vacation");
        request.setStatus(status);
        return request;
    }

    private void mockExistingBalance() {
        when(leaveBalanceRepository.findByEmployeeIdAndYearAndLeaveType(
                1L, 2026, LeaveType.ANNUAL
        )).thenReturn(Optional.of(balance));
    }

    // ---------------------------------------------------------
    // SUBMIT LEAVE REQUEST TESTS
    // ---------------------------------------------------------

    @Test
    void shouldSubmitLeaveRequestSuccessfully() {
        LeaveSubmitRequest request = createSubmitRequest();

        when(employeeService.findByEmail("john@example.com"))
                .thenReturn(employee);

        when(leaveRequestRepository.hasOverlappingRequest(
                1L, request.getStartDate(), request.getEndDate()
        )).thenReturn(false);

        mockExistingBalance();

        when(leaveRequestRepository.save(any(LeaveRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LeaveRequestResponse response =
                leaveService.submitLeaveRequest(request, employeeAuth);

        assertNotNull(response);
        assertEquals(1L, response.getEmployeeId());
        assertEquals(LeaveType.ANNUAL, response.getLeaveType());
        assertEquals(3, response.getTotalDays());
        assertEquals("Family vacation", response.getReason());
        assertEquals(LeaveStatus.PENDING, response.getStatus());

        verify(leaveRequestRepository).save(any(LeaveRequest.class));
    }

    @Test
    void shouldSubmitLeaveRequestForSpecifiedEmployee() {
        LeaveSubmitRequest request = createSubmitRequest();
        request.setEmployeeId(1L);

        when(employeeService.findEntityById(1L)).thenReturn(employee);

        when(leaveRequestRepository.hasOverlappingRequest(
                anyLong(), any(), any()
        )).thenReturn(false);

        mockExistingBalance();

        when(leaveRequestRepository.save(any(LeaveRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LeaveRequestResponse response =
                leaveService.submitLeaveRequest(request, adminAuth);

        assertNotNull(response);
        assertEquals(LeaveStatus.PENDING, response.getStatus());

        verify(employeeService).findEntityById(1L);
    }

    @Test
    void shouldRejectLeaveRequestFromInactiveEmployee() {
        when(employee.getStatus()).thenReturn(EmployeeStatus.INACTIVE);
        when(employeeService.findByEmail("john@example.com"))
                .thenReturn(employee);

        LeaveSubmitRequest request = createSubmitRequest();

        assertThrows(BusinessException.class,
                () -> leaveService.submitLeaveRequest(request, employeeAuth));

        verify(leaveRequestRepository, never()).save(any());
    }

    @Test
    void shouldRejectEndDateEarlierThanStartDate() {
        LeaveSubmitRequest request = createSubmitRequest();
        request.setStartDate(LocalDate.of(2026, 12, 25));
        request.setEndDate(LocalDate.of(2026, 12, 20));

        when(employeeService.findByEmail("john@example.com"))
                .thenReturn(employee);

        assertThrows(BusinessException.class,
                () -> leaveService.submitLeaveRequest(request, employeeAuth));

        verify(leaveRequestRepository, never()).save(any());
    }

    @Test
    void shouldRejectOverlappingLeaveRequest() {
        LeaveSubmitRequest request = createSubmitRequest();

        when(employeeService.findByEmail("john@example.com"))
                .thenReturn(employee);

        when(leaveRequestRepository.hasOverlappingRequest(
                anyLong(), any(), any()
        )).thenReturn(true);

        assertThrows(BusinessException.class,
                () -> leaveService.submitLeaveRequest(request, employeeAuth));

        verify(leaveRequestRepository, never()).save(any());
    }

    @Test
    void shouldRejectRequestWhenLeaveBalanceIsInsufficient() {
        LeaveSubmitRequest request = createSubmitRequest();

        when(employeeService.findByEmail("john@example.com"))
                .thenReturn(employee);

        when(leaveRequestRepository.hasOverlappingRequest(
                anyLong(), any(), any()
        )).thenReturn(false);

        balance.setTotalAllocated(2);
        mockExistingBalance();

        assertThrows(BusinessException.class,
                () -> leaveService.submitLeaveRequest(request, employeeAuth));

        verify(leaveRequestRepository, never()).save(any());
    }

    @Test
    void shouldRejectEmployeeSubmittingForAnotherEmployee() {
        Employee anotherEmployee = mock(Employee.class);

        when(anotherEmployee.getEmail()).thenReturn("another@example.com");
        when(employeeService.findEntityById(2L)).thenReturn(anotherEmployee);

        LeaveSubmitRequest request = createSubmitRequest();
        request.setEmployeeId(2L);

        assertThrows(AccessDeniedException.class,
                () -> leaveService.submitLeaveRequest(request, employeeAuth));

        verify(leaveRequestRepository, never()).save(any());
    }

    @Test
    void shouldInitializeBalanceWhenBalanceDoesNotExist() {
        LeaveSubmitRequest request = createSubmitRequest();

        when(employeeService.findByEmail("john@example.com"))
                .thenReturn(employee);

        when(leaveRequestRepository.hasOverlappingRequest(
                anyLong(), any(), any()
        )).thenReturn(false);

        when(leaveBalanceRepository.findByEmployeeIdAndYearAndLeaveType(
                1L, 2026, LeaveType.ANNUAL
        )).thenReturn(Optional.empty(), Optional.of(balance));

        when(leaveRequestRepository.save(any(LeaveRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LeaveRequestResponse response =
                leaveService.submitLeaveRequest(request, employeeAuth);

        assertNotNull(response);

        verify(employeeService).initializeDefaultLeaveBalances(employee, 2026);
    }

    @Test
    void shouldThrowWhenBalanceCannotBeInitialized() {
        LeaveSubmitRequest request = createSubmitRequest();

        when(employeeService.findByEmail("john@example.com"))
                .thenReturn(employee);

        when(leaveRequestRepository.hasOverlappingRequest(
                anyLong(), any(), any()
        )).thenReturn(false);

        when(leaveBalanceRepository.findByEmployeeIdAndYearAndLeaveType(
                1L, 2026, LeaveType.ANNUAL
        )).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> leaveService.submitLeaveRequest(request, employeeAuth));

        verify(leaveRequestRepository, never()).save(any());
    }

    // ---------------------------------------------------------
    // APPROVE LEAVE REQUEST TESTS
    // ---------------------------------------------------------

    @Test
    void shouldApproveLeaveRequestSuccessfully() {
        LeaveRequest request = createLeaveRequest(LeaveStatus.PENDING);

        when(leaveRequestRepository.findById(1L))
                .thenReturn(Optional.of(request));

        mockExistingBalance();

        when(leaveRequestRepository.save(any(LeaveRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LeaveRequestResponse response =
                leaveService.approveLeaveRequest(1L, " Approved ", adminAuth);

        assertEquals(LeaveStatus.APPROVED, response.getStatus());
        assertEquals(3, balance.getUsedDays());
        assertEquals("admin@example.com", response.getReviewedBy());
        assertEquals("Approved", response.getReviewComment());
        assertNotNull(response.getReviewedAt());

        verify(leaveBalanceRepository).save(balance);
        verify(leaveRequestRepository).save(request);
    }

    @Test
    void shouldRejectApprovalWhenRequestIsNotPending() {
        LeaveRequest request = createLeaveRequest(LeaveStatus.APPROVED);

        when(leaveRequestRepository.findById(1L))
                .thenReturn(Optional.of(request));

        assertThrows(BusinessException.class,
                () -> leaveService.approveLeaveRequest(1L, null, adminAuth));

        verify(leaveBalanceRepository, never()).save(any());
    }

    @Test
    void shouldRejectApprovalWhenBalanceIsInsufficient() {
        LeaveRequest request = createLeaveRequest(LeaveStatus.PENDING);

        when(leaveRequestRepository.findById(1L))
                .thenReturn(Optional.of(request));

        balance.setTotalAllocated(2);
        mockExistingBalance();

        assertThrows(BusinessException.class,
                () -> leaveService.approveLeaveRequest(1L, null, adminAuth));

        verify(leaveBalanceRepository, never()).save(any());
        verify(leaveRequestRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenApprovingNonexistentRequest() {
        when(leaveRequestRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> leaveService.approveLeaveRequest(999L, null, adminAuth));
    }

    // ---------------------------------------------------------
    // REJECT LEAVE REQUEST TESTS
    // ---------------------------------------------------------

    @Test
    void shouldRejectLeaveRequestSuccessfully() {
        LeaveRequest request = createLeaveRequest(LeaveStatus.PENDING);

        when(leaveRequestRepository.findById(1L))
                .thenReturn(Optional.of(request));

        when(leaveRequestRepository.save(any(LeaveRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LeaveRequestResponse response =
                leaveService.rejectLeaveRequest(1L, " Not approved ", hrAuth);

        assertEquals(LeaveStatus.REJECTED, response.getStatus());
        assertEquals("hr@example.com", response.getReviewedBy());
        assertEquals("Not approved", response.getReviewComment());
        assertNotNull(response.getReviewedAt());

        verify(leaveRequestRepository).save(request);
        verify(leaveBalanceRepository, never()).save(any());
    }

    @Test
    void shouldRejectRejectionWhenRequestIsNotPending() {
        LeaveRequest request = createLeaveRequest(LeaveStatus.REJECTED);

        when(leaveRequestRepository.findById(1L))
                .thenReturn(Optional.of(request));

        assertThrows(BusinessException.class,
                () -> leaveService.rejectLeaveRequest(1L, null, adminAuth));

        verify(leaveRequestRepository, never()).save(any());
    }

    @Test
    void shouldSetReviewCommentToNullWhenBlank() {
        LeaveRequest request = createLeaveRequest(LeaveStatus.PENDING);

        when(leaveRequestRepository.findById(1L))
                .thenReturn(Optional.of(request));

        when(leaveRequestRepository.save(any(LeaveRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LeaveRequestResponse response =
                leaveService.rejectLeaveRequest(1L, "   ", adminAuth);

        assertNull(response.getReviewComment());
    }

    // ---------------------------------------------------------
    // CANCEL LEAVE REQUEST TESTS
    // ---------------------------------------------------------

    @Test
    void shouldCancelOwnPendingLeaveRequest() {
        LeaveRequest request = createLeaveRequest(LeaveStatus.PENDING);

        when(leaveRequestRepository.findById(1L))
                .thenReturn(Optional.of(request));

        when(leaveRequestRepository.save(any(LeaveRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LeaveRequestResponse response =
                leaveService.cancelLeaveRequest(1L, employeeAuth);

        assertEquals(LeaveStatus.CANCELLED, response.getStatus());

        verify(leaveRequestRepository).save(request);
    }

    @Test
    void shouldPreventEmployeeCancellingAnotherEmployeesRequest() {
        LeaveRequest request = createLeaveRequest(LeaveStatus.PENDING);

        Employee anotherEmployee = mock(Employee.class);
        when(anotherEmployee.getEmail()).thenReturn("another@example.com");
        request.setEmployee(anotherEmployee);

        when(leaveRequestRepository.findById(1L))
                .thenReturn(Optional.of(request));

        assertThrows(AccessDeniedException.class,
                () -> leaveService.cancelLeaveRequest(1L, employeeAuth));

        verify(leaveRequestRepository, never()).save(any());
    }

    @Test
    void shouldRejectCancellationWhenRequestIsNotPending() {
        LeaveRequest request = createLeaveRequest(LeaveStatus.APPROVED);

        when(leaveRequestRepository.findById(1L))
                .thenReturn(Optional.of(request));

        assertThrows(BusinessException.class,
                () -> leaveService.cancelLeaveRequest(1L, employeeAuth));

        verify(leaveRequestRepository, never()).save(any());
    }

    // ---------------------------------------------------------
    // LEAVE HISTORY TESTS
    // ---------------------------------------------------------

    @Test
    void shouldReturnLeaveHistoryForAdmin() {
        LeaveRequest request = createLeaveRequest(LeaveStatus.PENDING);

        when(leaveRequestRepository.findFiltered(
                null, null, null
        )).thenReturn(List.of(request));

        List<LeaveRequestResponse> result =
                leaveService.getLeaveHistory(null, null, null, adminAuth);

        assertEquals(1, result.size());
        assertEquals(LeaveStatus.PENDING, result.get(0).getStatus());
        assertEquals("John Smith", result.get(0).getEmployeeName());
    }

    @Test
    void shouldFilterLeaveHistoryForEmployee() {
        LeaveRequest request = createLeaveRequest(LeaveStatus.PENDING);

        when(employeeService.findOptionalByEmail("john@example.com"))
                .thenReturn(Optional.of(employee));

        when(leaveRequestRepository.findFiltered(
                1L, LeaveStatus.PENDING, LeaveType.ANNUAL
        )).thenReturn(List.of(request));

        List<LeaveRequestResponse> result =
                leaveService.getLeaveHistory(
                        null,
                        LeaveStatus.PENDING,
                        LeaveType.ANNUAL,
                        employeeAuth
                );

        assertEquals(1, result.size());

        verify(leaveRequestRepository).findFiltered(
                1L, LeaveStatus.PENDING, LeaveType.ANNUAL
        );
    }

    @Test
    void shouldReturnEmptyHistoryWhenEmployeeProfileDoesNotExist() {
        when(employeeService.findOptionalByEmail("john@example.com"))
                .thenReturn(Optional.empty());

        List<LeaveRequestResponse> result =
                leaveService.getLeaveHistory(null, null, null, employeeAuth);

        assertTrue(result.isEmpty());

        verify(leaveRequestRepository, never()).findFiltered(
                any(), any(), any()
        );
    }

    // ---------------------------------------------------------
    // LEAVE BALANCE RETRIEVAL TESTS
    // ---------------------------------------------------------

    @Test
    void shouldReturnLeaveBalancesForSpecificEmployee() {
        when(employeeService.findEntityById(1L)).thenReturn(employee);

        when(leaveBalanceRepository.findByEmployeeIdAndYearOrderByLeaveTypeAsc(
                1L, 2026
        )).thenReturn(List.of(balance));

        List<LeaveBalanceResponse> result =
                leaveService.getLeaveBalances(1L, 2026, adminAuth);

        assertEquals(1, result.size());
        assertEquals(20, result.get(0).getTotalAllocated());
        assertEquals(0, result.get(0).getUsedDays());
        assertEquals(20, result.get(0).getRemainingDays());

        verify(employeeService).initializeDefaultLeaveBalances(employee, 2026);
    }

    @Test
    void shouldReturnEmptyBalancesWhenEmployeeProfileDoesNotExist() {
        when(employeeService.findOptionalByEmail("john@example.com"))
                .thenReturn(Optional.empty());

        List<LeaveBalanceResponse> result =
                leaveService.getLeaveBalances(null, 2026, employeeAuth);

        assertTrue(result.isEmpty());

        verify(employeeService, never()).initializeDefaultLeaveBalances(
                any(), anyInt()
        );
    }

    @Test
    

void shouldReturnBalancesForAllEmployees() {
    Employee secondEmployee = mock(Employee.class);

    when(secondEmployee.getId()).thenReturn(2L);

    when(employeeRepository.findAll())
            .thenReturn(List.of(employee, secondEmployee));

    when(leaveBalanceRepository.findByEmployeeIdAndYearOrderByLeaveTypeAsc(
            1L, 2026
    )).thenReturn(List.of(balance));

    when(leaveBalanceRepository.findByEmployeeIdAndYearOrderByLeaveTypeAsc(
            2L, 2026
    )).thenReturn(List.of());

    List<LeaveBalanceResponse> result =
            leaveService.getLeaveBalances(null, 2026, adminAuth);

    assertEquals(1, result.size());

    verify(employeeService).initializeDefaultLeaveBalances(employee, 2026);
    verify(employeeService).initializeDefaultLeaveBalances(secondEmployee, 2026);
}


    // ---------------------------------------------------------
    // UPDATE LEAVE ALLOCATION TESTS
    // ---------------------------------------------------------

    @Test
    void shouldUpdateLeaveAllocationSuccessfully() {
        LeaveBalanceUpdateRequest request = new LeaveBalanceUpdateRequest();
        request.setEmployeeId(1L);
        request.setYear(2026);
        request.setLeaveType(LeaveType.ANNUAL);
        request.setTotalAllocated(25);

        when(employeeService.findEntityById(1L)).thenReturn(employee);

        mockExistingBalance();

        when(leaveBalanceRepository.save(any(LeaveBalance.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LeaveBalanceResponse response =
                leaveService.updateLeaveAllocation(request);

        assertEquals(25, response.getTotalAllocated());
        assertEquals(0, response.getUsedDays());
        assertEquals(25, response.getRemainingDays());

        verify(leaveBalanceRepository).save(balance);
    }

    @Test
    void shouldRejectAllocationLessThanUsedDays() {
        LeaveBalanceUpdateRequest request = new LeaveBalanceUpdateRequest();
        request.setEmployeeId(1L);
        request.setYear(2026);
        request.setLeaveType(LeaveType.ANNUAL);
        request.setTotalAllocated(2);

        balance.setUsedDays(5);

        when(employeeService.findEntityById(1L)).thenReturn(employee);

        mockExistingBalance();

        assertThrows(BusinessException.class,
                () -> leaveService.updateLeaveAllocation(request));

        verify(leaveBalanceRepository, never()).save(any());
    }

    @Test
    void shouldInitializeBalanceWhenUpdatingNewAllocation() {
        LeaveBalanceUpdateRequest request = new LeaveBalanceUpdateRequest();
        request.setEmployeeId(1L);
        request.setYear(2026);
        request.setLeaveType(LeaveType.ANNUAL);
        request.setTotalAllocated(25);

        when(employeeService.findEntityById(1L)).thenReturn(employee);

        when(leaveBalanceRepository.findByEmployeeIdAndYearAndLeaveType(
                1L, 2026, LeaveType.ANNUAL
        )).thenReturn(Optional.empty(), Optional.of(balance));

        when(leaveBalanceRepository.save(any(LeaveBalance.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LeaveBalanceResponse response =
                leaveService.updateLeaveAllocation(request);

        assertEquals(25, response.getTotalAllocated());

        verify(employeeService).initializeDefaultLeaveBalances(employee, 2026);
    }
}
