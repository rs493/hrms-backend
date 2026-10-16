package com.hrms.backend.organization.serviceImpl;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.hrms.backend.common.exception.InvalidRequestException;
import com.hrms.backend.common.exception.ResourceConflictException;
import com.hrms.backend.common.exception.ResourceNotFoundException;
import com.hrms.backend.employee.repository.EmployeeRepository;
import com.hrms.backend.organization.entity.Department;
import com.hrms.backend.organization.repository.DepartmentRepository;
import com.hrms.backend.organization.service.DepartmentService;

@Service
public class DepartmentServiceImpl implements DepartmentService {

	private static final int DEPARTMENT_NAME_MAX_LENGTH = 100;

	private final DepartmentRepository departmentRepository;
	private final EmployeeRepository employeeRepository;

	public DepartmentServiceImpl(
			DepartmentRepository departmentRepository,
			EmployeeRepository employeeRepository) {
		this.departmentRepository = departmentRepository;
		this.employeeRepository = employeeRepository;
	}

	@Override
	@Transactional
	public Department createDepartment(String departmentName) {
		String normalizedName = normalizeDepartmentName(departmentName);
		if (departmentRepository.existsByDepartmentName(normalizedName)) {
			throw new ResourceConflictException("A department with this name already exists.");
		}
		Department department = new Department(normalizedName);
		department.setUpdatedAt(Instant.now());
		return departmentRepository.save(department);
	}

	@Override
	@Transactional(readOnly = true)
	public Department getDepartmentById(Integer departmentId) {
		return requireDepartment(departmentId);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Department> getAllDepartments() {
		return departmentRepository.findAllByOrderByDepartmentNameAsc();
	}

	@Override
	@Transactional
	public Department updateDepartment(Integer departmentId, String departmentName) {
		Department department = requireDepartment(departmentId);
		String normalizedName = normalizeDepartmentName(departmentName);
		if (departmentRepository.existsByDepartmentNameAndDepartmentIdNot(normalizedName, departmentId)) {
			throw new ResourceConflictException("A department with this name already exists.");
		}
		department.setDepartmentName(normalizedName);
		department.setUpdatedAt(Instant.now());
		return departmentRepository.save(department);
	}

	@Override
	@Transactional
	public void deleteDepartment(Integer departmentId) {
		Department department = requireDepartment(departmentId);
		if (employeeRepository.existsByDepartmentId(departmentId)) {
			throw new ResourceConflictException(
					"Department cannot be deleted because it is currently referenced by one or more employees.");
		}
		departmentRepository.delete(department);
	}

	private Department requireDepartment(Integer departmentId) {
		if (departmentId == null) {
			throw new InvalidRequestException("Department ID is required.");
		}
		return departmentRepository.findById(departmentId)
				.orElseThrow(() -> new ResourceNotFoundException("Department was not found."));
	}

	private String normalizeDepartmentName(String departmentName) {
		if (!StringUtils.hasText(departmentName)) {
			throw new InvalidRequestException("Department name is required.");
		}
		String normalized = departmentName.trim();
		if (!StringUtils.hasText(normalized)) {
			throw new InvalidRequestException("Department name is required.");
		}
		if (normalized.length() > DEPARTMENT_NAME_MAX_LENGTH) {
			throw new InvalidRequestException("Department name must be at most 100 characters.");
		}
		return normalized;
	}
}
