package com.employeehub.backend.repository;

import com.employeehub.backend.entity.SalaryRecord;
import com.employeehub.backend.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SalaryRecordRepository extends JpaRepository<SalaryRecord, Long> {

    boolean existsByEmployeeId(Long employeeId);

    Optional<SalaryRecord> findByEmployeeIdAndPayMonthAndPayYear(Long employeeId, Integer payMonth, Integer payYear);

    @Query("""
            SELECT s FROM SalaryRecord s
            JOIN FETCH s.employee e
            LEFT JOIN FETCH e.departmentEntity d
            WHERE (:employeeId IS NULL OR e.id = :employeeId)
            AND (:payMonth IS NULL OR s.payMonth = :payMonth)
            AND (:payYear IS NULL OR s.payYear = :payYear)
            AND (:departmentId IS NULL OR d.id = :departmentId)
            AND (:paymentStatus IS NULL OR s.paymentStatus = :paymentStatus)
            ORDER BY s.payYear DESC, s.payMonth DESC, e.firstName ASC
            """)
    List<SalaryRecord> findFiltered(
            @Param("employeeId") Long employeeId,
            @Param("payMonth") Integer payMonth,
            @Param("payYear") Integer payYear,
            @Param("departmentId") Long departmentId,
            @Param("paymentStatus") PaymentStatus paymentStatus);
}
