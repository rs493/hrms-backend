package com.hrms.backend.organization.service;

import java.util.List;

import com.hrms.backend.organization.entity.Designation;

public interface DesignationService {

	Designation createDesignation(String designationName);

	Designation getDesignationById(Integer designationId);

	List<Designation> getAllDesignations();

	Designation updateDesignation(Integer designationId, String designationName);

	void deleteDesignation(Integer designationId);
}
