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
import com.hrms.backend.organization.entity.Designation;
import com.hrms.backend.organization.repository.DesignationRepository;
import com.hrms.backend.organization.serviceImpl.DesignationServiceImpl;

class DesignationServiceTest {

	private final DesignationRepository designationRepository =
			org.mockito.Mockito.mock(DesignationRepository.class);
	private final EmployeeRepository employeeRepository = org.mockito.Mockito.mock(EmployeeRepository.class);

	private DesignationService designationService;

	@BeforeEach
	void setUp() {
		designationService = new DesignationServiceImpl(designationRepository, employeeRepository);
	}

	@Test
	void createDesignation_trimsAndSaves() {
		when(designationRepository.existsByDesignationName("Software Developer")).thenReturn(false);
		when(designationRepository.save(any(Designation.class))).thenAnswer(invocation -> {
			Designation designation = invocation.getArgument(0);
			designation.setDesignationId(1);
			return designation;
		});

		Designation created = designationService.createDesignation(" Software Developer ");

		assertEquals(1, created.getDesignationId());
		assertEquals("Software Developer", created.getDesignationName());
	}

	@Test
	void createDesignation_rejectsBlank() {
		assertThrows(InvalidRequestException.class, () -> designationService.createDesignation(" "));
		verify(designationRepository, never()).save(any());
	}

	@Test
	void createDesignation_rejectsDuplicate() {
		when(designationRepository.existsByDesignationName("Software Developer")).thenReturn(true);

		assertThrows(
				ResourceConflictException.class,
				() -> designationService.createDesignation("Software Developer"));
	}

	@Test
	void getDesignationById_returnsDesignation() {
		Designation designation = designation(1, "Software Developer");
		when(designationRepository.findById(1)).thenReturn(Optional.of(designation));

		assertEquals(designation, designationService.getDesignationById(1));
	}

	@Test
	void getDesignationById_missingThrows() {
		when(designationRepository.findById(99)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> designationService.getDesignationById(99));
	}

	@Test
	void getAllDesignations_returnsOrderedList() {
		List<Designation> designations = List.of(designation(1, "HR"), designation(2, "Software Developer"));
		when(designationRepository.findAllByOrderByDesignationNameAsc()).thenReturn(designations);

		assertEquals(designations, designationService.getAllDesignations());
	}

	@Test
	void updateDesignation_updatesName() {
		Designation designation = designation(1, "Software Developer");
		when(designationRepository.findById(1)).thenReturn(Optional.of(designation));
		when(designationRepository.existsByDesignationNameAndDesignationIdNot("Senior Software Developer", 1))
				.thenReturn(false);
		when(designationRepository.save(any(Designation.class))).thenAnswer(invocation -> invocation.getArgument(0));

		Designation updated = designationService.updateDesignation(1, "Senior Software Developer");

		assertEquals("Senior Software Developer", updated.getDesignationName());
	}

	@Test
	void updateDesignation_rejectsDuplicate() {
		Designation designation = designation(1, "Software Developer");
		when(designationRepository.findById(1)).thenReturn(Optional.of(designation));
		when(designationRepository.existsByDesignationNameAndDesignationIdNot("HR", 1)).thenReturn(true);

		assertThrows(ResourceConflictException.class, () -> designationService.updateDesignation(1, "HR"));
		verify(designationRepository, never()).save(any());
	}

	@Test
	void deleteDesignation_deletesUnused() {
		Designation designation = designation(1, "Software Developer");
		when(designationRepository.findById(1)).thenReturn(Optional.of(designation));
		when(employeeRepository.existsByDesignationId(1)).thenReturn(false);

		designationService.deleteDesignation(1);

		verify(designationRepository).delete(designation);
	}

	@Test
	void deleteDesignation_rejectsReferenced() {
		Designation designation = designation(1, "Software Developer");
		when(designationRepository.findById(1)).thenReturn(Optional.of(designation));
		when(employeeRepository.existsByDesignationId(1)).thenReturn(true);

		assertThrows(ResourceConflictException.class, () -> designationService.deleteDesignation(1));
		verify(designationRepository, never()).delete(any());
	}

	private static Designation designation(Integer id, String name) {
		Designation designation = new Designation(name);
		designation.setDesignationId(id);
		return designation;
	}
}
