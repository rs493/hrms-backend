package com.hrms.backend.organization.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.hrms.backend.identity.service.AuthorizationService;
import com.hrms.backend.organization.dto.OfficeLocationCreateRequest;
import com.hrms.backend.organization.dto.OfficeLocationResponse;
import com.hrms.backend.organization.dto.OfficeLocationUpdateRequest;
import com.hrms.backend.organization.entity.OfficeLocation;
import com.hrms.backend.organization.service.OfficeLocationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/office-locations")
public class OfficeLocationController {

	private static final String LOCATION_CREATE = "LOCATION_CREATE";
	private static final String LOCATION_VIEW = "LOCATION_VIEW";
	private static final String LOCATION_UPDATE = "LOCATION_UPDATE";
	private static final String LOCATION_DELETE = "LOCATION_DELETE";

	private final OfficeLocationService officeLocationService;
	private final AuthorizationService authorizationService;

	public OfficeLocationController(
			OfficeLocationService officeLocationService,
			AuthorizationService authorizationService) {
		this.officeLocationService = officeLocationService;
		this.authorizationService = authorizationService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public OfficeLocationResponse createOfficeLocation(
			@Valid @RequestBody OfficeLocationCreateRequest request) {
		authorizationService.requirePermission(LOCATION_CREATE);
		return toResponse(officeLocationService.createOfficeLocation(
				request.getLocationName(),
				request.getAddress()));
	}

	@GetMapping
	public List<OfficeLocationResponse> getAllOfficeLocations() {
		authorizationService.requirePermission(LOCATION_VIEW);
		return officeLocationService.getAllOfficeLocations().stream().map(this::toResponse).toList();
	}

	@GetMapping("/{locationId}")
	public OfficeLocationResponse getOfficeLocationById(@PathVariable Integer locationId) {
		authorizationService.requirePermission(LOCATION_VIEW);
		return toResponse(officeLocationService.getOfficeLocationById(locationId));
	}

	@PutMapping("/{locationId}")
	public OfficeLocationResponse updateOfficeLocation(
			@PathVariable Integer locationId,
			@Valid @RequestBody OfficeLocationUpdateRequest request) {
		authorizationService.requirePermission(LOCATION_UPDATE);
		return toResponse(officeLocationService.updateOfficeLocation(
				locationId,
				request.getLocationName(),
				request.getAddress()));
	}

	@DeleteMapping("/{locationId}")
	public ResponseEntity<Void> deleteOfficeLocation(@PathVariable Integer locationId) {
		authorizationService.requirePermission(LOCATION_DELETE);
		officeLocationService.deleteOfficeLocation(locationId);
		return ResponseEntity.noContent().build();
	}

	private OfficeLocationResponse toResponse(OfficeLocation location) {
		return new OfficeLocationResponse(
				location.getLocationId(),
				location.getLocationName(),
				location.getAddress(),
				location.getCreatedAt(),
				location.getUpdatedAt());
	}
}
