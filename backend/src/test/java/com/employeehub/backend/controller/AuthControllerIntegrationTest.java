
package com.employeehub.backend.controller;

import com.employeehub.backend.entity.User;
import com.employeehub.backend.dto.LoginRequest;
import com.employeehub.backend.dto.LoginResponse;
import com.employeehub.backend.dto.UserResponse;
import com.employeehub.backend.security.JwtService;
import com.employeehub.backend.security.TokenBlacklistService;
import com.employeehub.backend.service.AuthService;
import com.employeehub.backend.service.PasswordResetService;
import com.employeehub.backend.service.UserService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;

import java.util.Date;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private TokenBlacklistService tokenBlacklistService;

    @MockitoBean
    private PasswordResetService passwordResetService;


    // ==========================================
    // 1. REGISTRATION TESTS
    // ==========================================

    @Test
    void shouldRegisterUserSuccessfully() throws Exception {

        String request = """
                {
                    "fullName": "John Smith",
                    "email": "john@example.com",
                    "password": "password123"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Registration request submitted. Please wait for admin approval."));

        verify(userService).registerUser(any(User.class));
    }


    @Test
    void shouldTrimFullNameDuringRegistration() throws Exception {

        String request = """
                {
                    "fullName": "  John Smith  ",
                    "email": "john@example.com",
                    "password": "password123"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isCreated());

        org.mockito.ArgumentCaptor<User> captor =
                org.mockito.ArgumentCaptor.forClass(User.class);

        verify(userService).registerUser(captor.capture());

        org.junit.jupiter.api.Assertions.assertEquals(
                "John Smith",
                captor.getValue().getFullName()
        );
    }


    @Test
    void shouldRejectRegistrationWithEmptyFields() throws Exception {

        String request = """
                {
                    "fullName": "",
                    "email": "",
                    "password": ""
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }


    @Test
    void shouldRejectRegistrationWithInvalidEmail() throws Exception {

        String request = """
                {
                    "fullName": "John Smith",
                    "email": "invalid-email",
                    "password": "password123"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }


    @Test
    void shouldRejectRegistrationWithShortPassword() throws Exception {

        String request = """
                {
                    "fullName": "John Smith",
                    "email": "john@example.com",
                    "password": "123"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }


    // ==========================================
    // 2. LOGIN TESTS
    // ==========================================

    @Test
    void shouldLoginSuccessfully() throws Exception {

        LoginResponse loginResponse = new LoginResponse(
                1L,
                10L,
                "mock-jwt-token",
                "john@example.com",
                "John Smith",
                "ADMIN"
        );

        when(authService.login(any(LoginRequest.class)))
                .thenReturn(loginResponse);

        String request = """
                {
                    "email": "john@example.com",
                    "password": "password123"
                }
                """;

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Login successful"))
                .andExpect(jsonPath("$.data.userId").value(1))
                .andExpect(jsonPath("$.data.employeeId").value(10))
                .andExpect(jsonPath("$.data.token").value("mock-jwt-token"))
                .andExpect(jsonPath("$.data.email").value("john@example.com"))
                .andExpect(jsonPath("$.data.fullName").value("John Smith"))
                .andExpect(jsonPath("$.data.role").value("ADMIN"));

        verify(authService).login(any(LoginRequest.class));
    }


    @Test
    void shouldRejectLoginWithEmptyFields() throws Exception {

        String request = """
                {
                    "email": "",
                    "password": ""
                }
                """;

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }


    @Test
    void shouldRejectLoginWithInvalidEmail() throws Exception {

        String request = """
                {
                    "email": "invalid-email",
                    "password": "password123"
                }
                """;

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }


    // ==========================================
    // 3. LOGOUT TESTS
    // ==========================================

    @Test
    void shouldLogoutSuccessfully() throws Exception {

        mockMvc.perform(post("/api/auth/logout")
                .with(SecurityMockMvcRequestPostProcessors.user("john@example.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Logged out successfully"));

        verifyNoInteractions(tokenBlacklistService);
    }


    @Test
    void shouldBlacklistTokenDuringLogout() throws Exception {

        Date expiration = new Date(System.currentTimeMillis() + 60000);

        when(jwtService.extractExpiration("mock-jwt-token"))
                .thenReturn(expiration);

        mockMvc.perform(post("/api/auth/logout")
                .with(SecurityMockMvcRequestPostProcessors.user("john@example.com"))
                .header("Authorization", "Bearer mock-jwt-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        verify(jwtService).extractExpiration("mock-jwt-token");

        verify(tokenBlacklistService).blacklistToken(
                "mock-jwt-token",
                expiration
        );
    }


    // ==========================================
    // 4. CURRENT USER TESTS
    // ==========================================

    @Test
    void shouldRejectUnauthenticatedCurrentUserRequest() throws Exception {

        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(userService);
    }


    @Test
    void shouldRetrieveCurrentUser() throws Exception {

        User user = new User();

        user.setFullName("John Smith");
        user.setEmail("john@example.com");

        when(userService.getByEmail("john@example.com"))
                .thenReturn(user);

        when(userService.toResponse(user))
                .thenReturn(mock(UserResponse.class));

        mockMvc.perform(get("/api/auth/me")
                .with(SecurityMockMvcRequestPostProcessors.user("john@example.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Current user retrieved successfully"));

        verify(userService).getByEmail("john@example.com");
        verify(userService).toResponse(user);
    }


    // ==========================================
    // 5. CHANGE PASSWORD TESTS
    // ==========================================

    @Test
    void shouldRejectUnauthenticatedPasswordChange() throws Exception {

        String request = """
                {
                    "currentPassword": "oldpassword",
                    "newPassword": "newpassword123"
                }
                """;

        mockMvc.perform(post("/api/auth/change-password")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isForbidden());

        verifyNoInteractions(userService);
    }


    @Test
    void shouldChangePasswordSuccessfully() throws Exception {

        String request = """
                {
                    "currentPassword": "oldpassword",
                    "newPassword": "newpassword123"
                }
                """;

        mockMvc.perform(post("/api/auth/change-password")
                .with(SecurityMockMvcRequestPostProcessors.user("john@example.com"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Password updated successfully"));

        verify(userService).changePassword(
                "john@example.com",
                "oldpassword",
                "newpassword123"
        );
    }


    @Test
    void shouldRejectShortNewPassword() throws Exception {

        String request = """
                {
                    "currentPassword": "oldpassword",
                    "newPassword": "123"
                }
                """;

        mockMvc.perform(post("/api/auth/change-password")
                .with(SecurityMockMvcRequestPostProcessors.user("john@example.com"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isBadRequest());

        verify(userService, never()).changePassword(
                any(),
                any(),
                any()
        );
    }


    @Test
    void shouldRejectPasswordChangeWithEmptyFields() throws Exception {

        String request = """
                {
                    "currentPassword": "",
                    "newPassword": ""
                }
                """;

        mockMvc.perform(post("/api/auth/change-password")
                .with(SecurityMockMvcRequestPostProcessors.user("john@example.com"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isBadRequest());

        verify(userService, never()).changePassword(
                any(),
                any(),
                any()
        );
    }

    // ==========================================
    // 6. FORGOT PASSWORD & OTP RESET TESTS
    // ==========================================

    @Test
    void shouldSendForgotPasswordOtpSuccessfully() throws Exception {
        String request = """
                {
                    "email": "john@example.com"
                }
                """;

        mockMvc.perform(post("/api/auth/forgot-password")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("If the account is eligible, a password reset OTP has been sent."));

        verify(passwordResetService).requestOtp("john@example.com");
    }

    @Test
    void shouldVerifyResetOtpAndReturnResetToken() throws Exception {
        when(passwordResetService.verifyOtp("john@example.com", "123456"))
                .thenReturn("reset-token-abc");

        String request = """
                {
                    "email": "john@example.com",
                    "otp": "123456"
                }
                """;

        mockMvc.perform(post("/api/auth/verify-reset-otp")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("OTP verified successfully. You can now reset your password."))
                .andExpect(jsonPath("$.data").value("reset-token-abc"));

        verify(passwordResetService).verifyOtp("john@example.com", "123456");
    }

    @Test
    void shouldRejectInvalidOtpFormatOnVerify() throws Exception {
        String request = """
                {
                    "email": "john@example.com",
                    "otp": "12ab"
                }
                """;

        mockMvc.perform(post("/api/auth/verify-reset-otp")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(passwordResetService);
    }

    @Test
    void shouldResetPasswordUsingResetTokenSuccessfully() throws Exception {
        String request = """
                {
                    "resetToken": "reset-token-abc",
                    "newPassword": "newpassword123"
                }
                """;

        mockMvc.perform(post("/api/auth/reset-password")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Password reset successfully. Please log in with your new password."));

        verify(passwordResetService).resetPassword("reset-token-abc", "newpassword123");
    }
}
