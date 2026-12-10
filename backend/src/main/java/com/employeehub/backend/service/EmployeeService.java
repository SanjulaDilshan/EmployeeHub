
package com.employeehub.backend.service;

import com.employeehub.backend.entity.Employee;
import com.employeehub.backend.exception.DuplicateResourceException;
import com.employeehub.backend.exception.ResourceNotFoundException;
import com.employeehub.backend.repository.EmployeeRepository;
import com.employeehub.backend.exception.DuplicateResourceException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    // Constructor injection
    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    // Get all employees
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    // Get employee by ID
    public Optional<Employee> getEmployeeById(Long id) {
        return employeeRepository.findById(id);
    }

    // Create employee
    public Employee createEmployee(Employee employee) {

    if (employeeRepository.existsByEmail(employee.getEmail())) {
        throw new DuplicateResourceException("Email already exists");
    }

    return employeeRepository.save(employee);
}

    // Update employee
    public Employee updateEmployee(Long id, Employee employeeDetails) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
            "Employee not found with ID: " + id
        ));

        employee.setFirstName(employeeDetails.getFirstName());
        employee.setLastName(employeeDetails.getLastName());
        employee.setEmail(employeeDetails.getEmail());
        employee.setDepartment(employeeDetails.getDepartment());
        employee.setPosition(employeeDetails.getPosition());
        employee.setSalary(employeeDetails.getSalary());

        return employeeRepository.save(employee);
    }

    // Delete employee
    public void deleteEmployee(Long id) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        employeeRepository.delete(employee);
    }
}
