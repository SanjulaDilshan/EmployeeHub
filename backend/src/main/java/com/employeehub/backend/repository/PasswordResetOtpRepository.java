
package com.employeehub.backend.repository;

import com.employeehub.backend.entity.PasswordResetOtp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface PasswordResetOtpRepository
        extends JpaRepository<PasswordResetOtp, Long> {

    Optional<PasswordResetOtp>
    findTopByEmailIgnoreCaseAndUsedFalseOrderByCreatedAtDesc(String email);

    @Modifying
    @Transactional
    @Query("""
        UPDATE PasswordResetOtp o
        SET o.used = true
        WHERE LOWER(o.email) = LOWER(:email)
        AND o.used = false
    """)
    void invalidateActiveOtpsForEmail(@Param("email") String email);
}
