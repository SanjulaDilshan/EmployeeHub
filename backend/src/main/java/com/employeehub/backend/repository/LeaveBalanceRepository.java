package com.employeehub.backend.repository;

import com.employeehub.backend.entity.LeaveBalance;
import com.employeehub.backend.enums.LeaveType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LeaveBalanceRepository extends JpaRepository<LeaveBalance, Long> {

    List<LeaveBalance> findByEmployeeIdAndYearOrderByLeaveTypeAsc(Long employeeId, Integer year);

    Optional<LeaveBalance> findByEmployeeIdAndYearAndLeaveType(Long employeeId, Integer year, LeaveType leaveType);

    List<LeaveBalance> findByYear(Integer year);

    boolean existsByEmployeeId(Long employeeId);
}
