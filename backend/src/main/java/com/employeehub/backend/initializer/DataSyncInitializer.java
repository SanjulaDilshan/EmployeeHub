package com.employeehub.backend.initializer;

import com.employeehub.backend.entity.Department;
import com.employeehub.backend.entity.Employee;
import com.employeehub.backend.enums.EmployeeStatus;
import com.employeehub.backend.repository.EmployeeRepository;
import com.employeehub.backend.service.DepartmentService;
import com.employeehub.backend.service.EmployeeService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.util.List;

/**
 * Ensures legacy Employee records are linked to Department entities,
 * have employee codes, statuses, and current-year leave balances.
 */
@Configuration
public class DataSyncInitializer {

    @Bean
    public CommandLineRunner syncExistingEmployees(
            EmployeeRepository employeeRepository,
            DepartmentService departmentService,
            EmployeeService employeeService) {

        return args -> {
            employeeRepository.backfillNullStatuses();
            List<Employee> employees = employeeRepository.findAll();
            int currentYear = LocalDate.now().getYear();

            for (Employee emp : employees) {
                boolean changed = false;

                if (emp.getDepartmentEntity() == null && emp.getDepartment() != null && !emp.getDepartment().isBlank()) {
                    Department dept = departmentService.resolveOrCreateDepartment(null, emp.getDepartment());
                    emp.setDepartmentEntity(dept);
                    emp.setDepartment(dept.getName());
                    changed = true;
                }

                if (emp.getEmployeeCode() == null || emp.getEmployeeCode().isBlank()) {
                    emp.setEmployeeCode(employeeService.generateEmployeeCode(emp.getId()));
                    changed = true;
                }

                if (emp.getStatus() == null) {
                    emp.setStatus(EmployeeStatus.ACTIVE);
                    changed = true;
                }

                if (emp.getHireDate() == null) {
                    emp.setHireDate(LocalDate.now());
                    changed = true;
                }

                if (changed) {
                    employeeRepository.save(emp);
                }

                employeeService.initializeDefaultLeaveBalances(emp, currentYear);
            }
        };
    }
}
