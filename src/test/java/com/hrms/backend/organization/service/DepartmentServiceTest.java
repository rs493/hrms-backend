package com.hrms.backend.organization.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.hrms.backend.common.exception.InvalidRequestException;
import com.hrms.backend.common.exception.ResourceConflictException;
import com.hrms.backend.common.exception.ResourceNotFoundException;
import com.hrms.backend.employee.repository.EmployeeRepository;
import com.hrms.backend.organization.entity.Department;
import com.hrms.backend.organization.repository.DepartmentRepository;
import com.hrms.backend.organization.serviceImpl.DepartmentServiceImpl;

class DepartmentServiceTest {

	private final DepartmentRepository departmentRepository = org.mockito.Mockito.mock(DepartmentRepository.class);
	private final EmployeeRepository employeeRepository = org.mockito.Mockito.mock(EmployeeRepository.class);

	private DepartmentService departmentService;

	@BeforeEach
	void setUp() {
		departmentService = new DepartmentServiceImpl(departmentRepository, employeeRepository);
	}

	@Test
	void createDepartment_trimsAndSaves() {
		when(departmentRepository.existsByDepartmentName("Engineering")).thenReturn(false);
		when(departmentRepository.save(any(Department.class))).thenAnswer(invocation -> {
			Department department = invocation.getArgument(0);
			department.setDepartmentId(1);
			return department;
		});

		Department created = departmentService.createDepartment(" Engineering ");

		assertEquals(1, created.getDepartmentId());
		assertEquals("Engineering", created.getDepartmentName());
		ArgumentCaptor<Department> captor = ArgumentCaptor.forClass(Department.class);
		verify(departmentRepository).save(captor.capture());
		assertEquals("Engineering", captor.getValue().getDepartmentName());
	}

	@Test
	void createDepartment_rejectsBlank() {
		assertThrows(InvalidRequestException.class, () -> departmentService.createDepartment("   "));
		verify(departmentRepository, never()).save(any());
	}

	@Test
	void createDepartment_rejectsTooLong() {
		String tooLong = "a".repeat(101);
		assertThrows(InvalidRequestException.class, () -> departmentService.createDepartment(tooLong));
		verify(departmentRepository, never()).save(any());
	}

	@Test
	void createDepartment_rejectsDuplicate() {
		when(departmentRepository.existsByDepartmentName("Engineering")).thenReturn(true);

		assertThrows(ResourceConflictException.class, () -> departmentService.createDepartment("Engineering"));
		verify(departmentRepository, never()).save(any());
	}

	@Test
	void getDepartmentById_returnsDepartment() {
		Department department = department(1, "Engineering");
		when(departmentRepository.findById(1)).thenReturn(Optional.of(department));

		assertEquals(department, departmentService.getDepartmentById(1));
	}

	@Test
	void getDepartmentById_missingThrows() {
		when(departmentRepository.findById(99)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> departmentService.getDepartmentById(99));
	}

	@Test
	void getAllDepartments_returnsOrderedList() {
		List<Department> departments = List.of(department(1, "Engineering"), department(2, "HR"));
		when(departmentRepository.findAllByOrderByDepartmentNameAsc()).thenReturn(departments);

		assertEquals(departments, departmentService.getAllDepartments());
	}

	@Test
	void updateDepartment_updatesName() {
		Department department = department(1, "Engineering");
		when(departmentRepository.findById(1)).thenReturn(Optional.of(department));
		when(departmentRepository.existsByDepartmentNameAndDepartmentIdNot("Platform", 1)).thenReturn(false);
		when(departmentRepository.save(any(Department.class))).thenAnswer(invocation -> invocation.getArgument(0));

		Department updated = departmentService.updateDepartment(1, " Platform ");

		assertEquals("Platform", updated.getDepartmentName());
		verify(departmentRepository).save(department);
	}

	@Test
	void updateDepartment_rejectsDuplicate() {
		Department department = department(1, "Engineering");
		when(departmentRepository.findById(1)).thenReturn(Optional.of(department));
		when(departmentRepository.existsByDepartmentNameAndDepartmentIdNot("HR", 1)).thenReturn(true);

		assertThrows(ResourceConflictException.class, () -> departmentService.updateDepartment(1, "HR"));
		verify(departmentRepository, never()).save(any());
	}

	@Test
	void deleteDepartment_deletesUnused() {
		Department department = department(1, "Engineering");
		when(departmentRepository.findById(1)).thenReturn(Optional.of(department));
		when(employeeRepository.existsByDepartmentId(1)).thenReturn(false);

		departmentService.deleteDepartment(1);

		verify(departmentRepository).delete(department);
	}

	@Test
	void deleteDepartment_rejectsReferenced() {
		Department department = department(1, "Engineering");
		when(departmentRepository.findById(1)).thenReturn(Optional.of(department));
		when(employeeRepository.existsByDepartmentId(1)).thenReturn(true);

		assertThrows(ResourceConflictException.class, () -> departmentService.deleteDepartment(1));
		verify(departmentRepository, never()).delete(any());
	}

	private static Department department(Integer id, String name) {
		Department department = new Department(name);
		department.setDepartmentId(id);
		return department;
	}
}
