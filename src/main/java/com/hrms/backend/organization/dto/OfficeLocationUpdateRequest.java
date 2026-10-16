package com.hrms.backend.organization.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class OfficeLocationUpdateRequest {

	@NotBlank(message = "Location name is required.")
	@Size(max = 100, message = "Location name must be at most 100 characters.")
	private String locationName;

	@NotBlank(message = "Address is required.")
	@Size(max = 255, message = "Address must be at most 255 characters.")
	private String address;

	public OfficeLocationUpdateRequest() {
	}

	public OfficeLocationUpdateRequest(String locationName, String address) {
		this.locationName = locationName;
		this.address = address;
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
}
