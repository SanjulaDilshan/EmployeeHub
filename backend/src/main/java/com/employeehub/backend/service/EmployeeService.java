package com.employeehub.backend.service;

import com.employeehub.backend.dto.EmployeeRequest;
import com.employeehub.backend.dto.EmployeeResponse;
import com.employeehub.backend.entity.Department;
import com.employeehub.backend.entity.Employee;
import com.employeehub.backend.entity.LeaveBalance;
import com.employeehub.backend.enums.EmployeeStatus;
import com.employeehub.backend.enums.LeaveType;
import com.employeehub.backend.exception.BusinessException;
import com.employeehub.backend.exception.DuplicateResourceException;
import com.employeehub.backend.exception.ResourceNotFoundException;
import com.employeehub.backend.repository.AttendanceRepository;
import com.employeehub.backend.repository.EmployeeRepository;
import com.employeehub.backend.repository.LeaveBalanceRepository;
import com.employeehub.backend.repository.LeaveRequestRepository;
import com.employeehub.backend.repository.SalaryRecordRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentService departmentService;
    private final AttendanceRepository attendanceRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;
    private final SalaryRecordRepository salaryRecordRepository;

    public EmployeeService(
            EmployeeRepository employeeRepository,
            DepartmentService departmentService,
            AttendanceRepository attendanceRepository,
            LeaveRequestRepository leaveRequestRepository,
            LeaveBalanceRepository leaveBalanceRepository,
            SalaryRecordRepository salaryRecordRepository) {
        this.employeeRepository = employeeRepository;
        this.departmentService = departmentService;
        this.attendanceRepository = attendanceRepository;
        this.leaveRequestRepository = leaveRequestRepository;
        this.leaveBalanceRepository = leaveBalanceRepository;
        this.salaryRecordRepository = salaryRecordRepository;
    }

    public List<EmployeeResponse> getAllEmployees(
            String search,
            Long departmentId,
            String department,
            EmployeeStatus status,
            boolean maskOtherSalaries,
            String currentUserEmail) {

        Specification<Employee> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                Predicate first = cb.like(cb.lower(root.get("firstName")), pattern);
                Predicate last = cb.like(cb.lower(root.get("lastName")), pattern);
                Predicate full = cb.like(
                        cb.lower(cb.concat(cb.concat(root.get("firstName"), " "), root.get("lastName"))),
                        pattern
                );
                Predicate email = cb.like(cb.lower(root.get("email")), pattern);
                Predicate code = cb.like(cb.lower(cb.coalesce(root.get("employeeCode"), "")), pattern);
                Predicate dept = cb.like(cb.lower(root.get("department")), pattern);
                Predicate pos = cb.like(cb.lower(root.get("position")), pattern);
                predicates.add(cb.or(first, last, full, email, code, dept, pos));
            }

            if (departmentId != null) {
                predicates.add(cb.equal(root.get("departmentEntity").get("id"), departmentId));
            }

            if (department != null && !department.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("department")), department.trim().toLowerCase()));
            }

            if (status == EmployeeStatus.ACTIVE) {
                predicates.add(cb.or(
                        cb.equal(root.get("status"), EmployeeStatus.ACTIVE),
                        cb.isNull(root.get("status"))
                ));
            } else if (status == EmployeeStatus.INACTIVE) {
                predicates.add(cb.equal(root.get("status"), EmployeeStatus.INACTIVE));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        List<Employee> employees = employeeRepository.findAll(spec, Sort.by(Sort.Direction.ASC, "id"));

        return employees.stream()
                .map(emp -> toResponse(emp, shouldMaskSalary(emp, maskOtherSalaries, currentUserEmail)))
                .toList();
    }

    public EmployeeResponse getEmployeeById(
            Long id,
            boolean maskOtherSalaries,
            String currentUserEmail) {

        Employee employee = findEntityById(id);
        return toResponse(employee, shouldMaskSalary(employee, maskOtherSalaries, currentUserEmail));
    }

    public EmployeeResponse getMyProfile(String email) {
        Employee employee = findByEmail(email);
        return toResponse(employee, false);
    }

    public Employee findEntityById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with ID: " + id));
    }

    public Employee findByEmail(String email) {
        return employeeRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No employee profile linked to email: " + email
                ));
    }

    public Optional<Employee> findOptionalByEmail(String email) {
        return employeeRepository.findByEmailIgnoreCase(email);
    }

    @Transactional
    public EmployeeResponse createEmployee(EmployeeRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (employeeRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("Email already exists");
        }

        Department department = departmentService.resolveOrCreateDepartment(
                request.getDepartmentId(),
                request.getDepartment()
        );

        Employee employee = new Employee();
        employee.setFirstName(request.getFirstName().trim());
        employee.setLastName(request.getLastName().trim());
        employee.setEmail(normalizedEmail);
        employee.setPhone(request.getPhone() != null && !request.getPhone().isBlank() ? request.getPhone().trim() : null);
        employee.setDepartmentEntity(department);
        employee.setDepartment(department.getName());
        employee.setPosition(request.getPosition().trim());
        employee.setSalary(request.getSalary());
        employee.setHireDate(request.getHireDate() != null ? request.getHireDate() : LocalDate.now());
        employee.setStatus(request.getStatus() != null ? request.getStatus() : EmployeeStatus.ACTIVE);

        if (request.getEmployeeCode() != null && !request.getEmployeeCode().isBlank()) {
            String code = request.getEmployeeCode().trim().toUpperCase();
            if (employeeRepository.existsByEmployeeCodeIgnoreCase(code)) {
                throw new DuplicateResourceException("Employee code already exists: " + code);
            }
            employee.setEmployeeCode(code);
        }

        Employee saved = employeeRepository.save(employee);
        if (saved.getEmployeeCode() == null || saved.getEmployeeCode().isBlank()) {
            saved.setEmployeeCode(generateEmployeeCode(saved.getId()));
            saved = employeeRepository.save(saved);
        }

        initializeDefaultLeaveBalances(saved, LocalDate.now().getYear());

        return toResponse(saved, false);
    }

    @Transactional
    public EmployeeResponse updateEmployee(Long id, EmployeeRequest request) {
        Employee employee = findEntityById(id);

        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (!employee.getEmail().equalsIgnoreCase(normalizedEmail)
                && employeeRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("Email already exists");
        }

        if (request.getEmployeeCode() != null && !request.getEmployeeCode().isBlank()) {
            String code = request.getEmployeeCode().trim().toUpperCase();
            if (!code.equalsIgnoreCase(employee.getEmployeeCode())
                    && employeeRepository.existsByEmployeeCodeIgnoreCase(code)) {
                throw new DuplicateResourceException("Employee code already exists: " + code);
            }
            employee.setEmployeeCode(code);
        }

        Department department = departmentService.resolveOrCreateDepartment(
                request.getDepartmentId(),
                request.getDepartment()
        );

        employee.setFirstName(request.getFirstName().trim());
        employee.setLastName(request.getLastName().trim());
        employee.setEmail(normalizedEmail);
        employee.setPhone(request.getPhone() != null && !request.getPhone().isBlank() ? request.getPhone().trim() : null);
        employee.setDepartmentEntity(department);
        employee.setDepartment(department.getName());
        employee.setPosition(request.getPosition().trim());
        employee.setSalary(request.getSalary());
        if (request.getHireDate() != null) {
            employee.setHireDate(request.getHireDate());
        }
        if (request.getStatus() != null) {
            employee.setStatus(request.getStatus());
        }

        return toResponse(employeeRepository.save(employee), false);
    }

    @Transactional
    public EmployeeResponse updateEmployeeStatus(Long id, EmployeeStatus status) {
        Employee employee = findEntityById(id);
        employee.setStatus(status);
        return toResponse(employeeRepository.save(employee), false);
    }

    @Transactional
    public void deleteEmployee(Long id) {
        Employee employee = findEntityById(id);

        boolean hasLinkedRecords = attendanceRepository.existsByEmployeeId(id)
                || leaveRequestRepository.existsByEmployeeId(id)
                || salaryRecordRepository.existsByEmployeeId(id);

        if (hasLinkedRecords) {
            throw new BusinessException(
                    "Cannot delete employee with existing attendance, leave, or salary records. Please deactivate the employee instead."
            );
        }

        if (leaveBalanceRepository.existsByEmployeeId(id)) {
            List<LeaveBalance> balances = leaveBalanceRepository.findByEmployeeIdAndYearOrderByLeaveTypeAsc(
                    id, LocalDate.now().getYear()
            );
            leaveBalanceRepository.deleteAll(balances);
        }

        employeeRepository.delete(employee);
    }

    public void initializeDefaultLeaveBalances(Employee employee, int year) {
        for (LeaveType type : LeaveType.values()) {
            leaveBalanceRepository.findByEmployeeIdAndYearAndLeaveType(employee.getId(), year, type)
                    .orElseGet(() -> {
                        LeaveBalance balance = new LeaveBalance();
                        balance.setEmployee(employee);
                        balance.setYear(year);
                        balance.setLeaveType(type);
                        balance.setTotalAllocated(type.getDefaultAllocation());
                        balance.setUsedDays(0);
                        return leaveBalanceRepository.save(balance);
                    });
        }
    }

    public String generateEmployeeCode(Long id) {
        String candidate = String.format("EMP-%04d", id);
        int offset = 0;
        while (employeeRepository.existsByEmployeeCodeIgnoreCase(candidate)) {
            offset++;
            candidate = String.format("EMP-%04d", id + offset);
        }
        return candidate;
    }

    public EmployeeResponse toResponse(Employee employee, boolean maskSalary) {
        return departmentService.toEmployeeResponse(employee, maskSalary);
    }

    private boolean shouldMaskSalary(Employee emp, boolean maskOtherSalaries, String currentUserEmail) {
        if (!maskOtherSalaries) {
            return false;
        }
        return currentUserEmail == null || !emp.getEmail().equalsIgnoreCase(currentUserEmail);
    }
}
