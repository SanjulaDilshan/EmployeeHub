package com.employeehub.backend.service;

import com.employeehub.backend.dto.LoginRequest;
import com.employeehub.backend.dto.LoginResponse;
import com.employeehub.backend.entity.Employee;
import com.employeehub.backend.entity.User;
import com.employeehub.backend.repository.EmployeeRepository;
import com.employeehub.backend.repository.UserRepository;
import com.employeehub.backend.security.JwtService;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final JwtService jwtService;

    public AuthService(
            AuthenticationManager authenticationManager,
            UserRepository userRepository,
            EmployeeRepository employeeRepository,
            JwtService jwtService) {

        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.employeeRepository = employeeRepository;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        normalizedEmail,
                        request.getPassword()
                )
        );

        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );

        Long employeeId = employeeRepository.findByEmailIgnoreCase(user.getEmail())
                .map(Employee::getId)
                .orElse(null);

        String token = jwtService.generateToken(user.getEmail());

        return new LoginResponse(
                user.getId(),
                employeeId,
                token,
                user.getEmail(),
                user.getFullName(),
                user.getRole().name()
        );
    }
}
