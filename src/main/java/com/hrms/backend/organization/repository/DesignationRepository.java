package com.hrms.backend.organization.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hrms.backend.organization.entity.Designation;

public interface DesignationRepository extends JpaRepository<Designation, Integer> {

	boolean existsByDesignationName(String designationName);

	boolean existsByDesignationNameAndDesignationIdNot(String designationName, Integer designationId);

	List<Designation> findAllByOrderByDesignationNameAsc();
}
