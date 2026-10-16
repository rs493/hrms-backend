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
import com.hrms.backend.organization.dto.DepartmentCreateRequest;
import com.hrms.backend.organization.dto.DepartmentResponse;
import com.hrms.backend.organization.dto.DepartmentUpdateRequest;
import com.hrms.backend.organization.entity.Department;
import com.hrms.backend.organization.service.DepartmentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/departments")
public class DepartmentController {

	private static final String DEPARTMENT_CREATE = "DEPARTMENT_CREATE";
	private static final String DEPARTMENT_VIEW = "DEPARTMENT_VIEW";
	private static final String DEPARTMENT_UPDATE = "DEPARTMENT_UPDATE";
	private static final String DEPARTMENT_DELETE = "DEPARTMENT_DELETE";

	private final DepartmentService departmentService;
	private final AuthorizationService authorizationService;

	public DepartmentController(
			DepartmentService departmentService,
			AuthorizationService authorizationService) {
		this.departmentService = departmentService;
		this.authorizationService = authorizationService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public DepartmentResponse createDepartment(@Valid @RequestBody DepartmentCreateRequest request) {
		authorizationService.requirePermission(DEPARTMENT_CREATE);
		return toResponse(departmentService.createDepartment(request.getDepartmentName()));
	}

	@GetMapping
	public List<DepartmentResponse> getAllDepartments() {
		authorizationService.requirePermission(DEPARTMENT_VIEW);
		return departmentService.getAllDepartments().stream().map(this::toResponse).toList();
	}

	@GetMapping("/{departmentId}")
	public DepartmentResponse getDepartmentById(@PathVariable Integer departmentId) {
		authorizationService.requirePermission(DEPARTMENT_VIEW);
		return toResponse(departmentService.getDepartmentById(departmentId));
	}

	@PutMapping("/{departmentId}")
	public DepartmentResponse updateDepartment(
			@PathVariable Integer departmentId,
			@Valid @RequestBody DepartmentUpdateRequest request) {
		authorizationService.requirePermission(DEPARTMENT_UPDATE);
		return toResponse(departmentService.updateDepartment(departmentId, request.getDepartmentName()));
	}

	@DeleteMapping("/{departmentId}")
	public ResponseEntity<Void> deleteDepartment(@PathVariable Integer departmentId) {
		authorizationService.requirePermission(DEPARTMENT_DELETE);
		departmentService.deleteDepartment(departmentId);
		return ResponseEntity.noContent().build();
	}

	private DepartmentResponse toResponse(Department department) {
		return new DepartmentResponse(
				department.getDepartmentId(),
				department.getDepartmentName(),
				department.getCreatedAt(),
				department.getUpdatedAt());
	}
}
