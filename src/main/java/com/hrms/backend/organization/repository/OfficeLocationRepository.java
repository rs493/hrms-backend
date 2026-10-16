package com.hrms.backend.organization.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hrms.backend.organization.entity.OfficeLocation;

public interface OfficeLocationRepository extends JpaRepository<OfficeLocation, Integer> {

	boolean existsByLocationName(String locationName);

	boolean existsByLocationNameAndLocationIdNot(String locationName, Integer locationId);

	List<OfficeLocation> findAllByOrderByLocationNameAsc();
}
