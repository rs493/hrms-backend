package com.hrms.backend.organization.dto;

import java.time.Instant;

public class DesignationResponse {

	private Integer designationId;
	private String designationName;
	private Instant createdAt;
	private Instant updatedAt;

	public DesignationResponse() {
	}

	public DesignationResponse(
			Integer designationId,
			String designationName,
			Instant createdAt,
			Instant updatedAt) {
		this.designationId = designationId;
		this.designationName = designationName;
		this.createdAt = createdAt;
		this.updatedAt = updatedAt;
	}

	public Integer getDesignationId() {
		return designationId;
	}

	public void setDesignationId(Integer designationId) {
		this.designationId = designationId;
	}

	public String getDesignationName() {
		return designationName;
	}

	public void setDesignationName(String designationName) {
		this.designationName = designationName;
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
