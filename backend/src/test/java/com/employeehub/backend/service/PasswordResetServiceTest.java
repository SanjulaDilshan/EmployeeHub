package com.employeehub.backend.service;

import com.employeehub.backend.entity.PasswordResetOtp;
import com.employeehub.backend.entity.PasswordResetToken;
import com.employeehub.backend.entity.User;
import com.employeehub.backend.enums.RegistrationStatus;
import com.employeehub.backend.enums.Role;
import com.employeehub.backend.exception.BusinessException;
import com.employeehub.backend.exception.ResourceNotFoundException;
import com.employeehub.backend.repository.PasswordResetOtpRepository;
import com.employeehub.backend.repository.PasswordResetTokenRepository;
import com.employeehub.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PasswordResetServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordResetOtpRepository otpRepository;
    @Mock
    private PasswordResetTokenRepository tokenRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private EmailService emailService;

    @InjectMocks
    private PasswordResetService passwordResetService;

    private User approvedUser;

    @BeforeEach
    void setUp() {
        approvedUser = new User();
        approvedUser.setId(1L);
        approvedUser.setFullName("John Smith");
        approvedUser.setEmail("john@example.com");
        approvedUser.setPassword("hashedOldPassword");
        approvedUser.setRole(Role.EMPLOYEE);
        approvedUser.setStatus(RegistrationStatus.APPROVED);
    }

    @Test
    void requestOtp_sendsSixDigitOtpForApprovedUser() {
        when(userRepository.findByEmailIgnoreCase("john@example.com"))
                .thenReturn(Optional.of(approvedUser));
        when(passwordEncoder.encode(anyString())).thenReturn("hashedOtp");
        when(otpRepository.save(any(PasswordResetOtp.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        passwordResetService.requestOtp("  JOHN@EXAMPLE.COM ");

        verify(otpRepository).invalidateActiveOtpsForEmail("john@example.com");
        verify(tokenRepository).invalidateActiveTokensForEmail("john@example.com");

        ArgumentCaptor<String> otpCaptor = ArgumentCaptor.forClass(String.class);
        verify(emailService).sendPasswordResetOtp(
                eq("john@example.com"),
                eq("John Smith"),
                otpCaptor.capture(),
                eq(PasswordResetService.OTP_EXPIRY_MINUTES)
        );
        assertTrue(otpCaptor.getValue().matches("\\d{6}"));
    }

    @Test
    void requestOtp_rejectsUnknownOrPendingUser() {
        when(userRepository.findByEmailIgnoreCase("missing@example.com"))
                .thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> passwordResetService.requestOtp("missing@example.com"));

        approvedUser.setStatus(RegistrationStatus.PENDING);
        when(userRepository.findByEmailIgnoreCase("john@example.com"))
                .thenReturn(Optional.of(approvedUser));
        assertThrows(BusinessException.class,
                () -> passwordResetService.requestOtp("john@example.com"));

        verifyNoInteractions(emailService);
    }

    @Test
    void verifyOtp_consumesOtpAndIssuesResetToken() {
        PasswordResetOtp active = new PasswordResetOtp();
        active.setEmail("john@example.com");
        active.setOtpHash("hashed123456");
        active.setExpiresAt(LocalDateTime.now().plusMinutes(5));
        active.setUsed(false);
        active.setAttempts(0);

        when(userRepository.findByEmailIgnoreCase("john@example.com"))
                .thenReturn(Optional.of(approvedUser));
        when(otpRepository.findTopByEmailIgnoreCaseAndUsedFalseOrderByCreatedAtDesc("john@example.com"))
                .thenReturn(Optional.of(active));
        when(passwordEncoder.matches("123456", "hashed123456")).thenReturn(true);
        when(tokenRepository.save(any(PasswordResetToken.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        String token = passwordResetService.verifyOtp("john@example.com", "123456");

        assertNotNull(token);
        assertFalse(token.isBlank());
        assertTrue(active.isUsed());
        verify(otpRepository).saveAndFlush(active);
        verify(tokenRepository).invalidateActiveTokensForEmail("john@example.com");
        verify(tokenRepository).save(any(PasswordResetToken.class));
    }

    @Test
    void verifyOtp_rejectsInvalidAndExpiredOtp() {
        PasswordResetOtp active = new PasswordResetOtp();
        active.setEmail("john@example.com");
        active.setOtpHash("hashed123456");
        active.setExpiresAt(LocalDateTime.now().plusMinutes(5));
        active.setUsed(false);
        active.setAttempts(0);

        when(userRepository.findByEmailIgnoreCase("john@example.com"))
                .thenReturn(Optional.of(approvedUser));
        when(otpRepository.findTopByEmailIgnoreCaseAndUsedFalseOrderByCreatedAtDesc("john@example.com"))
                .thenReturn(Optional.of(active));
        when(passwordEncoder.matches("000000", "hashed123456")).thenReturn(false);

        assertThrows(BusinessException.class,
                () -> passwordResetService.verifyOtp("john@example.com", "000000"));
        assertEquals(1, active.getAttempts());

        active.setExpiresAt(LocalDateTime.now().minusMinutes(1));
        assertThrows(BusinessException.class,
                () -> passwordResetService.verifyOtp("john@example.com", "123456"));
        assertTrue(active.isUsed());
    }

    @Test
    void resetPassword_consumesResetTokenAndUpdatesEncodedPassword() {
        PasswordResetToken tokenEntity = new PasswordResetToken();
        tokenEntity.setEmail("john@example.com");
        tokenEntity.setTokenHash("someHash");
        tokenEntity.setExpiresAt(LocalDateTime.now().plusMinutes(5));
        tokenEntity.setUsed(false);

        when(tokenRepository.findByTokenHashAndUsedFalse(anyString()))
                .thenReturn(Optional.of(tokenEntity));
        when(userRepository.findByEmailIgnoreCase("john@example.com"))
                .thenReturn(Optional.of(approvedUser));
        when(passwordEncoder.matches("NewPassword123!", "hashedOldPassword")).thenReturn(false);
        when(passwordEncoder.encode("NewPassword123!")).thenReturn("hashedNewPassword");

        passwordResetService.resetPassword("sample-reset-token", "NewPassword123!");

        assertTrue(tokenEntity.isUsed());
        assertEquals("hashedNewPassword", approvedUser.getPassword());
        verify(tokenRepository).saveAndFlush(tokenEntity);
        verify(tokenRepository).invalidateActiveTokensForEmail("john@example.com");
        verify(userRepository).save(approvedUser);
    }
}
