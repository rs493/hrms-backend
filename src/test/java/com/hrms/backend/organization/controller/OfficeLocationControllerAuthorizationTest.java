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
import com.hrms.backend.organization.dto.OfficeLocationCreateRequest;
import com.hrms.backend.organization.dto.OfficeLocationUpdateRequest;
import com.hrms.backend.organization.entity.OfficeLocation;
import com.hrms.backend.organization.service.OfficeLocationService;

class OfficeLocationControllerAuthorizationTest {

	private final OfficeLocationService officeLocationService =
			org.mockito.Mockito.mock(OfficeLocationService.class);
	private final AuthorizationService authorizationService =
			org.mockito.Mockito.mock(AuthorizationService.class);

	private OfficeLocationController officeLocationController;

	@BeforeEach
	void setUp() {
		officeLocationController = new OfficeLocationController(officeLocationService, authorizationService);
	}

	@Test
	void createOfficeLocation_requiresCreatePermission() {
		doThrow(new AccessDeniedException("Required permission is missing: LOCATION_CREATE"))
				.when(authorizationService)
				.requirePermission("LOCATION_CREATE");

		assertThrows(
				AccessDeniedException.class,
				() -> officeLocationController.createOfficeLocation(
						new OfficeLocationCreateRequest("Bengaluru", "Address")));

		verify(officeLocationService, never()).createOfficeLocation(anyString(), anyString());
	}

	@Test
	void getAllOfficeLocations_requiresViewPermission() {
		doThrow(new AccessDeniedException("Required permission is missing: LOCATION_VIEW"))
				.when(authorizationService)
				.requirePermission("LOCATION_VIEW");

		assertThrows(AccessDeniedException.class, () -> officeLocationController.getAllOfficeLocations());
		verify(officeLocationService, never()).getAllOfficeLocations();
	}

	@Test
	void getOfficeLocationById_allowsWhenAuthorized() {
		OfficeLocation location = new OfficeLocation("Bengaluru", "Address");
		location.setLocationId(1);
		when(officeLocationService.getOfficeLocationById(1)).thenReturn(location);

		officeLocationController.getOfficeLocationById(1);

		verify(authorizationService).requirePermission("LOCATION_VIEW");
		verify(officeLocationService).getOfficeLocationById(1);
	}

	@Test
	void updateOfficeLocation_requiresUpdatePermission() {
		doThrow(new AccessDeniedException("Required permission is missing: LOCATION_UPDATE"))
				.when(authorizationService)
				.requirePermission("LOCATION_UPDATE");

		assertThrows(
				AccessDeniedException.class,
				() -> officeLocationController.updateOfficeLocation(
						1,
						new OfficeLocationUpdateRequest("Bengaluru Main", "Address")));

		verify(officeLocationService, never()).updateOfficeLocation(anyInt(), anyString(), anyString());
	}

	@Test
	void deleteOfficeLocation_requiresDeletePermission() {
		doThrow(new AccessDeniedException("Required permission is missing: LOCATION_DELETE"))
				.when(authorizationService)
				.requirePermission("LOCATION_DELETE");

		assertThrows(AccessDeniedException.class, () -> officeLocationController.deleteOfficeLocation(1));
		verify(officeLocationService, never()).deleteOfficeLocation(anyInt());
	}

	@Test
	void listOfficeLocations_allowsWhenAuthorized() {
		when(officeLocationService.getAllOfficeLocations()).thenReturn(List.of());

		officeLocationController.getAllOfficeLocations();

		verify(authorizationService).requirePermission("LOCATION_VIEW");
		verify(officeLocationService).getAllOfficeLocations();
	}
}
