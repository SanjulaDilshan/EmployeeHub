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
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
public class LeaveService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;
    private final EmployeeService employeeService;
    private final EmployeeRepository employeeRepository;

    public LeaveService(
            LeaveRequestRepository leaveRequestRepository,
            LeaveBalanceRepository leaveBalanceRepository,
            EmployeeService employeeService,
            EmployeeRepository employeeRepository) {
        this.leaveRequestRepository = leaveRequestRepository;
        this.leaveBalanceRepository = leaveBalanceRepository;
        this.employeeService = employeeService;
        this.employeeRepository = employeeRepository;
    }

    @Transactional
    public LeaveRequestResponse submitLeaveRequest(LeaveSubmitRequest request, Authentication auth) {
        Employee employee = resolveTargetEmployee(request.getEmployeeId(), auth);

        if (employee.getStatus() != EmployeeStatus.ACTIVE) {
            throw new BusinessException("Inactive employees cannot submit leave requests");
        }

        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new BusinessException("End date cannot be earlier than start date");
        }

        int totalDays = (int) ChronoUnit.DAYS.between(request.getStartDate(), request.getEndDate()) + 1;

        if (leaveRequestRepository.hasOverlappingRequest(
                employee.getId(), request.getStartDate(), request.getEndDate())) {
            throw new BusinessException("You already have a pending or approved leave overlapping these dates");
        }

        int year = request.getStartDate().getYear();
        LeaveBalance balance = getOrInitBalance(employee, year, request.getLeaveType());
        if (balance.getRemainingDays() < totalDays) {
            throw new BusinessException(
                    "Insufficient " + request.getLeaveType().name() + " leave balance. Remaining: "
                            + balance.getRemainingDays() + " days, requested: " + totalDays + " days."
            );
        }

        LeaveRequest leaveRequest = new LeaveRequest();
        leaveRequest.setEmployee(employee);
        leaveRequest.setLeaveType(request.getLeaveType());
        leaveRequest.setStartDate(request.getStartDate());
        leaveRequest.setEndDate(request.getEndDate());
        leaveRequest.setTotalDays(totalDays);
        leaveRequest.setReason(request.getReason().trim());
        leaveRequest.setStatus(LeaveStatus.PENDING);

        return toRequestResponse(leaveRequestRepository.save(leaveRequest));
    }

    @Transactional
    public LeaveRequestResponse approveLeaveRequest(Long id, String comment, Authentication auth) {
        LeaveRequest leaveRequest = findRequestById(id);

        if (leaveRequest.getStatus() != LeaveStatus.PENDING) {
            throw new BusinessException("Only PENDING leave requests can be approved");
        }

        int year = leaveRequest.getStartDate().getYear();
        LeaveBalance balance = getOrInitBalance(leaveRequest.getEmployee(), year, leaveRequest.getLeaveType());

        if (balance.getRemainingDays() < leaveRequest.getTotalDays()) {
            throw new BusinessException(
                    "Insufficient leave balance to approve request. Remaining: "
                            + balance.getRemainingDays() + " days, required: " + leaveRequest.getTotalDays() + " days."
            );
        }

        balance.setUsedDays(balance.getUsedDays() + leaveRequest.getTotalDays());
        leaveBalanceRepository.save(balance);

        leaveRequest.setStatus(LeaveStatus.APPROVED);
        leaveRequest.setReviewedBy(auth.getName());
        leaveRequest.setReviewedAt(LocalDateTime.now());
        leaveRequest.setReviewComment(trimToNull(comment));

        return toRequestResponse(leaveRequestRepository.save(leaveRequest));
    }

    @Transactional
    public LeaveRequestResponse rejectLeaveRequest(Long id, String comment, Authentication auth) {
        LeaveRequest leaveRequest = findRequestById(id);

        if (leaveRequest.getStatus() != LeaveStatus.PENDING) {
            throw new BusinessException("Only PENDING leave requests can be rejected");
        }

        leaveRequest.setStatus(LeaveStatus.REJECTED);
        leaveRequest.setReviewedBy(auth.getName());
        leaveRequest.setReviewedAt(LocalDateTime.now());
        leaveRequest.setReviewComment(trimToNull(comment));

        return toRequestResponse(leaveRequestRepository.save(leaveRequest));
    }

    @Transactional
    public LeaveRequestResponse cancelLeaveRequest(Long id, Authentication auth) {
        LeaveRequest leaveRequest = findRequestById(id);

        if (isEmployeeOnly(auth) && !leaveRequest.getEmployee().getEmail().equalsIgnoreCase(auth.getName())) {
            throw new AccessDeniedException("You can only cancel your own leave requests");
        }

        if (leaveRequest.getStatus() != LeaveStatus.PENDING) {
            throw new BusinessException("Only PENDING leave requests can be cancelled");
        }

        leaveRequest.setStatus(LeaveStatus.CANCELLED);
        return toRequestResponse(leaveRequestRepository.save(leaveRequest));
    }

    public List<LeaveRequestResponse> getLeaveHistory(
            Long employeeId,
            LeaveStatus status,
            LeaveType leaveType,
            Authentication auth) {

        Long effectiveEmployeeId = resolveScopedEmployeeId(employeeId, auth);
        if (effectiveEmployeeId == null && isEmployeeOnly(auth)) {
            return List.of();
        }

        return leaveRequestRepository.findFiltered(effectiveEmployeeId, status, leaveType)
                .stream()
                .map(this::toRequestResponse)
                .toList();
    }

    @Transactional
    public List<LeaveBalanceResponse> getLeaveBalances(Long employeeId, Integer year, Authentication auth) {
        int targetYear = year != null ? year : LocalDate.now().getYear();
        Long effectiveEmployeeId = resolveScopedEmployeeId(employeeId, auth);

        if (isEmployeeOnly(auth) && effectiveEmployeeId == null) {
            return List.of();
        }

        if (effectiveEmployeeId != null) {
            Employee employee = employeeService.findEntityById(effectiveEmployeeId);
            employeeService.initializeDefaultLeaveBalances(employee, targetYear);
            return leaveBalanceRepository.findByEmployeeIdAndYearOrderByLeaveTypeAsc(effectiveEmployeeId, targetYear)
                    .stream()
                    .map(this::toBalanceResponse)
                    .toList();
        }

        List<Employee> employees = employeeRepository.findAll();
        List<LeaveBalanceResponse> results = new ArrayList<>();
        for (Employee employee : employees) {
            employeeService.initializeDefaultLeaveBalances(employee, targetYear);
            leaveBalanceRepository.findByEmployeeIdAndYearOrderByLeaveTypeAsc(employee.getId(), targetYear)
                    .stream()
                    .map(this::toBalanceResponse)
                    .forEach(results::add);
        }
        return results;
    }

    @Transactional
    public LeaveBalanceResponse updateLeaveAllocation(LeaveBalanceUpdateRequest request) {
        Employee employee = employeeService.findEntityById(request.getEmployeeId());
        LeaveBalance balance = getOrInitBalance(employee, request.getYear(), request.getLeaveType());

        if (request.getTotalAllocated() < balance.getUsedDays()) {
            throw new BusinessException(
                    "Total allocated days (" + request.getTotalAllocated()
                            + ") cannot be less than already used days (" + balance.getUsedDays() + ")"
            );
        }

        balance.setTotalAllocated(request.getTotalAllocated());
        return toBalanceResponse(leaveBalanceRepository.save(balance));
    }

    private LeaveBalance getOrInitBalance(Employee employee, int year, LeaveType leaveType) {
        return leaveBalanceRepository.findByEmployeeIdAndYearAndLeaveType(employee.getId(), year, leaveType)
                .orElseGet(() -> {
                    employeeService.initializeDefaultLeaveBalances(employee, year);
                    return leaveBalanceRepository.findByEmployeeIdAndYearAndLeaveType(employee.getId(), year, leaveType)
                            .orElseThrow(() -> new ResourceNotFoundException("Leave balance could not be initialized"));
                });
    }

    private LeaveRequest findRequestById(Long id) {
        return leaveRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found with ID: " + id));
    }

    private Employee resolveTargetEmployee(Long requestedEmployeeId, Authentication auth) {
        if (requestedEmployeeId == null) {
            return employeeService.findByEmail(auth.getName());
        }
        Employee target = employeeService.findEntityById(requestedEmployeeId);
        if (isEmployeeOnly(auth) && !target.getEmail().equalsIgnoreCase(auth.getName())) {
            throw new AccessDeniedException("Employees can only submit leave requests for themselves");
        }
        return target;
    }

    private Long resolveScopedEmployeeId(Long requestedEmployeeId, Authentication auth) {
        if (isEmployeeOnly(auth)) {
            return employeeService.findOptionalByEmail(auth.getName())
                    .map(Employee::getId)
                    .orElse(null);
        }
        return requestedEmployeeId;
    }

    private boolean isEmployeeOnly(Authentication auth) {
        return auth.getAuthorities().stream()
                .noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_HR"));
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private LeaveRequestResponse toRequestResponse(LeaveRequest r) {
        Employee e = r.getEmployee();
        return new LeaveRequestResponse(
                r.getId(),
                e.getId(),
                e.getEmployeeCode(),
                e.getFullName().trim(),
                e.getDepartment(),
                r.getLeaveType(),
                r.getStartDate(),
                r.getEndDate(),
                r.getTotalDays(),
                r.getReason(),
                r.getStatus(),
                r.getReviewedBy(),
                r.getReviewedAt(),
                r.getReviewComment(),
                r.getCreatedAt(),
                r.getUpdatedAt()
        );
    }

    private LeaveBalanceResponse toBalanceResponse(LeaveBalance b) {
        Employee e = b.getEmployee();
        return new LeaveBalanceResponse(
                b.getId(),
                e.getId(),
                e.getEmployeeCode(),
                e.getFullName().trim(),
                b.getYear(),
                b.getLeaveType(),
                b.getTotalAllocated(),
                b.getUsedDays(),
                b.getRemainingDays(),
                b.getUpdatedAt()
        );
    }
}
