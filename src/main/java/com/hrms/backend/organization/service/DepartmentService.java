package com.hrms.backend.organization.service;

import java.util.List;

import com.hrms.backend.organization.entity.Department;

public interface DepartmentService {

	Department createDepartment(String departmentName);

	Department getDepartmentById(Integer departmentId);

	List<Department> getAllDepartments();

	Department updateDepartment(Integer departmentId, String departmentName);

	void deleteDepartment(Integer departmentId);
}
