
package com.employeehub.backend.service;

import com.employeehub.backend.dto.LoginRequest;
import com.employeehub.backend.dto.LoginResponse;
import com.employeehub.backend.entity.Employee;
import com.employeehub.backend.entity.User;
import com.employeehub.backend.enums.Role;
import com.employeehub.backend.repository.EmployeeRepository;
import com.employeehub.backend.repository.UserRepository;
import com.employeehub.backend.security.JwtService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserRepository userRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private User user;
    private LoginRequest loginRequest;

    @BeforeEach
    void setUp() {

        user = new User();
        user.setId(1L);
        user.setFullName("John Smith");
        user.setEmail("john@example.com");
        user.setPassword("hashedPassword");
        user.setRole(Role.ADMIN);

        loginRequest = new LoginRequest();
        loginRequest.setEmail("john@example.com");
        loginRequest.setPassword("password123");
    }

    // 1. Successful login with linked employee
    @Test
    void shouldLoginSuccessfullyWithLinkedEmployee() {

        Employee employee = mock(Employee.class);

        when(userRepository.findByEmailIgnoreCase("john@example.com"))
                .thenReturn(Optional.of(user));

        when(employeeRepository.findByEmailIgnoreCase("john@example.com"))
                .thenReturn(Optional.of(employee));

        when(employee.getId()).thenReturn(10L);

        when(jwtService.generateToken("john@example.com"))
                .thenReturn("mock-jwt-token");

        LoginResponse response = authService.login(loginRequest);

        assertNotNull(response);
        assertEquals(1L, response.getUserId());
        assertEquals(10L, response.getEmployeeId());
        assertEquals("mock-jwt-token", response.getToken());
        assertEquals("john@example.com", response.getEmail());
        assertEquals("John Smith", response.getFullName());
        assertEquals("ADMIN", response.getRole());

        verify(authenticationManager).authenticate(any(
                UsernamePasswordAuthenticationToken.class));

        verify(userRepository).findByEmailIgnoreCase("john@example.com");
        verify(employeeRepository).findByEmailIgnoreCase("john@example.com");
        verify(jwtService).generateToken("john@example.com");
    }

    // 2. Email should be trimmed and converted to lowercase
    @Test
    void shouldNormalizeEmailBeforeAuthentication() {

        loginRequest.setEmail("  JOHN@EXAMPLE.COM  ");

        when(userRepository.findByEmailIgnoreCase("john@example.com"))
                .thenReturn(Optional.of(user));

        when(employeeRepository.findByEmailIgnoreCase("john@example.com"))
                .thenReturn(Optional.empty());

        when(jwtService.generateToken("john@example.com"))
                .thenReturn("mock-jwt-token");

        LoginResponse response = authService.login(loginRequest);

        ArgumentCaptor<UsernamePasswordAuthenticationToken> captor =
                ArgumentCaptor.forClass(UsernamePasswordAuthenticationToken.class);

        verify(authenticationManager).authenticate(captor.capture());

        assertEquals("john@example.com", captor.getValue().getPrincipal());
        assertEquals("password123", captor.getValue().getCredentials());

        assertEquals("john@example.com", response.getEmail());
    }

    // 3. Successful login without linked employee
    @Test
    void shouldLoginSuccessfullyWithoutLinkedEmployee() {

        when(userRepository.findByEmailIgnoreCase("john@example.com"))
                .thenReturn(Optional.of(user));

        when(employeeRepository.findByEmailIgnoreCase("john@example.com"))
                .thenReturn(Optional.empty());

        when(jwtService.generateToken("john@example.com"))
                .thenReturn("mock-jwt-token");

        LoginResponse response = authService.login(loginRequest);

        assertNotNull(response);
        assertEquals(1L, response.getUserId());
        assertNull(response.getEmployeeId());
        assertEquals("mock-jwt-token", response.getToken());
        assertEquals("john@example.com", response.getEmail());
    }

    // 4. Invalid credentials should stop login
    @Test
    void shouldThrowExceptionWhenCredentialsAreInvalid() {

        doThrow(new BadCredentialsException("Invalid credentials"))
                .when(authenticationManager)
                .authenticate(any(UsernamePasswordAuthenticationToken.class));

        assertThrows(
                BadCredentialsException.class,
                () -> authService.login(loginRequest)
        );

        verify(authenticationManager).authenticate(any(
                UsernamePasswordAuthenticationToken.class));

        verifyNoInteractions(userRepository);
        verifyNoInteractions(employeeRepository);
        verifyNoInteractions(jwtService);
    }

    // 5. User should not be found after successful authentication
    @Test
    void shouldThrowExceptionWhenUserDoesNotExist() {

        when(userRepository.findByEmailIgnoreCase("john@example.com"))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> authService.login(loginRequest)
        );

        assertEquals("User not found", exception.getMessage());

        verify(authenticationManager).authenticate(any(
                UsernamePasswordAuthenticationToken.class));

        verify(userRepository).findByEmailIgnoreCase("john@example.com");

        verifyNoInteractions(employeeRepository);
        verifyNoInteractions(jwtService);
    }

    // 6. JWT should be generated using the user's email
    @Test
    void shouldGenerateJwtUsingUserEmail() {

        when(userRepository.findByEmailIgnoreCase("john@example.com"))
                .thenReturn(Optional.of(user));

        when(employeeRepository.findByEmailIgnoreCase("john@example.com"))
                .thenReturn(Optional.empty());

        when(jwtService.generateToken("john@example.com"))
                .thenReturn("generated-token");

        LoginResponse response = authService.login(loginRequest);

        assertEquals("generated-token", response.getToken());

        verify(jwtService).generateToken("john@example.com");
    }

    // 7. Login response should contain correct user details and role
    @Test
    void shouldReturnCorrectUserDetailsAndRole() {

        user.setRole(Role.HR);

        when(userRepository.findByEmailIgnoreCase("john@example.com"))
                .thenReturn(Optional.of(user));

        when(employeeRepository.findByEmailIgnoreCase("john@example.com"))
                .thenReturn(Optional.empty());

        when(jwtService.generateToken("john@example.com"))
                .thenReturn("hr-token");

        LoginResponse response = authService.login(loginRequest);

        assertEquals(1L, response.getUserId());
        assertEquals("john@example.com", response.getEmail());
        assertEquals("John Smith", response.getFullName());
        assertEquals("HR", response.getRole());
        assertEquals("hr-token", response.getToken());
    }

    // 8. Employee ID should be returned correctly
    @Test
    void shouldReturnCorrectEmployeeId() {

        Employee employee = mock(Employee.class);

        when(userRepository.findByEmailIgnoreCase("john@example.com"))
                .thenReturn(Optional.of(user));

        when(employeeRepository.findByEmailIgnoreCase("john@example.com"))
                .thenReturn(Optional.of(employee));

        when(employee.getId()).thenReturn(25L);

        when(jwtService.generateToken("john@example.com"))
                .thenReturn("employee-token");

        LoginResponse response = authService.login(loginRequest);

        assertEquals(25L, response.getEmployeeId());
    }
}
