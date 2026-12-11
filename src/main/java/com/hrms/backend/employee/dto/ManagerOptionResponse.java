package com.hrms.backend.employee.dto;

public record ManagerOptionResponse(
        Integer employeeId,
        String employeeCode,
        String firstName,
        String lastName
) {
}