package com.hrms.backend.employee.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class EmployeeSelfUpdateRequest {

    @NotBlank(message = "Phone is required.")
    @Size(max = 20, message = "Phone must be at most 20 characters.")
    private String phone;

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}