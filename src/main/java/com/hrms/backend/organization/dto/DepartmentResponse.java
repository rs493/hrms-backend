package com.hrms.backend.organization.dto;

import java.time.Instant;

public class DepartmentResponse {

	private Integer departmentId;
	private String departmentName;
	private Instant createdAt;
	private Instant updatedAt;

	public DepartmentResponse() {
	}

	public DepartmentResponse(
			Integer departmentId,
			String departmentName,
			Instant createdAt,
			Instant updatedAt) {
		this.departmentId = departmentId;
		this.departmentName = departmentName;
		this.createdAt = createdAt;
		this.updatedAt = updatedAt;
	}

	public Integer getDepartmentId() {
		return departmentId;
	}

	public void setDepartmentId(Integer departmentId) {
		this.departmentId = departmentId;
	}

	public String getDepartmentName() {
		return departmentName;
	}

	public void setDepartmentName(String departmentName) {
		this.departmentName = departmentName;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Instant createdAt) {
		this.createdAt = createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(Instant updatedAt) {
		this.updatedAt = updatedAt;
	}
}
