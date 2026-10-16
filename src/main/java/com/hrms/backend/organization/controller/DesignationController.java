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
import com.hrms.backend.organization.dto.DesignationCreateRequest;
import com.hrms.backend.organization.dto.DesignationResponse;
import com.hrms.backend.organization.dto.DesignationUpdateRequest;
import com.hrms.backend.organization.entity.Designation;
import com.hrms.backend.organization.service.DesignationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/designations")
public class DesignationController {

	private static final String DESIGNATION_CREATE = "DESIGNATION_CREATE";
	private static final String DESIGNATION_VIEW = "DESIGNATION_VIEW";
	private static final String DESIGNATION_UPDATE = "DESIGNATION_UPDATE";
	private static final String DESIGNATION_DELETE = "DESIGNATION_DELETE";

	private final DesignationService designationService;
	private final AuthorizationService authorizationService;

	public DesignationController(
			DesignationService designationService,
			AuthorizationService authorizationService) {
		this.designationService = designationService;
		this.authorizationService = authorizationService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public DesignationResponse createDesignation(@Valid @RequestBody DesignationCreateRequest request) {
		authorizationService.requirePermission(DESIGNATION_CREATE);
		return toResponse(designationService.createDesignation(request.getDesignationName()));
	}

	@GetMapping
	public List<DesignationResponse> getAllDesignations() {
		authorizationService.requirePermission(DESIGNATION_VIEW);
		return designationService.getAllDesignations().stream().map(this::toResponse).toList();
	}

	@GetMapping("/{designationId}")
	public DesignationResponse getDesignationById(@PathVariable Integer designationId) {
		authorizationService.requirePermission(DESIGNATION_VIEW);
		return toResponse(designationService.getDesignationById(designationId));
	}

	@PutMapping("/{designationId}")
	public DesignationResponse updateDesignation(
			@PathVariable Integer designationId,
			@Valid @RequestBody DesignationUpdateRequest request) {
		authorizationService.requirePermission(DESIGNATION_UPDATE);
		return toResponse(designationService.updateDesignation(designationId, request.getDesignationName()));
	}

	@DeleteMapping("/{designationId}")
	public ResponseEntity<Void> deleteDesignation(@PathVariable Integer designationId) {
		authorizationService.requirePermission(DESIGNATION_DELETE);
		designationService.deleteDesignation(designationId);
		return ResponseEntity.noContent().build();
	}

	private DesignationResponse toResponse(Designation designation) {
		return new DesignationResponse(
				designation.getDesignationId(),
				designation.getDesignationName(),
				designation.getCreatedAt(),
				designation.getUpdatedAt());
	}
}
