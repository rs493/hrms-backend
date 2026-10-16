package com.hrms.backend.organization.serviceImpl;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.hrms.backend.common.exception.InvalidRequestException;
import com.hrms.backend.common.exception.ResourceConflictException;
import com.hrms.backend.common.exception.ResourceNotFoundException;
import com.hrms.backend.employee.repository.EmployeeRepository;
import com.hrms.backend.organization.entity.Designation;
import com.hrms.backend.organization.repository.DesignationRepository;
import com.hrms.backend.organization.service.DesignationService;

@Service
public class DesignationServiceImpl implements DesignationService {

	private static final int DESIGNATION_NAME_MAX_LENGTH = 100;

	private final DesignationRepository designationRepository;
	private final EmployeeRepository employeeRepository;

	public DesignationServiceImpl(
			DesignationRepository designationRepository,
			EmployeeRepository employeeRepository) {
		this.designationRepository = designationRepository;
		this.employeeRepository = employeeRepository;
	}

	@Override
	@Transactional
	public Designation createDesignation(String designationName) {
		String normalizedName = normalizeDesignationName(designationName);
		if (designationRepository.existsByDesignationName(normalizedName)) {
			throw new ResourceConflictException("A designation with this name already exists.");
		}
		Designation designation = new Designation(normalizedName);
		designation.setUpdatedAt(Instant.now());
		return designationRepository.save(designation);
	}

	@Override
	@Transactional(readOnly = true)
	public Designation getDesignationById(Integer designationId) {
		return requireDesignation(designationId);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Designation> getAllDesignations() {
		return designationRepository.findAllByOrderByDesignationNameAsc();
	}

	@Override
	@Transactional
	public Designation updateDesignation(Integer designationId, String designationName) {
		Designation designation = requireDesignation(designationId);
		String normalizedName = normalizeDesignationName(designationName);
		if (designationRepository.existsByDesignationNameAndDesignationIdNot(normalizedName, designationId)) {
			throw new ResourceConflictException("A designation with this name already exists.");
		}
		designation.setDesignationName(normalizedName);
		designation.setUpdatedAt(Instant.now());
		return designationRepository.save(designation);
	}

	@Override
	@Transactional
	public void deleteDesignation(Integer designationId) {
		Designation designation = requireDesignation(designationId);
		if (employeeRepository.existsByDesignationId(designationId)) {
			throw new ResourceConflictException(
					"Designation cannot be deleted because it is currently referenced by one or more employees.");
		}
		designationRepository.delete(designation);
	}

	private Designation requireDesignation(Integer designationId) {
		if (designationId == null) {
			throw new InvalidRequestException("Designation ID is required.");
		}
		return designationRepository.findById(designationId)
				.orElseThrow(() -> new ResourceNotFoundException("Designation was not found."));
	}

	private String normalizeDesignationName(String designationName) {
		if (!StringUtils.hasText(designationName)) {
			throw new InvalidRequestException("Designation name is required.");
		}
		String normalized = designationName.trim();
		if (!StringUtils.hasText(normalized)) {
			throw new InvalidRequestException("Designation name is required.");
		}
		if (normalized.length() > DESIGNATION_NAME_MAX_LENGTH) {
			throw new InvalidRequestException("Designation name must be at most 100 characters.");
		}
		return normalized;
	}
}
