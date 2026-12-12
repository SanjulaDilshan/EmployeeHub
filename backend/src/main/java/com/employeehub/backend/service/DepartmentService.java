package com.employeehub.backend.service;

import com.employeehub.backend.dto.DepartmentRequest;
import com.employeehub.backend.dto.DepartmentResponse;
import com.employeehub.backend.dto.EmployeeResponse;
import com.employeehub.backend.entity.Department;
import com.employeehub.backend.entity.Employee;
import com.employeehub.backend.enums.EmployeeStatus;
import com.employeehub.backend.exception.BusinessException;
import com.employeehub.backend.exception.DuplicateResourceException;
import com.employeehub.backend.exception.ResourceNotFoundException;
import com.employeehub.backend.repository.DepartmentRepository;
import com.employeehub.backend.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;

    public DepartmentService(
            DepartmentRepository departmentRepository,
            EmployeeRepository employeeRepository) {
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
    }

    public List<DepartmentResponse> getAllDepartments() {
        return departmentRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public DepartmentResponse getDepartmentById(Long id) {
        Department department = findDepartmentEntity(id);
        return toResponse(department);
    }

    public Department findDepartmentEntity(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with ID: " + id));
    }

    @Transactional
    public DepartmentResponse createDepartment(DepartmentRequest request) {
        String name = request.getName().trim();
        if (departmentRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException("Department already exists with name: " + name);
        }

        String code = (request.getCode() != null && !request.getCode().isBlank())
                ? request.getCode().trim().toUpperCase(Locale.ROOT)
                : generateUniqueCode(name);

        if (departmentRepository.existsByCodeIgnoreCase(code)) {
            throw new DuplicateResourceException("Department code already exists: " + code);
        }

        Department department = new Department();
        department.setName(name);
        department.setCode(code);
        department.setDescription(trimToNull(request.getDescription()));
        department.setManagerName(trimToNull(request.getManagerName()));
        department.setActive(request.getActive() == null || request.getActive());

        return toResponse(departmentRepository.save(department));
    }

    @Transactional
    public DepartmentResponse updateDepartment(Long id, DepartmentRequest request) {
        Department department = findDepartmentEntity(id);
        String newName = request.getName().trim();

        if (!department.getName().equalsIgnoreCase(newName)
                && departmentRepository.existsByNameIgnoreCase(newName)) {
            throw new DuplicateResourceException("Department already exists with name: " + newName);
        }

        if (request.getCode() != null && !request.getCode().isBlank()) {
            String newCode = request.getCode().trim().toUpperCase(Locale.ROOT);
            if (!newCode.equalsIgnoreCase(department.getCode())
                    && departmentRepository.existsByCodeIgnoreCase(newCode)) {
                throw new DuplicateResourceException("Department code already exists: " + newCode);
            }
            department.setCode(newCode);
        }

        boolean nameChanged = !department.getName().equals(newName);
        department.setName(newName);
        department.setDescription(trimToNull(request.getDescription()));
        department.setManagerName(trimToNull(request.getManagerName()));
        if (request.getActive() != null) {
            department.setActive(request.getActive());
        }

        Department saved = departmentRepository.save(department);

        if (nameChanged) {
            List<Employee> assignedEmployees = employeeRepository.findByDepartmentEntityId(saved.getId());
            for (Employee emp : assignedEmployees) {
                emp.setDepartment(saved.getName());
            }
            employeeRepository.saveAll(assignedEmployees);
        }

        return toResponse(saved);
    }

    @Transactional
    public void deleteDepartment(Long id) {
        Department department = findDepartmentEntity(id);
        List<Employee> assigned = employeeRepository.findByDepartmentEntityId(id);
        if (!assigned.isEmpty()) {
            throw new BusinessException(
                    "Cannot delete department with assigned employees. Reassign employees first."
            );
        }
        departmentRepository.delete(department);
    }

    public List<EmployeeResponse> getDepartmentEmployees(Long departmentId, boolean maskSalary) {
        findDepartmentEntity(departmentId);
        return employeeRepository.findByDepartmentEntityId(departmentId)
                .stream()
                .map(emp -> toEmployeeResponse(emp, maskSalary))
                .toList();
    }

    @Transactional
    public DepartmentResponse assignEmployees(Long departmentId, List<Long> employeeIds) {
        Department department = findDepartmentEntity(departmentId);
        List<Employee> employees = employeeRepository.findAllById(employeeIds);

        if (employees.size() != employeeIds.size()) {
            throw new ResourceNotFoundException("One or more specified employees were not found");
        }

        for (Employee employee : employees) {
            employee.setDepartmentEntity(department);
            employee.setDepartment(department.getName());
        }
        employeeRepository.saveAll(employees);

        return toResponse(department);
    }

    @Transactional
    public Department resolveOrCreateDepartment(Long departmentId, String departmentName) {
        if (departmentId != null) {
            return findDepartmentEntity(departmentId);
        }
        if (departmentName == null || departmentName.isBlank()) {
            throw new BusinessException("Department is required");
        }
        String trimmed = departmentName.trim();
        return departmentRepository.findByNameIgnoreCase(trimmed)
                .orElseGet(() -> {
                    Department created = new Department();
                    created.setName(trimmed);
                    created.setCode(generateUniqueCode(trimmed));
                    created.setActive(true);
                    return departmentRepository.save(created);
                });
    }

    public DepartmentResponse toResponse(Department department) {
        List<Employee> employees = employeeRepository.findByDepartmentEntityId(department.getId());
        long total = employees.size();
        long active = employees.stream()
                .filter(e -> e.getStatus() == EmployeeStatus.ACTIVE)
                .count();

        return new DepartmentResponse(
                department.getId(),
                department.getName(),
                department.getCode(),
                department.getDescription(),
                department.getManagerName(),
                department.isActive(),
                total,
                active,
                department.getCreatedAt(),
                department.getUpdatedAt()
        );
    }

    public EmployeeResponse toEmployeeResponse(Employee emp, boolean maskSalary) {
        return new EmployeeResponse(
                emp.getId(),
                emp.getEmployeeCode(),
                emp.getFirstName(),
                emp.getLastName(),
                emp.getFullName().trim(),
                emp.getEmail(),
                emp.getPhone(),
                emp.getDepartmentEntity() != null ? emp.getDepartmentEntity().getId() : null,
                emp.getDepartment(),
                emp.getPosition(),
                maskSalary ? null : emp.getSalary(),
                emp.getHireDate(),
                emp.getStatus(),
                emp.getCreatedAt(),
                emp.getUpdatedAt()
        );
    }

    private String generateUniqueCode(String name) {
        String cleaned = name.replaceAll("[^A-Za-z0-9]", "").toUpperCase(Locale.ROOT);
        String base = cleaned.length() >= 3 ? cleaned.substring(0, Math.min(4, cleaned.length())) : "DEPT";
        String candidate = base;
        int counter = 1;
        while (departmentRepository.existsByCodeIgnoreCase(candidate)) {
            candidate = base + counter;
            counter++;
        }
        return candidate;
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
