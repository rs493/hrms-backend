package com.hrms.backend.organization.service;

import java.util.List;

import com.hrms.backend.organization.entity.OfficeLocation;

public interface OfficeLocationService {

	OfficeLocation createOfficeLocation(String locationName, String address);

	OfficeLocation getOfficeLocationById(Integer locationId);

	List<OfficeLocation> getAllOfficeLocations();

	OfficeLocation updateOfficeLocation(Integer locationId, String locationName, String address);

	void deleteOfficeLocation(Integer locationId);
}
