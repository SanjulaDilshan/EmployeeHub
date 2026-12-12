package com.employeehub.backend.repository;

import com.employeehub.backend.entity.Attendance;
import com.employeehub.backend.enums.AttendanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    Optional<Attendance> findByEmployeeIdAndAttendanceDate(Long employeeId, LocalDate attendanceDate);

    boolean existsByEmployeeId(Long employeeId);

    List<Attendance> findByAttendanceDate(LocalDate attendanceDate);

    @Query("""
            SELECT a FROM Attendance a
            JOIN FETCH a.employee e
            WHERE (:employeeId IS NULL OR e.id = :employeeId)
            AND (:startDate IS NULL OR a.attendanceDate >= :startDate)
            AND (:endDate IS NULL OR a.attendanceDate <= :endDate)
            AND (:status IS NULL OR a.status = :status)
            ORDER BY a.attendanceDate DESC, a.id DESC
            """)
    List<Attendance> findFiltered(
            @Param("employeeId") Long employeeId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("status") AttendanceStatus status);
}
