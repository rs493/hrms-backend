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
import com.hrms.backend.organization.entity.OfficeLocation;
import com.hrms.backend.organization.repository.OfficeLocationRepository;
import com.hrms.backend.organization.service.OfficeLocationService;

@Service
public class OfficeLocationServiceImpl implements OfficeLocationService {

	private static final int LOCATION_NAME_MAX_LENGTH = 100;

	private static final int ADDRESS_MAX_LENGTH = 255;

	private final OfficeLocationRepository officeLocationRepository;
	private final EmployeeRepository employeeRepository;

	public OfficeLocationServiceImpl(
			OfficeLocationRepository officeLocationRepository,
			EmployeeRepository employeeRepository) {
		this.officeLocationRepository = officeLocationRepository;
		this.employeeRepository = employeeRepository;
	}

	@Override
	@Transactional
	public OfficeLocation createOfficeLocation(String locationName, String address) {
		String normalizedName = normalizeLocationName(locationName);
		String normalizedAddress = normalizeAddress(address);
		if (officeLocationRepository.existsByLocationName(normalizedName)) {
			throw new ResourceConflictException("An office location with this name already exists.");
		}
		OfficeLocation location = new OfficeLocation(normalizedName, normalizedAddress);
		location.setUpdatedAt(Instant.now());
		return officeLocationRepository.save(location);
	}

	@Override
	@Transactional(readOnly = true)
	public OfficeLocation getOfficeLocationById(Integer locationId) {
		return requireOfficeLocation(locationId);
	}

	@Override
	@Transactional(readOnly = true)
	public List<OfficeLocation> getAllOfficeLocations() {
		return officeLocationRepository.findAllByOrderByLocationNameAsc();
	}

	@Override
	@Transactional
	public OfficeLocation updateOfficeLocation(Integer locationId, String locationName, String address) {
		OfficeLocation location = requireOfficeLocation(locationId);
		String normalizedName = normalizeLocationName(locationName);
		String normalizedAddress = normalizeAddress(address);
		if (officeLocationRepository.existsByLocationNameAndLocationIdNot(normalizedName, locationId)) {
			throw new ResourceConflictException("An office location with this name already exists.");
		}
		location.setLocationName(normalizedName);
		location.setAddress(normalizedAddress);
		location.setUpdatedAt(Instant.now());
		return officeLocationRepository.save(location);
	}

	@Override
	@Transactional
	public void deleteOfficeLocation(Integer locationId) {
		OfficeLocation location = requireOfficeLocation(locationId);
		if (employeeRepository.existsByLocationId(locationId)) {
			throw new ResourceConflictException(
					"Office location cannot be deleted because it is currently referenced by one or more employees.");
		}
		officeLocationRepository.delete(location);
	}

	private OfficeLocation requireOfficeLocation(Integer locationId) {
		if (locationId == null) {
			throw new InvalidRequestException("Location ID is required.");
		}
		return officeLocationRepository.findById(locationId)
				.orElseThrow(() -> new ResourceNotFoundException("Office location was not found."));
	}

	private String normalizeLocationName(String locationName) {
		if (!StringUtils.hasText(locationName)) {
			throw new InvalidRequestException("Location name is required.");
		}
		String normalized = locationName.trim();
		if (!StringUtils.hasText(normalized)) {
			throw new InvalidRequestException("Location name is required.");
		}
		if (normalized.length() > LOCATION_NAME_MAX_LENGTH) {
			throw new InvalidRequestException("Location name must be at most 100 characters.");
		}
		return normalized;
	}

	private String normalizeAddress(String address) {
		if (!StringUtils.hasText(address)) {
			throw new InvalidRequestException("Address is required.");
		}
		String normalized = address.trim();
		if (!StringUtils.hasText(normalized)) {
			throw new InvalidRequestException("Address is required.");
		}
		if (normalized.length() > ADDRESS_MAX_LENGTH) {
			throw new InvalidRequestException("Address must be at most 255 characters.");
		}
		return normalized;
	}
}
