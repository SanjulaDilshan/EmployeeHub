package com.employeehub.backend;

import com.employeehub.backend.dto.EmployeeResponse;
import com.employeehub.backend.enums.EmployeeStatus;
import com.employeehub.backend.repository.AttendanceRepository;
import com.employeehub.backend.repository.LeaveRequestRepository;
import com.employeehub.backend.repository.SalaryRecordRepository;
import com.employeehub.backend.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class BackendApplicationTests {

	@Autowired
	private EmployeeService employeeService;

	@Autowired
	private AttendanceRepository attendanceRepository;

	@Autowired
	private LeaveRequestRepository leaveRequestRepository;

	@Autowired
	private SalaryRecordRepository salaryRecordRepository;

	@Test
	void contextLoads() {
	}

	@Test
	void employeeStatusFiltersWorkWithBackfilledStatuses() {
		List<EmployeeResponse> all = employeeService.getAllEmployees(null, null, null, null, false, null);
		List<EmployeeResponse> active = employeeService.getAllEmployees(null, null, null, EmployeeStatus.ACTIVE, false, null);
		List<EmployeeResponse> inactive = employeeService.getAllEmployees(null, null, null, EmployeeStatus.INACTIVE, false, null);

		assertEquals(all.size(), active.size() + inactive.size());
		assertTrue(active.stream().allMatch(e -> e.getStatus() == EmployeeStatus.ACTIVE));
		assertTrue(inactive.stream().allMatch(e -> e.getStatus() == EmployeeStatus.INACTIVE));
	}

	@Test
	void moduleFilteredQueriesExecuteCleanlyWithNullParams() {
		assertNotNull(attendanceRepository.findFiltered(null, null, null, null));
		assertNotNull(leaveRequestRepository.findFiltered(null, null, null));
		assertNotNull(salaryRecordRepository.findFiltered(null, null, null, null, null));
	}
}
