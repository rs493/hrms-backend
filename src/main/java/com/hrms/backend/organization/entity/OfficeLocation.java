package com.hrms.backend.organization.entity;

import java.time.Instant;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "office_locations")
public class OfficeLocation {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "location_id")
	private Integer locationId;

	@Column(name = "location_name", nullable = false, unique = true, length = 100)
	private String locationName;

	@Column(name = "address", nullable = false, length = 255)
	private String address;

	@Column(name = "created_at", nullable = false, insertable = false, updatable = false)
	private Instant createdAt;

	@Column(name = "updated_at")
	private Instant updatedAt;

	public OfficeLocation() {
	}

	public OfficeLocation(String locationName, String address) {
		this.locationName = locationName;
		this.address = address;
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

	public Instant getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(Instant updatedAt) {
		this.updatedAt = updatedAt;
	}

	@Override
	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof OfficeLocation officeLocation)) {
			return false;
		}
		return locationId != null && locationId.equals(officeLocation.locationId);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(locationId);
	}

	@Override
	public String toString() {
		return "OfficeLocation{locationId=" + locationId + ", locationName='" + locationName + "'}";
	}
}
