package com.hrms.backend.organization.controller;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

import com.hrms.backend.identity.service.AuthorizationService;
import com.hrms.backend.organization.dto.DepartmentCreateRequest;
import com.hrms.backend.organization.dto.DepartmentUpdateRequest;
import com.hrms.backend.organization.entity.Department;
import com.hrms.backend.organization.service.DepartmentService;

class DepartmentControllerAuthorizationTest {

	private final DepartmentService departmentService = org.mockito.Mockito.mock(DepartmentService.class);
	private final AuthorizationService authorizationService =
			org.mockito.Mockito.mock(AuthorizationService.class);

	private DepartmentController departmentController;

	@BeforeEach
	void setUp() {
		departmentController = new DepartmentController(departmentService, authorizationService);
	}

	@Test
	void createDepartment_requiresCreatePermission() {
		doThrow(new AccessDeniedException("Required permission is missing: DEPARTMENT_CREATE"))
				.when(authorizationService)
				.requirePermission("DEPARTMENT_CREATE");

		assertThrows(
				AccessDeniedException.class,
				() -> departmentController.createDepartment(new DepartmentCreateRequest("Engineering")));

		verify(departmentService, never()).createDepartment(anyString());
	}

	@Test
	void getAllDepartments_requiresViewPermission() {
		doThrow(new AccessDeniedException("Required permission is missing: DEPARTMENT_VIEW"))
				.when(authorizationService)
				.requirePermission("DEPARTMENT_VIEW");

		assertThrows(AccessDeniedException.class, () -> departmentController.getAllDepartments());
		verify(departmentService, never()).getAllDepartments();
	}

	@Test
	void getDepartmentById_allowsWhenAuthorized() {
		Department department = new Department("Engineering");
		department.setDepartmentId(1);
		when(departmentService.getDepartmentById(1)).thenReturn(department);

		departmentController.getDepartmentById(1);

		verify(authorizationService).requirePermission("DEPARTMENT_VIEW");
		verify(departmentService).getDepartmentById(1);
	}

	@Test
	void updateDepartment_requiresUpdatePermission() {
		doThrow(new AccessDeniedException("Required permission is missing: DEPARTMENT_UPDATE"))
				.when(authorizationService)
				.requirePermission("DEPARTMENT_UPDATE");

		assertThrows(
				AccessDeniedException.class,
				() -> departmentController.updateDepartment(1, new DepartmentUpdateRequest("Platform")));

		verify(departmentService, never()).updateDepartment(anyInt(), anyString());
	}

	@Test
	void deleteDepartment_requiresDeletePermission() {
		doThrow(new AccessDeniedException("Required permission is missing: DEPARTMENT_DELETE"))
				.when(authorizationService)
				.requirePermission("DEPARTMENT_DELETE");

		assertThrows(AccessDeniedException.class, () -> departmentController.deleteDepartment(1));
		verify(departmentService, never()).deleteDepartment(anyInt());
	}

	@Test
	void listDepartments_allowsWhenAuthorized() {
		when(departmentService.getAllDepartments()).thenReturn(List.of());

		departmentController.getAllDepartments();

		verify(authorizationService).requirePermission("DEPARTMENT_VIEW");
		verify(departmentService).getAllDepartments();
	}

	@Test
	void createDepartment_allowsWhenAuthorized() {
		Department department = new Department("Engineering");
		department.setDepartmentId(1);
		when(departmentService.createDepartment("Engineering")).thenReturn(department);

		departmentController.createDepartment(new DepartmentCreateRequest("Engineering"));

		verify(authorizationService).requirePermission("DEPARTMENT_CREATE");
		verify(departmentService).createDepartment("Engineering");
	}
}
