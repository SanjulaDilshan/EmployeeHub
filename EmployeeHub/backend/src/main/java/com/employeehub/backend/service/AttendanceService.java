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
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final EmployeeService employeeService;

    public AttendanceService(
            AttendanceRepository attendanceRepository,
            EmployeeService employeeService) {
        this.attendanceRepository = attendanceRepository;
        this.employeeService = employeeService;
    }

    @Transactional
    public AttendanceResponse checkIn(Long requestedEmployeeId, String notes, Authentication auth) {
        Employee employee = resolveTargetEmployee(requestedEmployeeId, auth);

        if (employee.getStatus() != EmployeeStatus.ACTIVE) {
            throw new BusinessException("Inactive employees cannot check in");
        }

        LocalDate today = LocalDate.now();
        attendanceRepository.findByEmployeeIdAndAttendanceDate(employee.getId(), today)
                .ifPresent(existing -> {
                    if (existing.getStatus() == AttendanceStatus.ABSENT) {
                        throw new BusinessException("You are marked absent for today. Check-in is not allowed.");
                    }
                    if (existing.getCheckInTime() != null) {
                        throw new BusinessException("Already checked in for today (" + today + ")");
                    }
                    throw new BusinessException("An attendance record already exists for today. Please contact HR.");
                });

        Attendance attendance = new Attendance();
        attendance.setEmployee(employee);
        attendance.setAttendanceDate(today);
        attendance.setCheckInTime(LocalTime.now().withNano(0));
        attendance.setWorkingHours(BigDecimal.ZERO);
        attendance.setStatus(AttendanceStatus.PRESENT);
        attendance.setNotes(trimToNull(notes));

        return toResponse(attendanceRepository.save(attendance));
    }

    @Transactional
    public AttendanceResponse checkOut(Long requestedEmployeeId, String notes, Authentication auth) {
        Employee employee = resolveTargetEmployee(requestedEmployeeId, auth);
        LocalDate today = LocalDate.now();

        Attendance attendance = attendanceRepository.findByEmployeeIdAndAttendanceDate(employee.getId(), today)
                .orElseThrow(() -> new BusinessException("No check-in found for today. Please check in first."));

        if (attendance.getStatus() == AttendanceStatus.ABSENT) {
            throw new BusinessException("You are marked absent for today. Check-out is not allowed.");
        }

        if (attendance.getCheckInTime() == null) {
            throw new BusinessException("Cannot check out without a check-in time.");
        }

        if (attendance.getCheckOutTime() != null) {
            throw new BusinessException("Already checked out for today (" + today + ")");
        }

        LocalTime checkOut = LocalTime.now().withNano(0);
        if (checkOut.isBefore(attendance.getCheckInTime())) {
            checkOut = attendance.getCheckInTime();
        }

        attendance.setCheckOutTime(checkOut);
        attendance.setWorkingHours(calculateWorkingHours(attendance.getCheckInTime(), checkOut));

        if (notes != null && !notes.isBlank()) {
            attendance.setNotes(notes.trim());
        }

        return toResponse(attendanceRepository.save(attendance));
    }

    @Transactional
    public AttendanceResponse recordAttendance(AttendanceRecordRequest request) {
        Employee employee = employeeService.findEntityById(request.getEmployeeId());

        Attendance attendance = attendanceRepository
                .findByEmployeeIdAndAttendanceDate(employee.getId(), request.getAttendanceDate())
                .orElseGet(Attendance::new);

        attendance.setEmployee(employee);
        attendance.setAttendanceDate(request.getAttendanceDate());
        applyAttendanceDetails(attendance, request);

        return toResponse(attendanceRepository.save(attendance));
    }

    @Transactional
    public AttendanceResponse updateAttendance(Long id, AttendanceRecordRequest request) {
        Attendance attendance = attendanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance record not found with ID: " + id));

        if (request.getEmployeeId() != null && !request.getEmployeeId().equals(attendance.getEmployee().getId())) {
            Employee newEmployee = employeeService.findEntityById(request.getEmployeeId());
            attendance.setEmployee(newEmployee);
        }
        if (request.getAttendanceDate() != null) {
            attendance.setAttendanceDate(request.getAttendanceDate());
        }

        applyAttendanceDetails(attendance, request);
        return toResponse(attendanceRepository.save(attendance));
    }

    public List<AttendanceResponse> getAttendanceHistory(
            Long employeeId,
            LocalDate startDate,
            LocalDate endDate,
            AttendanceStatus status,
            Authentication auth) {

        Long effectiveEmployeeId = resolveScopedEmployeeId(employeeId, auth);

        if (effectiveEmployeeId == null && isEmployeeOnly(auth)) {
            return List.of();
        }

        return attendanceRepository.findFiltered(effectiveEmployeeId, startDate, endDate, status)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public AttendanceResponse getMyTodayAttendance(Authentication auth) {
        return employeeService.findOptionalByEmail(auth.getName())
                .flatMap(emp -> attendanceRepository.findByEmployeeIdAndAttendanceDate(emp.getId(), LocalDate.now()))
                .map(this::toResponse)
                .orElse(null);
    }

    public AttendanceSummaryResponse getAttendanceSummary(
            Long employeeId,
            LocalDate startDate,
            LocalDate endDate,
            Authentication auth) {

        Long effectiveEmployeeId = resolveScopedEmployeeId(employeeId, auth);
        if (effectiveEmployeeId == null && isEmployeeOnly(auth)) {
            return new AttendanceSummaryResponse(0, 0, 0, 0, 0, 0, BigDecimal.ZERO, BigDecimal.ZERO);
        }

        List<Attendance> records = attendanceRepository.findFiltered(effectiveEmployeeId, startDate, endDate, null);

        long present = 0;
        long absent = 0;
        long halfDay = 0;
        long late = 0;
        long onLeave = 0;
        BigDecimal totalHours = BigDecimal.ZERO;
        long timedRecords = 0;

        for (Attendance r : records) {
            switch (r.getStatus()) {
                case PRESENT -> present++;
                case ABSENT -> absent++;
                case HALF_DAY -> halfDay++;
                case LATE -> late++;
                case ON_LEAVE -> onLeave++;
            }
            if (r.getWorkingHours() != null && r.getWorkingHours().compareTo(BigDecimal.ZERO) > 0) {
                totalHours = totalHours.add(r.getWorkingHours());
                timedRecords++;
            }
        }

        BigDecimal avgHours = timedRecords > 0
                ? totalHours.divide(BigDecimal.valueOf(timedRecords), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        return new AttendanceSummaryResponse(
                records.size(),
                present,
                absent,
                halfDay,
                late,
                onLeave,
                totalHours.setScale(2, RoundingMode.HALF_UP),
                avgHours
        );
    }

    public BigDecimal calculateWorkingHours(LocalTime checkIn, LocalTime checkOut) {
        if (checkIn == null || checkOut == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        if (checkOut.isBefore(checkIn)) {
            throw new BusinessException("Check-out time cannot be earlier than check-in time");
        }
        long seconds = Duration.between(checkIn, checkOut).getSeconds();
        return BigDecimal.valueOf(seconds)
                .divide(BigDecimal.valueOf(3600), 2, RoundingMode.HALF_UP);
    }

    private void applyAttendanceDetails(Attendance attendance, AttendanceRecordRequest request) {
        // An absent employee must not have check-in/out times or working hours.
        if (request.getStatus() == AttendanceStatus.ABSENT) {
            attendance.setCheckInTime(null);
            attendance.setCheckOutTime(null);
            attendance.setWorkingHours(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
            attendance.setStatus(AttendanceStatus.ABSENT);
            attendance.setNotes(trimToNull(request.getNotes()));
            return;
        }

        LocalTime checkIn = request.getCheckInTime();
        LocalTime checkOut = request.getCheckOutTime();

        if (checkOut != null && checkIn == null) {
            throw new BusinessException("Check-in time is required when check-out time is provided");
        }

        attendance.setCheckInTime(checkIn);
        attendance.setCheckOutTime(checkOut);
        attendance.setWorkingHours(calculateWorkingHours(checkIn, checkOut));
        attendance.setStatus(request.getStatus());
        attendance.setNotes(trimToNull(request.getNotes()));
    }

    private Employee resolveTargetEmployee(Long requestedEmployeeId, Authentication auth) {
        if (requestedEmployeeId == null) {
            return employeeService.findByEmail(auth.getName());
        }
        Employee target = employeeService.findEntityById(requestedEmployeeId);
        if (isEmployeeOnly(auth) && !target.getEmail().equalsIgnoreCase(auth.getName())) {
            throw new AccessDeniedException("Employees can only record their own check-in/check-out");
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

    private AttendanceResponse toResponse(Attendance a) {
        Employee e = a.getEmployee();
        return new AttendanceResponse(
                a.getId(),
                e.getId(),
                e.getEmployeeCode(),
                e.getFullName().trim(),
                e.getDepartment(),
                a.getAttendanceDate(),
                a.getCheckInTime(),
                a.getCheckOutTime(),
                a.getWorkingHours(),
                a.getStatus(),
                a.getNotes(),
                a.getCreatedAt(),
                a.getUpdatedAt()
        );
    }
}
