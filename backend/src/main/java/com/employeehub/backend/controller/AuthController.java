package com.employeehub.backend.controller;

import com.employeehub.backend.dto.ApiResponse;
import com.employeehub.backend.dto.ChangePasswordRequest;
import com.employeehub.backend.dto.LoginRequest;
import com.employeehub.backend.dto.LoginResponse;
import com.employeehub.backend.dto.RegistrationRequest;
import com.employeehub.backend.dto.UserResponse;
import com.employeehub.backend.entity.User;
import com.employeehub.backend.security.JwtService;
import com.employeehub.backend.security.TokenBlacklistService;
import com.employeehub.backend.service.AuthService;
import com.employeehub.backend.service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final AuthService authService;
    private final JwtService jwtService;
    private final TokenBlacklistService tokenBlacklistService;

    public AuthController(
            UserService userService,
            AuthService authService,
            JwtService jwtService,
            TokenBlacklistService tokenBlacklistService) {

        this.userService = userService;
        this.authService = authService;
        this.jwtService = jwtService;
        this.tokenBlacklistService = tokenBlacklistService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<String>> register(
            @Valid @RequestBody RegistrationRequest request) {

        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());

        userService.registerUser(user);

        ApiResponse<String> response = new ApiResponse<>(
                true,
                "Registration request submitted. Please wait for admin approval.",
                null
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest request) {

        LoginResponse loginResponse = authService.login(request);

        ApiResponse<LoginResponse> response = new ApiResponse<>(
                true,
                "Login successful",
                loginResponse
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            try {
                tokenBlacklistService.blacklistToken(token, jwtService.extractExpiration(token));
            } catch (Exception ignored) {
                // Token already invalid or expired
            }
        }
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok(new ApiResponse<>(true, "Logged out successfully", null));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser(Authentication authentication) {
        User user = userService.getByEmail(authentication.getName());
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Current user retrieved successfully", userService.toResponse(user))
        );
    }

    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            Authentication authentication,
            @Valid @RequestBody ChangePasswordRequest request) {

        userService.changePassword(
                authentication.getName(),
                request.getCurrentPassword(),
                request.getNewPassword()
        );

        return ResponseEntity.ok(new ApiResponse<>(true, "Password updated successfully", null));
    }
}
