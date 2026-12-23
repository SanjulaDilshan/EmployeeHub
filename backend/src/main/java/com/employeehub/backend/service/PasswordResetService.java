
package com.employeehub.backend.service;

import com.employeehub.backend.entity.PasswordResetOtp;
import com.employeehub.backend.entity.PasswordResetToken;
import com.employeehub.backend.entity.User;
import com.employeehub.backend.enums.RegistrationStatus;
import com.employeehub.backend.exception.BusinessException;
import com.employeehub.backend.exception.ResourceNotFoundException;
import com.employeehub.backend.repository.PasswordResetOtpRepository;
import com.employeehub.backend.repository.PasswordResetTokenRepository;
import com.employeehub.backend.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class PasswordResetService {

    public static final int OTP_EXPIRY_MINUTES = 10;
    public static final int MAX_OTP_ATTEMPTS = 5;
    public static final int RESET_TOKEN_EXPIRY_MINUTES = 5;

    private final UserRepository userRepository;
    private final PasswordResetOtpRepository otpRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    private final SecureRandom secureRandom = new SecureRandom();

    public PasswordResetService(
            UserRepository userRepository,
            PasswordResetOtpRepository otpRepository,
            PasswordResetTokenRepository tokenRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService) {

        this.userRepository = userRepository;
        this.otpRepository = otpRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    // STEP 1: Request OTP

    @Transactional
    public void requestOtp(String rawEmail) {

        String email = normalizeEmail(rawEmail);

        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No account found with email: " + email
                ));

        if (user.getStatus() != RegistrationStatus.APPROVED) {
            throw new BusinessException(
                    "Your account is not approved. Only approved accounts can reset passwords."
            );
        }

        // Invalidate previous OTPs and reset tokens.
        otpRepository.invalidateActiveOtpsForEmail(email);
        tokenRepository.invalidateActiveTokensForEmail(email);

        // Generate a six-digit OTP.
        String otp = String.format(
                "%06d",
                secureRandom.nextInt(1_000_000)
        );

        PasswordResetOtp otpEntity = new PasswordResetOtp();

        otpEntity.setEmail(email);
        otpEntity.setOtpHash(passwordEncoder.encode(otp));
        otpEntity.setExpiresAt(
                LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES)
        );
        otpEntity.setUsed(false);
        otpEntity.setAttempts(0);

        otpRepository.save(otpEntity);

        emailService.sendPasswordResetOtp(
                user.getEmail(),
                user.getFullName(),
                otp,
                OTP_EXPIRY_MINUTES
        );
    }

    // STEP 2: Verify OTP and generate reset token

    @Transactional(noRollbackFor = BusinessException.class)
    public String verifyOtp(String rawEmail, String rawOtp) {

        String email = normalizeEmail(rawEmail);

        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No account found with email: " + email
                ));

        if (user.getStatus() != RegistrationStatus.APPROVED) {
            throw new BusinessException(
                    "Only approved accounts can reset passwords."
            );
        }

        PasswordResetOtp otpRecord = validateActiveOtp(email, rawOtp);

        // OTP becomes unusable after successful verification.
        otpRecord.setUsed(true);
        otpRepository.saveAndFlush(otpRecord);

        // Invalidate any previous reset tokens.
        tokenRepository.invalidateActiveTokensForEmail(email);

        // Generate a secure random token.
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        String resetToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        // Store only the SHA-256 hash.
        PasswordResetToken tokenEntity = new PasswordResetToken();

        tokenEntity.setEmail(email);
        tokenEntity.setTokenHash(hashToken(resetToken));
        tokenEntity.setExpiresAt(
                LocalDateTime.now().plusMinutes(RESET_TOKEN_EXPIRY_MINUTES)
        );
        tokenEntity.setUsed(false);

        tokenRepository.save(tokenEntity);

        // Return the original token only once to the frontend.
        return resetToken;
    }

    // STEP 3: Reset password using the single-use token

    @Transactional(noRollbackFor = BusinessException.class)
    public void resetPassword(String rawResetToken, String newPassword) {

        if (rawResetToken == null || rawResetToken.isBlank()) {
            throw new BusinessException("Reset token is required.");
        }

        if (newPassword == null || newPassword.isBlank()) {
            throw new BusinessException("New password is required.");
        }

        String tokenHash = hashToken(rawResetToken.trim());

        PasswordResetToken tokenRecord = tokenRepository
                .findByTokenHashAndUsedFalse(tokenHash)
                .orElseThrow(() -> new BusinessException(
                        "Invalid or already used reset token. Please verify your OTP again."
                ));

        // Check token expiration.
        if (tokenRecord.getExpiresAt().isBefore(LocalDateTime.now())) {

            tokenRecord.setUsed(true);
            tokenRepository.save(tokenRecord);

            throw new BusinessException(
                    "Reset token has expired. Please request a new OTP."
            );
        }

        String email = tokenRecord.getEmail();

        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Account associated with reset token was not found."
                ));

        if (user.getStatus() != RegistrationStatus.APPROVED) {
            throw new BusinessException(
                    "Only approved accounts can reset passwords."
            );
        }

        // Prevent using the current password again.
        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            throw new BusinessException(
                    "New password must be different from your current password."
            );
        }

        // Consume the token before updating the password.
        tokenRecord.setUsed(true);
        tokenRepository.saveAndFlush(tokenRecord);

        // Invalidate all other active reset tokens for this account.
        tokenRepository.invalidateActiveTokensForEmail(email);

        // Update the password using BCrypt.
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    // Validate OTP and track failed attempts.

    private PasswordResetOtp validateActiveOtp(
            String email,
            String rawOtp) {

        PasswordResetOtp otpRecord = otpRepository
                .findTopByEmailIgnoreCaseAndUsedFalseOrderByCreatedAtDesc(email)
                .orElseThrow(() -> new BusinessException(
                        "No active OTP found. Please request a new OTP."
                ));

        if (otpRecord.getExpiresAt().isBefore(LocalDateTime.now())) {

            otpRecord.setUsed(true);
            otpRepository.save(otpRecord);

            throw new BusinessException(
                    "OTP has expired. Please request a new OTP."
            );
        }

        if (otpRecord.getAttempts() >= MAX_OTP_ATTEMPTS) {

            otpRecord.setUsed(true);
            otpRepository.save(otpRecord);

            throw new BusinessException(
                    "Too many invalid OTP attempts. Please request a new OTP."
            );
        }

        String trimmedOtp = rawOtp != null ? rawOtp.trim() : "";

        if (!passwordEncoder.matches(
                trimmedOtp,
                otpRecord.getOtpHash())) {

            int nextAttempts = otpRecord.getAttempts() + 1;

            otpRecord.setAttempts(nextAttempts);

            if (nextAttempts >= MAX_OTP_ATTEMPTS) {
                otpRecord.setUsed(true);
            }

            otpRepository.save(otpRecord);

            throw new BusinessException(
                    "Invalid OTP code. Please check your email and try again."
            );
        }

        return otpRecord;
    }

    // SHA-256 hashing for reset tokens.

    private String hashToken(String token) {

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(
                    "SHA-256 algorithm is not available.",
                    ex
            );
        }
    }

    // Normalize email addresses.

    private String normalizeEmail(String email) {

        if (email == null || email.isBlank()) {
            throw new BusinessException("Email is required.");
        }

        return email.trim().toLowerCase();
    }
}
