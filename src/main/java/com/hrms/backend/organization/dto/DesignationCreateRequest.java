package com.hrms.backend.organization.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class DesignationCreateRequest {

	@NotBlank(message = "Designation name is required.")
	@Size(max = 100, message = "Designation name must be at most 100 characters.")
	private String designationName;

	public DesignationCreateRequest() {
	}

	public DesignationCreateRequest(String designationName) {
		this.designationName = designationName;
	}

	public String getDesignationName() {
		return designationName;
	}

	public void setDesignationName(String designationName) {
		this.designationName = designationName;
	}
}
