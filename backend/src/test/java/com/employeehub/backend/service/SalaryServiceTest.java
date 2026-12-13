
package com.employeehub.backend.service;

import com.employeehub.backend.dto.SalaryRecordRequest;
import com.employeehub.backend.dto.SalaryRecordResponse;
import com.employeehub.backend.dto.SalaryReportResponse;
import com.employeehub.backend.entity.Employee;
import com.employeehub.backend.entity.SalaryRecord;
import com.employeehub.backend.enums.PaymentStatus;
import com.employeehub.backend.exception.BusinessException;
import com.employeehub.backend.exception.DuplicateResourceException;
import com.employeehub.backend.exception.ResourceNotFoundException;
import com.employeehub.backend.repository.EmployeeRepository;
import com.employeehub.backend.repository.SalaryRecordRepository;
import org.junit.jupiter.api.BeforeEach;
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
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SalaryServiceTest {

    @Mock
    private SalaryRecordRepository salaryRecordRepository;

    @Mock
    private EmployeeService employeeService;

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private SalaryService salaryService;

    private Employee employee;

    private SalaryRecordRequest request;

    private Authentication adminAuth;
    private Authentication hrAuth;
    private Authentication employeeAuth;

    @BeforeEach
    void setUp() {
        employee = mock(Employee.class);

        lenient().when(employee.getId()).thenReturn(1L);
        lenient().when(employee.getEmployeeCode()).thenReturn("EMP001");
        lenient().when(employee.getFullName()).thenReturn("John Smith");
        lenient().when(employee.getDepartment()).thenReturn("IT");
        lenient().when(employee.getPosition()).thenReturn("Software Engineer");
        lenient().when(employee.getSalary()).thenReturn(new BigDecimal("50000.00"));

        request = createRequest();

        adminAuth = authentication("admin@example.com", "ROLE_ADMIN");
        hrAuth = authentication("hr@example.com", "ROLE_HR");
        employeeAuth = authentication("john@example.com", "ROLE_EMPLOYEE");
    }

    private Authentication authentication(String email, String role) {
        return new UsernamePasswordAuthenticationToken(
                email,
                "password",
                List.of(new SimpleGrantedAuthority(role))
        );
    }

    private SalaryRecordRequest createRequest() {
        SalaryRecordRequest req = new SalaryRecordRequest();
        req.setEmployeeId(1L);
        req.setPayMonth(12);
        req.setPayYear(2026);
        req.setBaseSalary(new BigDecimal("50000.00"));
        req.setAllowances(new BigDecimal("5000.00"));
        req.setBonus(new BigDecimal("2000.00"));
        req.setDeductions(new BigDecimal("3000.00"));
        req.setPaymentStatus(PaymentStatus.PENDING);
        req.setNotes(" December salary ");
        return req;
    }

    private SalaryRecord createRecord(Long id) {
        SalaryRecord record = new SalaryRecord();
        record.setId(id);
        record.setEmployee(employee);
        record.setPayMonth(12);
        record.setPayYear(2026);
        record.setBaseSalary(new BigDecimal("50000.00"));
        record.setAllowances(new BigDecimal("5000.00"));
        record.setBonus(new BigDecimal("2000.00"));
        record.setDeductions(new BigDecimal("3000.00"));
        record.setNetSalary(new BigDecimal("54000.00"));
        record.setPaymentStatus(PaymentStatus.PENDING);
        record.setNotes("December salary");
        return record;
    }

    // ---------------------------------------------------------
    // CREATE SALARY RECORD TESTS
    // ---------------------------------------------------------

    @Test
    void shouldCreateSalaryRecordSuccessfully() {
        when(employeeService.findEntityById(1L)).thenReturn(employee);
        when(salaryRecordRepository.findByEmployeeIdAndPayMonthAndPayYear(
                1L, 12, 2026
        )).thenReturn(Optional.empty());

        when(salaryRecordRepository.save(any(SalaryRecord.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        SalaryRecordResponse response =
                salaryService.createSalaryRecord(request);

        assertNotNull(response);
        assertEquals(1L, response.getEmployeeId());
        assertEquals("EMP001", response.getEmployeeCode());
        assertEquals("John Smith", response.getEmployeeName());
        assertEquals(new BigDecimal("50000.00"), response.getBaseSalary());
        assertEquals(new BigDecimal("5000.00"), response.getAllowances());
        assertEquals(new BigDecimal("2000.00"), response.getBonus());
        assertEquals(new BigDecimal("3000.00"), response.getDeductions());
        assertEquals(new BigDecimal("54000.00"), response.getNetSalary());
        assertEquals(PaymentStatus.PENDING, response.getPaymentStatus());

        verify(salaryRecordRepository).save(any(SalaryRecord.class));
    }

    @Test
    void shouldRejectDuplicateSalaryRecord() {
        when(employeeService.findEntityById(1L)).thenReturn(employee);
        when(salaryRecordRepository.findByEmployeeIdAndPayMonthAndPayYear(
                1L, 12, 2026
        )).thenReturn(Optional.of(createRecord(10L)));

        assertThrows(
                DuplicateResourceException.class,
                () -> salaryService.createSalaryRecord(request)
        );

        verify(salaryRecordRepository, never()).save(any());
    }

    @Test
    void shouldUseEmployeeBaseSalaryWhenRequestBaseSalaryIsNull() {
        request.setBaseSalary(null);

        when(employeeService.findEntityById(1L)).thenReturn(employee);
        when(salaryRecordRepository.findByEmployeeIdAndPayMonthAndPayYear(
                1L, 12, 2026
        )).thenReturn(Optional.empty());

        when(salaryRecordRepository.save(any(SalaryRecord.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        SalaryRecordResponse response =
                salaryService.createSalaryRecord(request);

        assertEquals(new BigDecimal("50000.00"), response.getBaseSalary());
    }

    @Test
    void shouldRejectZeroBaseSalary() {
        request.setBaseSalary(BigDecimal.ZERO);

        when(employeeService.findEntityById(1L)).thenReturn(employee);
        when(salaryRecordRepository.findByEmployeeIdAndPayMonthAndPayYear(
                1L, 12, 2026
        )).thenReturn(Optional.empty());

        assertThrows(
                BusinessException.class,
                () -> salaryService.createSalaryRecord(request)
        );

        verify(salaryRecordRepository, never()).save(any());
    }

    @Test
    void shouldRejectNegativeBaseSalary() {
        request.setBaseSalary(new BigDecimal("-1000"));

        when(employeeService.findEntityById(1L)).thenReturn(employee);
        when(salaryRecordRepository.findByEmployeeIdAndPayMonthAndPayYear(
                1L, 12, 2026
        )).thenReturn(Optional.empty());

        assertThrows(
                BusinessException.class,
                () -> salaryService.createSalaryRecord(request)
        );
    }

    @Test
    void shouldRejectNullBaseSalaryWhenEmployeeSalaryIsNull() {
        request.setBaseSalary(null);
        when(employee.getSalary()).thenReturn(null);

        when(employeeService.findEntityById(1L)).thenReturn(employee);
        when(salaryRecordRepository.findByEmployeeIdAndPayMonthAndPayYear(
                1L, 12, 2026
        )).thenReturn(Optional.empty());

        assertThrows(
                BusinessException.class,
                () -> salaryService.createSalaryRecord(request)
        );
    }

    @Test
    void shouldRejectNegativeNetSalary() {
        request.setBaseSalary(new BigDecimal("1000"));
        request.setAllowances(BigDecimal.ZERO);
        request.setBonus(BigDecimal.ZERO);
        request.setDeductions(new BigDecimal("1500"));

        when(employeeService.findEntityById(1L)).thenReturn(employee);
        when(salaryRecordRepository.findByEmployeeIdAndPayMonthAndPayYear(
                1L, 12, 2026
        )).thenReturn(Optional.empty());

        assertThrows(
                BusinessException.class,
                () -> salaryService.createSalaryRecord(request)
        );

        verify(salaryRecordRepository, never()).save(any());
    }

    @Test
    void shouldAllowZeroNetSalary() {
        request.setBaseSalary(new BigDecimal("1000"));
        request.setAllowances(BigDecimal.ZERO);
        request.setBonus(BigDecimal.ZERO);
        request.setDeductions(new BigDecimal("1000"));

        when(employeeService.findEntityById(1L)).thenReturn(employee);
        when(salaryRecordRepository.findByEmployeeIdAndPayMonthAndPayYear(
                1L, 12, 2026
        )).thenReturn(Optional.empty());

        when(salaryRecordRepository.save(any(SalaryRecord.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        SalaryRecordResponse response =
                salaryService.createSalaryRecord(request);

        assertEquals(BigDecimal.ZERO.setScale(2), response.getNetSalary());
    }

    @Test
    void shouldSetPaymentDateWhenCreatingPaidSalaryWithoutDate() {
        request.setPaymentStatus(PaymentStatus.PAID);
        request.setPaymentDate(null);

        when(employeeService.findEntityById(1L)).thenReturn(employee);
        when(salaryRecordRepository.findByEmployeeIdAndPayMonthAndPayYear(
                1L, 12, 2026
        )).thenReturn(Optional.empty());

        when(salaryRecordRepository.save(any(SalaryRecord.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        SalaryRecordResponse response =
                salaryService.createSalaryRecord(request);

        assertEquals(PaymentStatus.PAID, response.getPaymentStatus());
        assertEquals(LocalDate.now(), response.getPaymentDate());
    }

    @Test
    void shouldClearPaymentDateWhenCreatingPendingSalary() {
        request.setPaymentStatus(PaymentStatus.PENDING);
        request.setPaymentDate(LocalDate.of(2026, 12, 10));

        when(employeeService.findEntityById(1L)).thenReturn(employee);
        when(salaryRecordRepository.findByEmployeeIdAndPayMonthAndPayYear(
                1L, 12, 2026
        )).thenReturn(Optional.empty());

        when(salaryRecordRepository.save(any(SalaryRecord.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        SalaryRecordResponse response =
                salaryService.createSalaryRecord(request);

        assertEquals(PaymentStatus.PENDING, response.getPaymentStatus());
        assertNull(response.getPaymentDate());
    }

    @Test
    void shouldTrimSalaryNotes() {
        when(employeeService.findEntityById(1L)).thenReturn(employee);
        when(salaryRecordRepository.findByEmployeeIdAndPayMonthAndPayYear(
                1L, 12, 2026
        )).thenReturn(Optional.empty());

        when(salaryRecordRepository.save(any(SalaryRecord.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        SalaryRecordResponse response =
                salaryService.createSalaryRecord(request);

        assertEquals("December salary", response.getNotes());
    }

    @Test
    void shouldSetBlankNotesToNull() {
        request.setNotes("   ");

        when(employeeService.findEntityById(1L)).thenReturn(employee);
        when(salaryRecordRepository.findByEmployeeIdAndPayMonthAndPayYear(
                1L, 12, 2026
        )).thenReturn(Optional.empty());

        when(salaryRecordRepository.save(any(SalaryRecord.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        SalaryRecordResponse response =
                salaryService.createSalaryRecord(request);

        assertNull(response.getNotes());
    }

    @Test
    void shouldSyncBaseSalaryWithEmployeeWhenRequested() {
        request.setSyncBaseSalary(true);
        request.setBaseSalary(new BigDecimal("60000"));

        when(employeeService.findEntityById(1L)).thenReturn(employee);
        when(salaryRecordRepository.findByEmployeeIdAndPayMonthAndPayYear(
                1L, 12, 2026
        )).thenReturn(Optional.empty());

        when(salaryRecordRepository.save(any(SalaryRecord.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        salaryService.createSalaryRecord(request);

        verify(employee).setSalary(new BigDecimal("60000.00"));
        verify(employeeRepository).save(employee);
    }

    @Test
    void shouldNotSyncBaseSalaryWhenNotRequested() {
        request.setSyncBaseSalary(false);

        when(employeeService.findEntityById(1L)).thenReturn(employee);
        when(salaryRecordRepository.findByEmployeeIdAndPayMonthAndPayYear(
                1L, 12, 2026
        )).thenReturn(Optional.empty());

        when(salaryRecordRepository.save(any(SalaryRecord.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        salaryService.createSalaryRecord(request);

        verify(employee, never()).setSalary(any());
        verify(employeeRepository, never()).save(any());
    }

    // ---------------------------------------------------------
    // UPDATE SALARY RECORD TESTS
    // ---------------------------------------------------------

    @Test
    void shouldUpdateSalaryRecordSuccessfully() {
        SalaryRecord existing = createRecord(1L);

        when(salaryRecordRepository.findById(1L))
                .thenReturn(Optional.of(existing));
        when(employeeService.findEntityById(1L)).thenReturn(employee);
        when(salaryRecordRepository.save(any(SalaryRecord.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        request.setBaseSalary(new BigDecimal("60000"));

        SalaryRecordResponse response =
                salaryService.updateSalaryRecord(1L, request);

        assertNotNull(response);
        assertEquals(new BigDecimal("60000.00"), response.getBaseSalary());
        assertEquals(new BigDecimal("64000.00"), response.getNetSalary());
    }

    @Test
    void shouldThrowWhenUpdatingNonExistingSalaryRecord() {
        when(salaryRecordRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> salaryService.updateSalaryRecord(99L, request)
        );

        verify(salaryRecordRepository, never()).save(any());
    }

    @Test
    void shouldRejectDuplicateWhenChangingSalaryPeriod() {
        SalaryRecord existing = createRecord(1L);
        request.setPayMonth(11);

        when(salaryRecordRepository.findById(1L))
                .thenReturn(Optional.of(existing));
        when(employeeService.findEntityById(1L)).thenReturn(employee);
        when(salaryRecordRepository.findByEmployeeIdAndPayMonthAndPayYear(
                1L, 11, 2026
        )).thenReturn(Optional.of(createRecord(2L)));

        assertThrows(
                DuplicateResourceException.class,
                () -> salaryService.updateSalaryRecord(1L, request)
        );

        verify(salaryRecordRepository, never()).save(any());
    }

    @Test
    void shouldAllowUpdateWhenDuplicateLookupReturnsSameRecord() {
        SalaryRecord existing = createRecord(1L);
        request.setPayMonth(11);

        SalaryRecord sameRecord = createRecord(1L);

        when(salaryRecordRepository.findById(1L))
                .thenReturn(Optional.of(existing));
        when(employeeService.findEntityById(1L)).thenReturn(employee);
        when(salaryRecordRepository.findByEmployeeIdAndPayMonthAndPayYear(
                1L, 11, 2026
        )).thenReturn(Optional.of(sameRecord));

        when(salaryRecordRepository.save(any(SalaryRecord.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        assertDoesNotThrow(
                () -> salaryService.updateSalaryRecord(1L, request)
        );
    }

    @Test
    void shouldSyncEmployeeSalaryWhenUpdatingRecord() {
        SalaryRecord existing = createRecord(1L);
        request.setSyncBaseSalary(true);
        request.setBaseSalary(new BigDecimal("70000"));

        when(salaryRecordRepository.findById(1L))
                .thenReturn(Optional.of(existing));
        when(employeeService.findEntityById(1L)).thenReturn(employee);
        when(salaryRecordRepository.save(any(SalaryRecord.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        salaryService.updateSalaryRecord(1L, request);

        verify(employee).setSalary(new BigDecimal("70000.00"));
        verify(employeeRepository).save(employee);
    }

    // ---------------------------------------------------------
    // MARK AS PAID TESTS
    // ---------------------------------------------------------

    @Test
    void shouldMarkSalaryAsPaidWithProvidedDate() {
        SalaryRecord record = createRecord(1L);
        LocalDate paymentDate = LocalDate.of(2026, 12, 10);

        when(salaryRecordRepository.findById(1L))
                .thenReturn(Optional.of(record));
        when(salaryRecordRepository.save(any(SalaryRecord.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        SalaryRecordResponse response =
                salaryService.markAsPaid(1L, paymentDate);

        assertEquals(PaymentStatus.PAID, response.getPaymentStatus());
        assertEquals(paymentDate, response.getPaymentDate());
    }

    @Test
    void shouldUseCurrentDateWhenMarkingPaidWithoutDate() {
        SalaryRecord record = createRecord(1L);

        when(salaryRecordRepository.findById(1L))
                .thenReturn(Optional.of(record));
        when(salaryRecordRepository.save(any(SalaryRecord.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        SalaryRecordResponse response =
                salaryService.markAsPaid(1L, null);

        assertEquals(PaymentStatus.PAID, response.getPaymentStatus());
        assertEquals(LocalDate.now(), response.getPaymentDate());
    }

    @Test
    void shouldThrowWhenMarkingNonExistingSalaryAsPaid() {
        when(salaryRecordRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> salaryService.markAsPaid(99L, null)
        );

        verify(salaryRecordRepository, never()).save(any());
    }

    // ---------------------------------------------------------
    // DELETE SALARY RECORD TESTS
    // ---------------------------------------------------------

    @Test
    void shouldDeleteSalaryRecordSuccessfully() {
        SalaryRecord record = createRecord(1L);

        when(salaryRecordRepository.findById(1L))
                .thenReturn(Optional.of(record));

        assertDoesNotThrow(() -> salaryService.deleteSalaryRecord(1L));

        verify(salaryRecordRepository).delete(record);
    }

    @Test
    void shouldThrowWhenDeletingNonExistingSalaryRecord() {
        when(salaryRecordRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> salaryService.deleteSalaryRecord(99L)
        );

        verify(salaryRecordRepository, never()).delete(any());
    }

    // ---------------------------------------------------------
    // SALARY HISTORY TESTS
    // ---------------------------------------------------------

    @Test
    void shouldReturnFilteredSalaryHistoryForAdmin() {
        SalaryRecord record = createRecord(1L);

        when(salaryRecordRepository.findFiltered(
                1L, 12, 2026, 5L, PaymentStatus.PENDING
        )).thenReturn(List.of(record));

        List<SalaryRecordResponse> result =
                salaryService.getSalaryHistory(
                        1L, 12, 2026, 5L,
                        PaymentStatus.PENDING, adminAuth
                );

        assertEquals(1, result.size());
        assertEquals("John Smith", result.get(0).getEmployeeName());

        verify(salaryRecordRepository).findFiltered(
                1L, 12, 2026, 5L, PaymentStatus.PENDING
        );
    }

    @Test
    void shouldReturnFilteredSalaryHistoryForHr() {
        when(salaryRecordRepository.findFiltered(
                null, 12, 2026, null, PaymentStatus.PAID
        )).thenReturn(List.of(createRecord(1L)));

        List<SalaryRecordResponse> result =
                salaryService.getSalaryHistory(
                        null, 12, 2026, null,
                        PaymentStatus.PAID, hrAuth
                );

        assertEquals(1, result.size());
    }

    @Test
    void shouldRestrictEmployeeToOwnSalaryHistory() {
        when(employeeService.findOptionalByEmail("john@example.com"))
                .thenReturn(Optional.of(employee));

        when(salaryRecordRepository.findFiltered(
                1L, 12, 2026, null, PaymentStatus.PENDING
        )).thenReturn(List.of(createRecord(1L)));

        List<SalaryRecordResponse> result =
                salaryService.getSalaryHistory(
                        999L, 12, 2026, 5L,
                        PaymentStatus.PENDING, employeeAuth
                );

        assertEquals(1, result.size());

        verify(salaryRecordRepository).findFiltered(
                1L, 12, 2026, null, PaymentStatus.PENDING
        );
    }

    @Test
    void shouldReturnEmptyHistoryWhenEmployeeProfileDoesNotExist() {
        when(employeeService.findOptionalByEmail("john@example.com"))
                .thenReturn(Optional.empty());

        List<SalaryRecordResponse> result =
                salaryService.getSalaryHistory(
                        null, null, null, null, null, employeeAuth
                );

        assertTrue(result.isEmpty());
        verify(salaryRecordRepository, never())
                .findFiltered(any(), any(), any(), any(), any());
    }

    @Test
    void shouldReturnEmptyHistoryWhenNoRecordsExist() {
        when(salaryRecordRepository.findFiltered(
                null, null, null, null, null
        )).thenReturn(List.of());

        List<SalaryRecordResponse> result =
                salaryService.getSalaryHistory(
                        null, null, null, null, null, adminAuth
                );

        assertTrue(result.isEmpty());
    }

    // ---------------------------------------------------------
    // SALARY REPORT TESTS
    // ---------------------------------------------------------

    @Test
    void shouldGenerateSalaryReportSuccessfully() {
        SalaryRecord paidRecord = createRecord(1L);
        paidRecord.setPaymentStatus(PaymentStatus.PAID);

        SalaryRecord pendingRecord = createRecord(2L);
        pendingRecord.setPaymentStatus(PaymentStatus.PENDING);

        when(salaryRecordRepository.findFiltered(
                null, 12, 2026, null, null
        )).thenReturn(List.of(paidRecord, pendingRecord));

        SalaryReportResponse report =
                salaryService.generateSalaryReport(12, 2026, null);

        assertNotNull(report);
        assertNotNull(report.getRecords());
        assertEquals(2, report.getRecords().size());

        verify(salaryRecordRepository).findFiltered(
                null, 12, 2026, null, null
        );
    }

    @Test
    void shouldGenerateEmptySalaryReport() {
        when(salaryRecordRepository.findFiltered(
                null, 12, 2026, null, null
        )).thenReturn(List.of());

        SalaryReportResponse report =
                salaryService.generateSalaryReport(12, 2026, null);

        assertNotNull(report);
        assertTrue(report.getRecords().isEmpty());
    }

    @Test
    void shouldGenerateReportWithUnassignedDepartment() {
        when(employee.getDepartment()).thenReturn(null);

        when(salaryRecordRepository.findFiltered(
                null, 12, 2026, null, null
        )).thenReturn(List.of(createRecord(1L)));

        SalaryReportResponse report =
                salaryService.generateSalaryReport(12, 2026, null);

        assertNotNull(report);
        assertEquals(1, report.getRecords().size());
    }

    // ---------------------------------------------------------
    // CSV EXPORT TESTS
    // ---------------------------------------------------------

    @Test
    void shouldGenerateCsvWithHeaderAndSalaryData() {
        when(salaryRecordRepository.findFiltered(
                null, 12, 2026, null, null
        )).thenReturn(List.of(createRecord(1L)));

        String csv =
                salaryService.generateSalaryReportCsv(12, 2026, null);

        assertTrue(csv.startsWith(
                "Employee Code,Employee Name,Department,Position,"
                        + "Pay Month,Pay Year,Base Salary,Allowances,"
                        + "Bonus,Deductions,Net Salary,Status,Payment Date"
        ));

        assertTrue(csv.contains("EMP001"));
        assertTrue(csv.contains("John Smith"));
        assertTrue(csv.contains("54000.00"));
    }

    @Test
    void shouldEscapeCommasAndQuotesInCsvFields() {
        when(employee.getFullName()).thenReturn("John, \"Smith\"");

        when(salaryRecordRepository.findFiltered(
                null, 12, 2026, null, null
        )).thenReturn(List.of(createRecord(1L)));

        String csv =
                salaryService.generateSalaryReportCsv(12, 2026, null);

        assertTrue(csv.contains("\"John, \"\"Smith\"\"\""));
    }

    @Test
    void shouldGenerateCsvWithHeaderWhenNoSalaryRecordsExist() {
        when(salaryRecordRepository.findFiltered(
                null, 12, 2026, null, null
        )).thenReturn(List.of());

        String csv =
                salaryService.generateSalaryReportCsv(12, 2026, null);

        String[] lines = csv.split("\n");

        assertEquals(1, lines.length);
        assertTrue(lines[0].startsWith("Employee Code,Employee Name"));
    }

    // ---------------------------------------------------------
    // RESPONSE MAPPING TEST
    // ---------------------------------------------------------

    @Test
    void shouldConvertSalaryRecordToResponse() {
        SalaryRecord record = createRecord(1L);

        SalaryRecordResponse response =
                salaryService.toResponse(record);

        assertEquals(1L, response.getId());
        assertEquals(1L, response.getEmployeeId());
        assertEquals("EMP001", response.getEmployeeCode());
        assertEquals("John Smith", response.getEmployeeName());
        assertEquals("IT", response.getDepartment());
        assertEquals("Software Engineer", response.getPosition());
        assertEquals(12, response.getPayMonth());
        assertEquals(2026, response.getPayYear());
        assertEquals(new BigDecimal("54000.00"), response.getNetSalary());
        assertEquals(PaymentStatus.PENDING, response.getPaymentStatus());
    }
}
