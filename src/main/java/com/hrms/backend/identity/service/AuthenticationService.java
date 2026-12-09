package com.hrms.backend.identity.service;

import com.hrms.backend.identity.dto.AuthenticatedUserResponse;
import com.hrms.backend.identity.dto.AuthenticationResult;
import com.hrms.backend.identity.dto.LoginRequest;

public interface AuthenticationService {

	AuthenticationResult login(LoginRequest request);

	AuthenticatedUserResponse getCurrentUser();

	void logout(String accessToken);

	AuthenticatedUserResponse loadActiveUserAccess(Integer userId);
}
