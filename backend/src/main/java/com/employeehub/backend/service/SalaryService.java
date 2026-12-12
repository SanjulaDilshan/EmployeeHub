package com.employeehub.backend.service;

import com.employeehub.backend.dto.SalaryRecordRequest;
import com.employeehub.backend.dto.SalaryRecordResponse;
import com.employeehub.backend.dto.SalaryReportResponse;
import com.employeehub.backend.dto.SalaryReportResponse.DepartmentSalaryBreakdown;
import com.employeehub.backend.entity.Employee;
import com.employeehub.backend.entity.SalaryRecord;
import com.employeehub.backend.enums.PaymentStatus;
import com.employeehub.backend.exception.BusinessException;
import com.employeehub.backend.exception.DuplicateResourceException;
import com.employeehub.backend.exception.ResourceNotFoundException;
import com.employeehub.backend.repository.EmployeeRepository;
import com.employeehub.backend.repository.SalaryRecordRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

@Service
public class SalaryService {

    private final SalaryRecordRepository salaryRecordRepository;
    private final EmployeeService employeeService;
    private final EmployeeRepository employeeRepository;

    public SalaryService(
            SalaryRecordRepository salaryRecordRepository,
            EmployeeService employeeService,
            EmployeeRepository employeeRepository) {
        this.salaryRecordRepository = salaryRecordRepository;
        this.employeeService = employeeService;
        this.employeeRepository = employeeRepository;
    }

    @Transactional
    public SalaryRecordResponse createSalaryRecord(SalaryRecordRequest request) {
        Employee employee = employeeService.findEntityById(request.getEmployeeId());

        salaryRecordRepository.findByEmployeeIdAndPayMonthAndPayYear(
                employee.getId(), request.getPayMonth(), request.getPayYear()
        ).ifPresent(existing -> {
            throw new DuplicateResourceException(
                    "Salary record already exists for " + employee.getFullName().trim()
                            + " for " + request.getPayMonth() + "/" + request.getPayYear()
            );
        });

        SalaryRecord record = new SalaryRecord();
        record.setEmployee(employee);
        record.setPayMonth(request.getPayMonth());
        record.setPayYear(request.getPayYear());

        applySalaryFields(record, employee, request);

        if (request.isSyncBaseSalary()) {
            employee.setSalary(record.getBaseSalary());
            employeeRepository.save(employee);
        }

        return toResponse(salaryRecordRepository.save(record));
    }

    @Transactional
    public SalaryRecordResponse updateSalaryRecord(Long id, SalaryRecordRequest request) {
        SalaryRecord record = salaryRecordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Salary record not found with ID: " + id));

        Employee employee = employeeService.findEntityById(request.getEmployeeId());

        boolean periodOrEmployeeChanged = !record.getEmployee().getId().equals(employee.getId())
                || !record.getPayMonth().equals(request.getPayMonth())
                || !record.getPayYear().equals(request.getPayYear());

        if (periodOrEmployeeChanged) {
            salaryRecordRepository.findByEmployeeIdAndPayMonthAndPayYear(
                    employee.getId(), request.getPayMonth(), request.getPayYear()
            ).ifPresent(existing -> {
                if (!existing.getId().equals(id)) {
                    throw new DuplicateResourceException(
                            "Salary record already exists for " + employee.getFullName().trim()
                                    + " for " + request.getPayMonth() + "/" + request.getPayYear()
                    );
                }
            });
            record.setEmployee(employee);
            record.setPayMonth(request.getPayMonth());
            record.setPayYear(request.getPayYear());
        }

        applySalaryFields(record, employee, request);

        if (request.isSyncBaseSalary()) {
            employee.setSalary(record.getBaseSalary());
            employeeRepository.save(employee);
        }

        return toResponse(salaryRecordRepository.save(record));
    }

    @Transactional
    public SalaryRecordResponse markAsPaid(Long id, LocalDate paymentDate) {
        SalaryRecord record = salaryRecordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Salary record not found with ID: " + id));

        record.setPaymentStatus(PaymentStatus.PAID);
        record.setPaymentDate(paymentDate != null ? paymentDate : LocalDate.now());
        return toResponse(salaryRecordRepository.save(record));
    }

    @Transactional
    public void deleteSalaryRecord(Long id) {
        SalaryRecord record = salaryRecordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Salary record not found with ID: " + id));
        salaryRecordRepository.delete(record);
    }

    public List<SalaryRecordResponse> getSalaryHistory(
            Long employeeId,
            Integer payMonth,
            Integer payYear,
            Long departmentId,
            PaymentStatus paymentStatus,
            Authentication auth) {

        Long effectiveEmployeeId = employeeId;
        if (isEmployeeOnly(auth)) {
            effectiveEmployeeId = employeeService.findOptionalByEmail(auth.getName())
                    .map(Employee::getId)
                    .orElse(null);
            if (effectiveEmployeeId == null) {
                return List.of();
            }
            departmentId = null;
        }

        return salaryRecordRepository
                .findFiltered(effectiveEmployeeId, payMonth, payYear, departmentId, paymentStatus)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public SalaryReportResponse generateSalaryReport(Integer payMonth, Integer payYear, Long departmentId) {
        List<SalaryRecord> records = salaryRecordRepository.findFiltered(
                null, payMonth, payYear, departmentId, null
        );

        long paidCount = 0;
        long pendingCount = 0;
        BigDecimal totalBase = BigDecimal.ZERO;
        BigDecimal totalAllowances = BigDecimal.ZERO;
        BigDecimal totalBonus = BigDecimal.ZERO;
        BigDecimal totalDeductions = BigDecimal.ZERO;
        BigDecimal totalNet = BigDecimal.ZERO;

        Map<String, List<SalaryRecord>> byDepartment = new TreeMap<>();

        for (SalaryRecord r : records) {
            if (r.getPaymentStatus() == PaymentStatus.PAID) {
                paidCount++;
            } else {
                pendingCount++;
            }

            totalBase = totalBase.add(r.getBaseSalary());
            totalAllowances = totalAllowances.add(r.getAllowances());
            totalBonus = totalBonus.add(r.getBonus());
            totalDeductions = totalDeductions.add(r.getDeductions());
            totalNet = totalNet.add(r.getNetSalary());

            String deptName = r.getEmployee().getDepartment() != null
                    ? r.getEmployee().getDepartment()
                    : "Unassigned";
            byDepartment.computeIfAbsent(deptName, k -> new ArrayList<>()).add(r);
        }

        BigDecimal averageNet = !records.isEmpty()
                ? totalNet.divide(BigDecimal.valueOf(records.size()), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        List<DepartmentSalaryBreakdown> breakdowns = new ArrayList<>();
        for (Map.Entry<String, List<SalaryRecord>> entry : byDepartment.entrySet()) {
            List<SalaryRecord> deptRecords = entry.getValue();
            BigDecimal dBase = BigDecimal.ZERO;
            BigDecimal dAllow = BigDecimal.ZERO;
            BigDecimal dBonus = BigDecimal.ZERO;
            BigDecimal dDeduct = BigDecimal.ZERO;
            BigDecimal dNet = BigDecimal.ZERO;
            for (SalaryRecord r : deptRecords) {
                dBase = dBase.add(r.getBaseSalary());
                dAllow = dAllow.add(r.getAllowances());
                dBonus = dBonus.add(r.getBonus());
                dDeduct = dDeduct.add(r.getDeductions());
                dNet = dNet.add(r.getNetSalary());
            }
            breakdowns.add(new DepartmentSalaryBreakdown(
                    entry.getKey(),
                    deptRecords.size(),
                    dBase.setScale(2, RoundingMode.HALF_UP),
                    dAllow.setScale(2, RoundingMode.HALF_UP),
                    dBonus.setScale(2, RoundingMode.HALF_UP),
                    dDeduct.setScale(2, RoundingMode.HALF_UP),
                    dNet.setScale(2, RoundingMode.HALF_UP)
            ));
        }

        List<SalaryRecordResponse> responseRecords = records.stream().map(this::toResponse).toList();

        return new SalaryReportResponse(
                payMonth,
                payYear,
                records.size(),
                paidCount,
                pendingCount,
                totalBase.setScale(2, RoundingMode.HALF_UP),
                totalAllowances.setScale(2, RoundingMode.HALF_UP),
                totalBonus.setScale(2, RoundingMode.HALF_UP),
                totalDeductions.setScale(2, RoundingMode.HALF_UP),
                totalNet.setScale(2, RoundingMode.HALF_UP),
                averageNet,
                breakdowns,
                responseRecords
        );
    }

    public String generateSalaryReportCsv(Integer payMonth, Integer payYear, Long departmentId) {
        SalaryReportResponse report = generateSalaryReport(payMonth, payYear, departmentId);
        StringBuilder sb = new StringBuilder();
        sb.append("Employee Code,Employee Name,Department,Position,Pay Month,Pay Year,Base Salary,Allowances,Bonus,Deductions,Net Salary,Status,Payment Date\n");

        for (SalaryRecordResponse r : report.getRecords()) {
            sb.append(csvEscape(r.getEmployeeCode())).append(',')
                    .append(csvEscape(r.getEmployeeName())).append(',')
                    .append(csvEscape(r.getDepartment())).append(',')
                    .append(csvEscape(r.getPosition())).append(',')
                    .append(r.getPayMonth()).append(',')
                    .append(r.getPayYear()).append(',')
                    .append(r.getBaseSalary()).append(',')
                    .append(r.getAllowances()).append(',')
                    .append(r.getBonus()).append(',')
                    .append(r.getDeductions()).append(',')
                    .append(r.getNetSalary()).append(',')
                    .append(r.getPaymentStatus()).append(',')
                    .append(r.getPaymentDate() != null ? r.getPaymentDate() : "")
                    .append('\n');
        }
        return sb.toString();
    }

    private void applySalaryFields(SalaryRecord record, Employee employee, SalaryRecordRequest request) {
        BigDecimal base = request.getBaseSalary() != null ? request.getBaseSalary() : employee.getSalary();
        if (base == null || base.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Base salary must be greater than zero");
        }
        BigDecimal allowances = request.getAllowances() != null ? request.getAllowances() : BigDecimal.ZERO;
        BigDecimal bonus = request.getBonus() != null ? request.getBonus() : BigDecimal.ZERO;
        BigDecimal deductions = request.getDeductions() != null ? request.getDeductions() : BigDecimal.ZERO;

        BigDecimal net = base.add(allowances).add(bonus).subtract(deductions);
        if (net.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Deductions cannot exceed gross salary (net salary cannot be negative)");
        }

        PaymentStatus status = request.getPaymentStatus() != null ? request.getPaymentStatus() : PaymentStatus.PENDING;
        LocalDate paymentDate = request.getPaymentDate();
        if (status == PaymentStatus.PAID && paymentDate == null) {
            paymentDate = LocalDate.now();
        } else if (status == PaymentStatus.PENDING) {
            paymentDate = null;
        }

        record.setBaseSalary(base.setScale(2, RoundingMode.HALF_UP));
        record.setAllowances(allowances.setScale(2, RoundingMode.HALF_UP));
        record.setBonus(bonus.setScale(2, RoundingMode.HALF_UP));
        record.setDeductions(deductions.setScale(2, RoundingMode.HALF_UP));
        record.setNetSalary(net.setScale(2, RoundingMode.HALF_UP));
        record.setPaymentStatus(status);
        record.setPaymentDate(paymentDate);
        record.setNotes(request.getNotes() != null && !request.getNotes().isBlank() ? request.getNotes().trim() : null);
    }

    private String csvEscape(String value) {
        if (value == null) {
            return "";
        }
        String escaped = value.replace("\"", "\"\"");
        if (escaped.contains(",") || escaped.contains("\"") || escaped.contains("\n")) {
            return "\"" + escaped + "\"";
        }
        return escaped;
    }

    private boolean isEmployeeOnly(Authentication auth) {
        return auth.getAuthorities().stream()
                .noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_HR"));
    }

    public SalaryRecordResponse toResponse(SalaryRecord s) {
        Employee e = s.getEmployee();
        return new SalaryRecordResponse(
                s.getId(),
                e.getId(),
                e.getEmployeeCode(),
                e.getFullName().trim(),
                e.getDepartment(),
                e.getPosition(),
                s.getPayMonth(),
                s.getPayYear(),
                s.getBaseSalary(),
                s.getAllowances(),
                s.getBonus(),
                s.getDeductions(),
                s.getNetSalary(),
                s.getPaymentStatus(),
                s.getPaymentDate(),
                s.getNotes(),
                s.getCreatedAt(),
                s.getUpdatedAt()
        );
    }
}
