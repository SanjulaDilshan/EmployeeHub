
package com.employeehub.backend.service;

import com.employeehub.backend.dto.DepartmentRequest;
import com.employeehub.backend.dto.DepartmentResponse;
import com.employeehub.backend.entity.Department;
import com.employeehub.backend.entity.Employee;
import com.employeehub.backend.enums.EmployeeStatus;
import com.employeehub.backend.exception.BusinessException;
import com.employeehub.backend.exception.DuplicateResourceException;
import com.employeehub.backend.exception.ResourceNotFoundException;
import com.employeehub.backend.repository.DepartmentRepository;
import com.employeehub.backend.repository.EmployeeRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DepartmentServiceTest {

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private DepartmentService departmentService;

    private Department department;

    @BeforeEach
    void setUp() {
        department = new Department();
        department.setId(1L);
        department.setName("Engineering");
        department.setCode("ENG");
        department.setDescription("Engineering department");
        department.setManagerName("John Smith");
        department.setActive(true);
    }

    private DepartmentRequest createRequest(
            String name, String code) {

        DepartmentRequest request = new DepartmentRequest();
        request.setName(name);
        request.setCode(code);
        request.setDescription("Test description");
        request.setManagerName("Test Manager");
        request.setActive(true);

        return request;
    }

    // 1. Get all departments
    @Test
    void shouldGetAllDepartments() {

        when(departmentRepository.findAll())
                .thenReturn(List.of(department));

        when(employeeRepository.findByDepartmentEntityId(1L))
                .thenReturn(List.of());

        List<DepartmentResponse> result =
                departmentService.getAllDepartments();

        assertEquals(1, result.size());
        assertEquals("Engineering", result.get(0).getName());
    }

    // 2. Get department by ID
    @Test
    void shouldGetDepartmentById() {

        when(departmentRepository.findById(1L))
                .thenReturn(Optional.of(department));

        when(employeeRepository.findByDepartmentEntityId(1L))
                .thenReturn(List.of());

        DepartmentResponse result =
                departmentService.getDepartmentById(1L);

        assertEquals("Engineering", result.getName());
        assertEquals("ENG", result.getCode());
    }

    // 3. Department not found
    @Test
    void shouldThrowExceptionWhenDepartmentNotFound() {

        when(departmentRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> departmentService.getDepartmentById(99L)
        );
    }

    // 4. Create department successfully
    @Test
    void shouldCreateDepartment() {

        DepartmentRequest request =
                createRequest("Marketing", "MKT");

        when(departmentRepository.existsByNameIgnoreCase("Marketing"))
                .thenReturn(false);

        when(departmentRepository.existsByCodeIgnoreCase("MKT"))
                .thenReturn(false);

        when(departmentRepository.save(any(Department.class)))
                .thenAnswer(invocation -> {
                    Department saved = invocation.getArgument(0);
                    saved.setId(2L);
                    return saved;
                });

        when(employeeRepository.findByDepartmentEntityId(2L))
                .thenReturn(List.of());

        DepartmentResponse result =
                departmentService.createDepartment(request);

        assertEquals("Marketing", result.getName());
        assertEquals("MKT", result.getCode());

        verify(departmentRepository).save(any(Department.class));
    }

    // 5. Prevent duplicate department name
    @Test
    void shouldRejectDuplicateDepartmentName() {

        DepartmentRequest request =
                createRequest("Engineering", "ENG2");

        when(departmentRepository.existsByNameIgnoreCase("Engineering"))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> departmentService.createDepartment(request)
        );

        verify(departmentRepository, never())
                .save(any(Department.class));
    }

    // 6. Prevent duplicate department code
    @Test
    void shouldRejectDuplicateDepartmentCode() {

        DepartmentRequest request =
                createRequest("Marketing", "ENG");

        when(departmentRepository.existsByNameIgnoreCase("Marketing"))
                .thenReturn(false);

        when(departmentRepository.existsByCodeIgnoreCase("ENG"))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> departmentService.createDepartment(request)
        );
    }

    // 7. Generate department code automatically
    @Test
    void shouldGenerateDepartmentCodeAutomatically() {

        DepartmentRequest request =
                createRequest("Human Resources", null);

        when(departmentRepository.existsByNameIgnoreCase("Human Resources"))
                .thenReturn(false);

        when(departmentRepository.existsByCodeIgnoreCase("HUMA"))
                .thenReturn(false);

        when(departmentRepository.save(any(Department.class)))
                .thenAnswer(invocation -> {
                    Department saved = invocation.getArgument(0);
                    saved.setId(3L);
                    return saved;
                });

        when(employeeRepository.findByDepartmentEntityId(3L))
                .thenReturn(List.of());

        DepartmentResponse result =
                departmentService.createDepartment(request);

        assertEquals("HUMA", result.getCode());
    }

    // 8. Update department successfully
    @Test
    void shouldUpdateDepartment() {

        DepartmentRequest request =
                createRequest("Software Engineering", "SE");

        when(departmentRepository.findById(1L))
                .thenReturn(Optional.of(department));

        when(departmentRepository.existsByNameIgnoreCase(
                "Software Engineering"))
                .thenReturn(false);

        when(departmentRepository.existsByCodeIgnoreCase("SE"))
                .thenReturn(false);

        when(departmentRepository.save(any(Department.class)))
                .thenReturn(department);

        when(employeeRepository.findByDepartmentEntityId(1L))
                .thenReturn(List.of());

        DepartmentResponse result =
                departmentService.updateDepartment(1L, request);

        assertEquals("Software Engineering", result.getName());
        assertEquals("SE", result.getCode());
    }

    // 9. Prevent duplicate name during update
    @Test
    void shouldRejectDuplicateNameDuringUpdate() {

        DepartmentRequest request =
                createRequest("Marketing", "ENG");

        Department existing = new Department();
        existing.setId(1L);
        existing.setName("Engineering");
        existing.setCode("ENG");

        when(departmentRepository.findById(1L))
                .thenReturn(Optional.of(existing));

        when(departmentRepository.existsByNameIgnoreCase("Marketing"))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> departmentService.updateDepartment(1L, request)
        );
    }

    // 10. Update assigned employees when department name changes
    @Test
    void shouldUpdateAssignedEmployeesWhenDepartmentNameChanges() {

        DepartmentRequest request =
                createRequest("Software Engineering", "ENG");

        when(departmentRepository.findById(1L))
                .thenReturn(Optional.of(department));

        when(departmentRepository.save(any(Department.class)))
                .thenReturn(department);

        Employee employee = mock(Employee.class);

        when(employeeRepository.findByDepartmentEntityId(1L))
                .thenReturn(List.of(employee));

        departmentService.updateDepartment(1L, request);

        verify(employee).setDepartment("Software Engineering");
        verify(employeeRepository).saveAll(List.of(employee));
    }

    // 11. Delete department successfully
    @Test
    void shouldDeleteDepartment() {

        when(departmentRepository.findById(1L))
                .thenReturn(Optional.of(department));

        when(employeeRepository.findByDepartmentEntityId(1L))
                .thenReturn(List.of());

        departmentService.deleteDepartment(1L);

        verify(departmentRepository).delete(department);
    }

    // 12. Prevent deletion when employees are assigned
    @Test
    void shouldPreventDeletingDepartmentWithEmployees() {

        Employee employee = mock(Employee.class);

        when(departmentRepository.findById(1L))
                .thenReturn(Optional.of(department));

        when(employeeRepository.findByDepartmentEntityId(1L))
                .thenReturn(List.of(employee));

        assertThrows(
                BusinessException.class,
                () -> departmentService.deleteDepartment(1L)
        );

        verify(departmentRepository, never()).delete(any());
    }

    // 13. Get department employees
    @Test
    void shouldGetDepartmentEmployees() {

        Employee employee = mock(Employee.class);

        when(departmentRepository.findById(1L))
                .thenReturn(Optional.of(department));

        when(employeeRepository.findByDepartmentEntityId(1L))
                .thenReturn(List.of(employee));

        when(employee.getFullName()).thenReturn("John Smith");
        when(employee.getId()).thenReturn(10L);
        when(employee.getStatus()).thenReturn(EmployeeStatus.ACTIVE);

        List<?> result =
                departmentService.getDepartmentEmployees(1L, true);

        assertEquals(1, result.size());
    }

    // 14. Assign employees successfully
    @Test
    void shouldAssignEmployeesToDepartment() {

        Employee employee = mock(Employee.class);

        when(departmentRepository.findById(1L))
                .thenReturn(Optional.of(department));

        when(employeeRepository.findAllById(List.of(10L)))
                .thenReturn(List.of(employee));

        when(employeeRepository.findByDepartmentEntityId(1L))
                .thenReturn(List.of());

        DepartmentResponse result =
                departmentService.assignEmployees(1L, List.of(10L));

        verify(employee).setDepartmentEntity(department);
        verify(employee).setDepartment("Engineering");
        verify(employeeRepository).saveAll(List.of(employee));

        assertEquals("Engineering", result.getName());
    }

    // 15. Reject assignment when employee does not exist
    @Test
    void shouldRejectAssignmentWhenEmployeeNotFound() {

        when(departmentRepository.findById(1L))
                .thenReturn(Optional.of(department));

        when(employeeRepository.findAllById(List.of(10L, 20L)))
                .thenReturn(List.of(mock(Employee.class)));

        assertThrows(
                ResourceNotFoundException.class,
                () -> departmentService.assignEmployees(
                        1L, List.of(10L, 20L))
        );

        verify(employeeRepository, never()).saveAll(any());
    }

    // 16. Resolve existing department by ID
    @Test
    void shouldResolveDepartmentById() {

        when(departmentRepository.findById(1L))
                .thenReturn(Optional.of(department));

        Department result =
                departmentService.resolveOrCreateDepartment(1L, null);

        assertEquals(department, result);
    }

    // 17. Reject missing department information
    @Test
    void shouldRejectMissingDepartmentInformation() {

        assertThrows(
                BusinessException.class,
                () -> departmentService.resolveOrCreateDepartment(
                        null, " ")
        );
    }

    // 18. Resolve existing department by name
    @Test
    void shouldResolveExistingDepartmentByName() {

        when(departmentRepository.findByNameIgnoreCase("Engineering"))
                .thenReturn(Optional.of(department));

        Department result =
                departmentService.resolveOrCreateDepartment(
                        null, " Engineering ");

        assertEquals(department, result);
    }

    // 19. Create department when name does not exist
    @Test
    void shouldCreateDepartmentWhenResolvingUnknownName() {

        when(departmentRepository.findByNameIgnoreCase("Marketing"))
                .thenReturn(Optional.empty());

        when(departmentRepository.existsByCodeIgnoreCase("MARK"))
                .thenReturn(false);

        when(departmentRepository.save(any(Department.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Department result =
                departmentService.resolveOrCreateDepartment(
                        null, "Marketing");

        assertEquals("Marketing", result.getName());
        assertEquals("MARK", result.getCode());
        assertTrue(result.isActive());
    }

    // 20. Mask employee salary
    @Test
    void shouldMaskEmployeeSalary() {

        Employee employee = mock(Employee.class);

        when(employee.getFullName()).thenReturn("John Smith");
        when(employee.getStatus()).thenReturn(EmployeeStatus.ACTIVE);

        var result =
                departmentService.toEmployeeResponse(employee, true);

        assertNull(result.getSalary());
    }
}
