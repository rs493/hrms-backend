package com.hrms.backend.organization.controller;

import static org.junit.jupiter.api.Assertions.assertThrows;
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
import com.hrms.backend.organization.dto.DesignationCreateRequest;
import com.hrms.backend.organization.dto.DesignationUpdateRequest;
import com.hrms.backend.organization.entity.Designation;
import com.hrms.backend.organization.service.DesignationService;

class DesignationControllerAuthorizationTest {

	private final DesignationService designationService = org.mockito.Mockito.mock(DesignationService.class);
	private final AuthorizationService authorizationService =
			org.mockito.Mockito.mock(AuthorizationService.class);

	private DesignationController designationController;

	@BeforeEach
	void setUp() {
		designationController = new DesignationController(designationService, authorizationService);
	}

	@Test
	void createDesignation_requiresCreatePermission() {
		doThrow(new AccessDeniedException("Required permission is missing: DESIGNATION_CREATE"))
				.when(authorizationService)
				.requirePermission("DESIGNATION_CREATE");

		assertThrows(
				AccessDeniedException.class,
				() -> designationController.createDesignation(new DesignationCreateRequest("Developer")));

		verify(designationService, never()).createDesignation(anyString());
	}

	@Test
	void getAllDesignations_requiresViewPermission() {
		doThrow(new AccessDeniedException("Required permission is missing: DESIGNATION_VIEW"))
				.when(authorizationService)
				.requirePermission("DESIGNATION_VIEW");

		assertThrows(AccessDeniedException.class, () -> designationController.getAllDesignations());
		verify(designationService, never()).getAllDesignations();
	}

	@Test
	void getDesignationById_allowsWhenAuthorized() {
		Designation designation = new Designation("Developer");
		designation.setDesignationId(1);
		when(designationService.getDesignationById(1)).thenReturn(designation);

		designationController.getDesignationById(1);

		verify(authorizationService).requirePermission("DESIGNATION_VIEW");
		verify(designationService).getDesignationById(1);
	}

	@Test
	void updateDesignation_requiresUpdatePermission() {
		doThrow(new AccessDeniedException("Required permission is missing: DESIGNATION_UPDATE"))
				.when(authorizationService)
				.requirePermission("DESIGNATION_UPDATE");

		assertThrows(
				AccessDeniedException.class,
				() -> designationController.updateDesignation(1, new DesignationUpdateRequest("Senior")));

		verify(designationService, never()).updateDesignation(anyInt(), anyString());
	}

	@Test
	void deleteDesignation_requiresDeletePermission() {
		doThrow(new AccessDeniedException("Required permission is missing: DESIGNATION_DELETE"))
				.when(authorizationService)
				.requirePermission("DESIGNATION_DELETE");

		assertThrows(AccessDeniedException.class, () -> designationController.deleteDesignation(1));
		verify(designationService, never()).deleteDesignation(anyInt());
	}

	@Test
	void listDesignations_allowsWhenAuthorized() {
		when(designationService.getAllDesignations()).thenReturn(List.of());

		designationController.getAllDesignations();

		verify(authorizationService).requirePermission("DESIGNATION_VIEW");
		verify(designationService).getAllDesignations();
	}
}
