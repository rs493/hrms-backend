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

import com.hrms.backend.common.exception.InvalidRequestException;
import com.hrms.backend.common.exception.ResourceConflictException;
import com.hrms.backend.common.exception.ResourceNotFoundException;
import com.hrms.backend.employee.repository.EmployeeRepository;
import com.hrms.backend.organization.entity.OfficeLocation;
import com.hrms.backend.organization.repository.OfficeLocationRepository;
import com.hrms.backend.organization.serviceImpl.OfficeLocationServiceImpl;

class OfficeLocationServiceTest {

	private final OfficeLocationRepository officeLocationRepository =
			org.mockito.Mockito.mock(OfficeLocationRepository.class);
	private final EmployeeRepository employeeRepository = org.mockito.Mockito.mock(EmployeeRepository.class);

	private OfficeLocationService officeLocationService;

	@BeforeEach
	void setUp() {
		officeLocationService = new OfficeLocationServiceImpl(officeLocationRepository, employeeRepository);
	}

	@Test
	void createOfficeLocation_trimsAndSaves() {
		when(officeLocationRepository.existsByLocationName("Bengaluru Office")).thenReturn(false);
		when(officeLocationRepository.save(any(OfficeLocation.class))).thenAnswer(invocation -> {
			OfficeLocation location = invocation.getArgument(0);
			location.setLocationId(1);
			return location;
		});

		OfficeLocation created = officeLocationService.createOfficeLocation(
				" Bengaluru Office ",
				" Electronic City, Bengaluru ");

		assertEquals(1, created.getLocationId());
		assertEquals("Bengaluru Office", created.getLocationName());
		assertEquals("Electronic City, Bengaluru", created.getAddress());
	}

	@Test
	void createOfficeLocation_rejectsBlankAddress() {
		assertThrows(
				InvalidRequestException.class,
				() -> officeLocationService.createOfficeLocation("Bengaluru Office", "  "));
		verify(officeLocationRepository, never()).save(any());
	}

	@Test
	void createOfficeLocation_rejectsAddressTooLong() {
		String tooLong = "a".repeat(256);
		assertThrows(
				InvalidRequestException.class,
				() -> officeLocationService.createOfficeLocation("Bengaluru Office", tooLong));
		verify(officeLocationRepository, never()).save(any());
	}

	@Test
	void createOfficeLocation_rejectsDuplicateName() {
		when(officeLocationRepository.existsByLocationName("Bengaluru Office")).thenReturn(true);

		assertThrows(
				ResourceConflictException.class,
				() -> officeLocationService.createOfficeLocation("Bengaluru Office", "Address"));
	}

	@Test
	void getOfficeLocationById_returnsLocation() {
		OfficeLocation location = location(1, "Bengaluru Office", "Electronic City");
		when(officeLocationRepository.findById(1)).thenReturn(Optional.of(location));

		assertEquals(location, officeLocationService.getOfficeLocationById(1));
	}

	@Test
	void getOfficeLocationById_missingThrows() {
		when(officeLocationRepository.findById(99)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> officeLocationService.getOfficeLocationById(99));
	}

	@Test
	void getAllOfficeLocations_returnsOrderedList() {
		List<OfficeLocation> locations = List.of(
				location(1, "Bengaluru Office", "Address 1"),
				location(2, "Chennai Office", "Address 2"));
		when(officeLocationRepository.findAllByOrderByLocationNameAsc()).thenReturn(locations);

		assertEquals(locations, officeLocationService.getAllOfficeLocations());
	}

	@Test
	void updateOfficeLocation_updatesFields() {
		OfficeLocation location = location(1, "Bengaluru Office", "Old address");
		when(officeLocationRepository.findById(1)).thenReturn(Optional.of(location));
		when(officeLocationRepository.existsByLocationNameAndLocationIdNot("Bengaluru Main Office", 1))
				.thenReturn(false);
		when(officeLocationRepository.save(any(OfficeLocation.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));

		OfficeLocation updated = officeLocationService.updateOfficeLocation(
				1,
				"Bengaluru Main Office",
				"Electronic City, Bengaluru");

		assertEquals("Bengaluru Main Office", updated.getLocationName());
		assertEquals("Electronic City, Bengaluru", updated.getAddress());
	}

	@Test
	void updateOfficeLocation_rejectsDuplicate() {
		OfficeLocation location = location(1, "Bengaluru Office", "Address");
		when(officeLocationRepository.findById(1)).thenReturn(Optional.of(location));
		when(officeLocationRepository.existsByLocationNameAndLocationIdNot("Chennai Office", 1)).thenReturn(true);

		assertThrows(
				ResourceConflictException.class,
				() -> officeLocationService.updateOfficeLocation(1, "Chennai Office", "Address"));
		verify(officeLocationRepository, never()).save(any());
	}

	@Test
	void deleteOfficeLocation_deletesUnused() {
		OfficeLocation location = location(1, "Bengaluru Office", "Address");
		when(officeLocationRepository.findById(1)).thenReturn(Optional.of(location));
		when(employeeRepository.existsByLocationId(1)).thenReturn(false);

		officeLocationService.deleteOfficeLocation(1);

		verify(officeLocationRepository).delete(location);
	}

	@Test
	void deleteOfficeLocation_rejectsReferenced() {
		OfficeLocation location = location(1, "Bengaluru Office", "Address");
		when(officeLocationRepository.findById(1)).thenReturn(Optional.of(location));
		when(employeeRepository.existsByLocationId(1)).thenReturn(true);

		assertThrows(ResourceConflictException.class, () -> officeLocationService.deleteOfficeLocation(1));
		verify(officeLocationRepository, never()).delete(any());
	}

	private static OfficeLocation location(Integer id, String name, String address) {
		OfficeLocation location = new OfficeLocation(name, address);
		location.setLocationId(id);
		return location;
	}
}
