
package com.employeehub.backend.controller;

import com.employeehub.backend.dto.ApiResponse;
import com.employeehub.backend.dto.ChangePasswordRequest;
import com.employeehub.backend.dto.ForgotPasswordRequest;
import com.employeehub.backend.dto.LoginRequest;
import com.employeehub.backend.dto.LoginResponse;
import com.employeehub.backend.dto.RegistrationRequest;
import com.employeehub.backend.dto.ResetPasswordRequest;
import com.employeehub.backend.dto.UserResponse;
import com.employeehub.backend.dto.VerifyOtpRequest;

import com.employeehub.backend.entity.User;
import com.employeehub.backend.security.JwtService;
import com.employeehub.backend.security.TokenBlacklistService;
import com.employeehub.backend.service.AuthService;
import com.employeehub.backend.service.PasswordResetService;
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
    private final PasswordResetService passwordResetService;

    public AuthController(
            UserService userService,
            AuthService authService,
            JwtService jwtService,
            TokenBlacklistService tokenBlacklistService,
            PasswordResetService passwordResetService) {

        this.userService = userService;
        this.authService = authService;
        this.jwtService = jwtService;
        this.tokenBlacklistService = tokenBlacklistService;
        this.passwordResetService = passwordResetService;
    }

    // REGISTER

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

    // LOGIN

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

    // LOGOUT

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            HttpServletRequest request) {

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {

            String token = authHeader.substring(7);

            try {
                tokenBlacklistService.blacklistToken(
                        token,
                        jwtService.extractExpiration(token)
                );
            } catch (Exception ignored) {
                // Token already invalid or expired
            }
        }

        SecurityContextHolder.clearContext();

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Logged out successfully",
                        null
                )
        );
    }

    // CURRENT USER

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser(
            Authentication authentication) {

        User user = userService.getByEmail(authentication.getName());

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Current user retrieved successfully",
                        userService.toResponse(user)
                )
        );
    }

    // CHANGE PASSWORD (AUTHENTICATED USER)

    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            Authentication authentication,
            @Valid @RequestBody ChangePasswordRequest request) {

        userService.changePassword(
                authentication.getName(),
                request.getCurrentPassword(),
                request.getNewPassword()
        );

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Password updated successfully",
                        null
                )
        );
    }

    // STEP 1: REQUEST PASSWORD RESET OTP

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<Void>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {

        passwordResetService.requestOtp(request.getEmail());

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "If the account is eligible, a password reset OTP has been sent.",
                        null
                )
        );
    }

    // STEP 2: VERIFY OTP AND RECEIVE RESET TOKEN

    @PostMapping("/verify-reset-otp")
    public ResponseEntity<ApiResponse<String>> verifyResetOtp(
            @Valid @RequestBody VerifyOtpRequest request) {

        String resetToken = passwordResetService.verifyOtp(
                request.getEmail(),
                request.getOtp()
        );

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "OTP verified successfully. You can now reset your password.",
                        resetToken
                )
        );
    }

    // STEP 3: RESET PASSWORD USING RESET TOKEN

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {

        passwordResetService.resetPassword(
                request.getResetToken(),
                request.getNewPassword()
        );

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Password reset successfully. Please log in with your new password.",
                        null
                )
        );
    }
}
