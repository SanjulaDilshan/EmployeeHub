package com.employeehub.backend.repository;

import com.employeehub.backend.entity.LeaveRequest;
import com.employeehub.backend.enums.LeaveStatus;
import com.employeehub.backend.enums.LeaveType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {

    boolean existsByEmployeeId(Long employeeId);

    long countByStatus(LeaveStatus status);

    @Query("""
            SELECT l FROM LeaveRequest l
            JOIN FETCH l.employee e
            WHERE (:employeeId IS NULL OR e.id = :employeeId)
            AND (:status IS NULL OR l.status = :status)
            AND (:leaveType IS NULL OR l.leaveType = :leaveType)
            ORDER BY l.createdAt DESC, l.id DESC
            """)
    List<LeaveRequest> findFiltered(
            @Param("employeeId") Long employeeId,
            @Param("status") LeaveStatus status,
            @Param("leaveType") LeaveType leaveType);

    @Query("""
            SELECT COUNT(l) > 0 FROM LeaveRequest l
            WHERE l.employee.id = :employeeId
            AND l.status IN ('PENDING', 'APPROVED')
            AND l.startDate <= :endDate
            AND l.endDate >= :startDate
            """)
    boolean hasOverlappingRequest(
            @Param("employeeId") Long employeeId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("""
            SELECT COUNT(DISTINCT l.employee.id) FROM LeaveRequest l
            WHERE l.status = 'APPROVED'
            AND l.startDate <= :date
            AND l.endDate >= :date
            """)
    long countEmployeesOnLeave(@Param("date") LocalDate date);
}
