package com.hrms.backend.organization.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hrms.backend.organization.entity.Department;

public interface DepartmentRepository extends JpaRepository<Department, Integer> {

	boolean existsByDepartmentName(String departmentName);

	boolean existsByDepartmentNameAndDepartmentIdNot(String departmentName, Integer departmentId);

	List<Department> findAllByOrderByDepartmentNameAsc();
}
