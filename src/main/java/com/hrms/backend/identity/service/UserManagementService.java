package com.hrms.backend.identity.service;

import java.util.Optional;

import com.hrms.backend.employee.entity.Employee;
import com.hrms.backend.identity.entity.User;

public interface UserManagementService {

	User createAccount(String email, String rawPassword, Employee employee);

	User createInvitedAccount(String email, Employee employee);

	User getUserById(Integer userId);

	User getUserByEmail(String email);

	Optional<User> findUserByEmail(String email);

	boolean existsByEmail(String email);

	void changePassword(Integer userId, String newPassword);

	void activateUser(Integer userId);

	void deactivateUser(Integer userId);

	void markUserInvited(Integer userId);

	void lockUser(Integer userId);

	Optional<User> findUserByEmployeeId(Integer employeeId);
}
