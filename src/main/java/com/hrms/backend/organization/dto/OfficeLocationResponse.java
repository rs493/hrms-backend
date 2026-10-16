package com.hrms.backend.organization.dto;

import java.time.Instant;

public class OfficeLocationResponse {

	private Integer locationId;
	private String locationName;
	private String address;
	private Instant createdAt;
	private Instant updatedAt;

	public OfficeLocationResponse() {
	}

	public OfficeLocationResponse(
			Integer locationId,
			String locationName,
			String address,
			Instant createdAt,
			Instant updatedAt) {
		this.locationId = locationId;
		this.locationName = locationName;
		this.address = address;
		this.createdAt = createdAt;
		this.updatedAt = updatedAt;
	}

	public Integer getLocationId() {
		return locationId;
	}

	public void setLocationId(Integer locationId) {
		this.locationId = locationId;
	}

	public String getLocationName() {
		return locationName;
	}

	public void setLocationName(String locationName) {
		this.locationName = locationName;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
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
