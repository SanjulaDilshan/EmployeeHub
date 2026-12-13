
package com.employeehub.backend.controller;

import com.employeehub.backend.dto.EmployeeRequest;
import com.employeehub.backend.dto.EmployeeResponse;
import com.employeehub.backend.enums.EmployeeStatus;
import com.employeehub.backend.service.EmployeeService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class EmployeeControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmployeeService employeeService;

    private final String adminEmail = "admin@example.com";
    private final String hrEmail = "hr@example.com";
    private final String employeeEmail = "john@example.com";


    // ==========================================
    // TEST DATA
    // ==========================================

    private EmployeeResponse createEmployeeResponse() {

        return new EmployeeResponse(
                1L,
                "EMP001",
                "John",
                "Smith",
                "John Smith",
                "john@example.com",
                "0771234567",
                1L,
                "Engineering",
                "Software Engineer",
                new BigDecimal("75000.00"),
                LocalDate.of(2025, 1, 15),
                EmployeeStatus.ACTIVE,
                LocalDateTime.of(2025, 1, 15, 9, 0),
                LocalDateTime.of(2025, 1, 15, 9, 0)
        );
    }

    private String validEmployeeRequest() {

        return """
                {
                    "employeeCode": "EMP001",
                    "firstName": "John",
                    "lastName": "Smith",
                    "email": "john@example.com",
                    "phone": "0771234567",
                    "departmentId": 1,
                    "department": "Engineering",
                    "position": "Software Engineer",
                    "salary": 75000.00,
                    "hireDate": "2025-01-15",
                    "status": "ACTIVE"
                }
                """;
    }


    // ==========================================
    // 1. GET ALL EMPLOYEES
    // ==========================================

    @Test
    void shouldRetrieveAllEmployees() throws Exception {

        when(employeeService.getAllEmployees(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                eq(false),
                eq(adminEmail)
        )).thenReturn(List.of(createEmployeeResponse()));

        mockMvc.perform(get("/api/employees")
                .with(SecurityMockMvcRequestPostProcessors.user(adminEmail).roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Employees retrieved successfully"))
                .andExpect(jsonPath("$.data[0].id").value(1))
                .andExpect(jsonPath("$.data[0].firstName").value("John"))
                .andExpect(jsonPath("$.data[0].lastName").value("Smith"))
                .andExpect(jsonPath("$.data[0].email").value("john@example.com"))
                .andExpect(jsonPath("$.data[0].status").value("ACTIVE"));

        verify(employeeService).getAllEmployees(
                null, null, null, null, false, adminEmail
        );
    }


    @Test
    void shouldReturnEmptyEmployeeList() throws Exception {

        when(employeeService.getAllEmployees(
                any(), any(), any(), any(), anyBoolean(), anyString()
        )).thenReturn(List.of());

        mockMvc.perform(get("/api/employees")
                .with(SecurityMockMvcRequestPostProcessors.user(adminEmail).roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isEmpty());
    }


    @Test
    void shouldFilterEmployeesBySearch() throws Exception {

        when(employeeService.getAllEmployees(
                eq("John"),
                isNull(),
                isNull(),
                isNull(),
                eq(false),
                eq(adminEmail)
        )).thenReturn(List.of(createEmployeeResponse()));

        mockMvc.perform(get("/api/employees")
                .param("search", "John")
                .with(SecurityMockMvcRequestPostProcessors.user(adminEmail).roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].fullName").value("John Smith"));

        verify(employeeService).getAllEmployees(
                eq("John"), isNull(), isNull(), isNull(), eq(false), eq(adminEmail)
        );
    }


    @Test
    void shouldFilterEmployeesByDepartmentId() throws Exception {

        when(employeeService.getAllEmployees(
                isNull(),
                eq(1L),
                isNull(),
                isNull(),
                eq(false),
                eq(adminEmail)
        )).thenReturn(List.of(createEmployeeResponse()));

        mockMvc.perform(get("/api/employees")
                .param("departmentId", "1")
                .with(SecurityMockMvcRequestPostProcessors.user(adminEmail).roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].departmentId").value(1));

        verify(employeeService).getAllEmployees(
                isNull(), eq(1L), isNull(), isNull(), eq(false), eq(adminEmail)
        );
    }


    @Test
    void shouldFilterEmployeesByStatus() throws Exception {

        when(employeeService.getAllEmployees(
                isNull(),
                isNull(),
                isNull(),
                eq(EmployeeStatus.ACTIVE),
                eq(false),
                eq(adminEmail)
        )).thenReturn(List.of(createEmployeeResponse()));

        mockMvc.perform(get("/api/employees")
                .param("status", "ACTIVE")
                .with(SecurityMockMvcRequestPostProcessors.user(adminEmail).roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].status").value("ACTIVE"));

        verify(employeeService).getAllEmployees(
                isNull(), isNull(), isNull(), eq(EmployeeStatus.ACTIVE),
                eq(false), eq(adminEmail)
        );
    }


    @Test
    void shouldRejectInvalidEmployeeStatusFilter() throws Exception {

        mockMvc.perform(get("/api/employees")
                .param("status", "INVALID")
                .with(SecurityMockMvcRequestPostProcessors.user(adminEmail).roles("ADMIN")))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(employeeService);
    }


    @Test
    void shouldRestrictEmployeeListForEmployeeRole() throws Exception {

        when(employeeService.getAllEmployees(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                eq(true),
                eq(employeeEmail)
        )).thenReturn(List.of(createEmployeeResponse()));

        mockMvc.perform(get("/api/employees")
                .with(SecurityMockMvcRequestPostProcessors.user(employeeEmail).roles("EMPLOYEE")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        verify(employeeService).getAllEmployees(
                null, null, null, null, true, employeeEmail
        );
    }


    // ==========================================
    // 2. GET MY PROFILE
    // ==========================================

    @Test
    void shouldRetrieveMyEmployeeProfile() throws Exception {

        when(employeeService.getMyProfile(employeeEmail))
                .thenReturn(createEmployeeResponse());

        mockMvc.perform(get("/api/employees/me")
                .with(SecurityMockMvcRequestPostProcessors.user(employeeEmail).roles("EMPLOYEE")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Employee profile retrieved successfully"))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.fullName").value("John Smith"));

        verify(employeeService).getMyProfile(employeeEmail);
    }


    // ==========================================
    // 3. GET EMPLOYEE BY ID
    // ==========================================

    @Test
    void shouldRetrieveEmployeeById() throws Exception {

        when(employeeService.getEmployeeById(1L, false, adminEmail))
                .thenReturn(createEmployeeResponse());

        mockMvc.perform(get("/api/employees/1")
                .with(SecurityMockMvcRequestPostProcessors.user(adminEmail).roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Employee retrieved successfully"))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.email").value("john@example.com"));

        verify(employeeService).getEmployeeById(1L, false, adminEmail);
    }


    @Test
    void shouldRestrictEmployeeByIdForEmployeeRole() throws Exception {

        when(employeeService.getEmployeeById(1L, true, employeeEmail))
                .thenReturn(createEmployeeResponse());

        mockMvc.perform(get("/api/employees/1")
                .with(SecurityMockMvcRequestPostProcessors.user(employeeEmail).roles("EMPLOYEE")))
                .andExpect(status().isOk());

        verify(employeeService).getEmployeeById(1L, true, employeeEmail);
    }


    // ==========================================
    // 4. CREATE EMPLOYEE
    // ==========================================

    @Test
    void shouldCreateEmployeeSuccessfully() throws Exception {

        when(employeeService.createEmployee(any(EmployeeRequest.class)))
                .thenReturn(createEmployeeResponse());

        mockMvc.perform(post("/api/employees")
                .with(SecurityMockMvcRequestPostProcessors.user(adminEmail).roles("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(validEmployeeRequest()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Employee created successfully"))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.fullName").value("John Smith"));

        verify(employeeService).createEmployee(any(EmployeeRequest.class));
    }


    @Test
    void shouldAllowHrToCreateEmployee() throws Exception {

        when(employeeService.createEmployee(any(EmployeeRequest.class)))
                .thenReturn(createEmployeeResponse());

        mockMvc.perform(post("/api/employees")
                .with(SecurityMockMvcRequestPostProcessors.user(hrEmail).roles("HR"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(validEmployeeRequest()))
                .andExpect(status().isCreated());

        verify(employeeService).createEmployee(any(EmployeeRequest.class));
    }


    @Test
    void shouldRejectEmployeeCreationByEmployeeRole() throws Exception {

        mockMvc.perform(post("/api/employees")
                .with(SecurityMockMvcRequestPostProcessors.user(employeeEmail).roles("EMPLOYEE"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(validEmployeeRequest()))
                .andExpect(status().isForbidden());

        verifyNoInteractions(employeeService);
    }


    @Test
    void shouldRejectEmployeeCreationWithInvalidData() throws Exception {

        String request = """
                {
                    "employeeCode": "EMP001",
                    "firstName": "",
                    "lastName": "",
                    "email": "invalid-email",
                    "phone": "0771234567",
                    "position": "",
                    "salary": 0,
                    "hireDate": "2025-01-15",
                    "status": "ACTIVE"
                }
                """;

        mockMvc.perform(post("/api/employees")
                .with(SecurityMockMvcRequestPostProcessors.user(adminEmail).roles("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(employeeService);
    }


    // ==========================================
    // 5. UPDATE EMPLOYEE
    // ==========================================

    @Test
    void shouldUpdateEmployeeSuccessfully() throws Exception {

        when(employeeService.updateEmployee(eq(1L), any(EmployeeRequest.class)))
                .thenReturn(createEmployeeResponse());

        mockMvc.perform(put("/api/employees/1")
                .with(SecurityMockMvcRequestPostProcessors.user(adminEmail).roles("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(validEmployeeRequest()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Employee updated successfully"))
                .andExpect(jsonPath("$.data.id").value(1));

        verify(employeeService).updateEmployee(eq(1L), any(EmployeeRequest.class));
    }


    @Test
    void shouldRejectEmployeeUpdateByEmployeeRole() throws Exception {

        mockMvc.perform(put("/api/employees/1")
                .with(SecurityMockMvcRequestPostProcessors.user(employeeEmail).roles("EMPLOYEE"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(validEmployeeRequest()))
                .andExpect(status().isForbidden());

        verifyNoInteractions(employeeService);
    }


    // ==========================================
    // 6. ACTIVATE AND DEACTIVATE EMPLOYEE
    // ==========================================

    @Test
    void shouldDeactivateEmployeeSuccessfully() throws Exception {

        EmployeeResponse inactiveEmployee = createEmployeeResponse();
        inactiveEmployee = new EmployeeResponse(
                1L, "EMP001", "John", "Smith", "John Smith",
                "john@example.com", "0771234567", 1L, "Engineering",
                "Software Engineer", new BigDecimal("75000"),
                LocalDate.of(2025, 1, 15), EmployeeStatus.INACTIVE,
                LocalDateTime.now(), LocalDateTime.now()
        );

        when(employeeService.updateEmployeeStatus(1L, EmployeeStatus.INACTIVE))
                .thenReturn(inactiveEmployee);

        mockMvc.perform(patch("/api/employees/1/deactivate")
                .with(SecurityMockMvcRequestPostProcessors.user(adminEmail).roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Employee deactivated successfully"))
                .andExpect(jsonPath("$.data.status").value("INACTIVE"));

        verify(employeeService).updateEmployeeStatus(1L, EmployeeStatus.INACTIVE);
    }


    @Test
    void shouldActivateEmployeeSuccessfully() throws Exception {

        when(employeeService.updateEmployeeStatus(1L, EmployeeStatus.ACTIVE))
                .thenReturn(createEmployeeResponse());

        mockMvc.perform(patch("/api/employees/1/activate")
                .with(SecurityMockMvcRequestPostProcessors.user(adminEmail).roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Employee activated successfully"))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"));

        verify(employeeService).updateEmployeeStatus(1L, EmployeeStatus.ACTIVE);
    }


    // ==========================================
    // 7. UPDATE EMPLOYEE STATUS
    // ==========================================

    @Test
    void shouldUpdateEmployeeStatusSuccessfully() throws Exception {

        EmployeeResponse inactiveEmployee = new EmployeeResponse(
                1L, "EMP001", "John", "Smith", "John Smith",
                "john@example.com", "0771234567", 1L, "Engineering",
                "Software Engineer", new BigDecimal("75000"),
                LocalDate.of(2025, 1, 15), EmployeeStatus.INACTIVE,
                LocalDateTime.now(), LocalDateTime.now()
        );

        when(employeeService.updateEmployeeStatus(1L, EmployeeStatus.INACTIVE))
                .thenReturn(inactiveEmployee);

        mockMvc.perform(patch("/api/employees/1/status")
                .with(SecurityMockMvcRequestPostProcessors.user(adminEmail).roles("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "status": "INACTIVE"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Employee status updated successfully"))
                .andExpect(jsonPath("$.data.status").value("INACTIVE"));

        verify(employeeService).updateEmployeeStatus(1L, EmployeeStatus.INACTIVE);
    }


    @Test
    void shouldRejectStatusUpdateWithoutStatus() throws Exception {

        mockMvc.perform(patch("/api/employees/1/status")
                .with(SecurityMockMvcRequestPostProcessors.user(adminEmail).roles("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(employeeService);
    }


    // ==========================================
    // 8. DELETE EMPLOYEE
    // ==========================================

    @Test
    void shouldDeleteEmployeeSuccessfully() throws Exception {

        doNothing().when(employeeService).deleteEmployee(1L);

        mockMvc.perform(delete("/api/employees/1")
                .with(SecurityMockMvcRequestPostProcessors.user(adminEmail).roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Employee deleted successfully"));

        verify(employeeService).deleteEmployee(1L);
    }


    @Test
    void shouldRejectEmployeeDeletionByEmployeeRole() throws Exception {

        mockMvc.perform(delete("/api/employees/1")
                .with(SecurityMockMvcRequestPostProcessors.user(employeeEmail).roles("EMPLOYEE")))
                .andExpect(status().isForbidden());

        verifyNoInteractions(employeeService);
    }


    // ==========================================
    // 9. UNAUTHENTICATED ACCESS
    // ==========================================

    @Test
    void shouldRejectUnauthenticatedEmployeeListRequest() throws Exception {

        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(employeeService);
    }


    @Test
    void shouldRejectUnauthenticatedEmployeeCreation() throws Exception {

        mockMvc.perform(post("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(validEmployeeRequest()))
                .andExpect(status().isForbidden());

        verifyNoInteractions(employeeService);
    }
}
