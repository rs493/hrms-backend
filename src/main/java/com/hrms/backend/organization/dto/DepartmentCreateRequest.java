package com.hrms.backend.organization.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class DepartmentCreateRequest {

	@NotBlank(message = "Department name is required.")
	@Size(max = 100, message = "Department name must be at most 100 characters.")
	private String departmentName;

	public DepartmentCreateRequest() {
	}

	public DepartmentCreateRequest(String departmentName) {
		this.departmentName = departmentName;
	}

	public String getDepartmentName() {
		return departmentName;
	}

	public void setDepartmentName(String departmentName) {
		this.departmentName = departmentName;
	}
}
