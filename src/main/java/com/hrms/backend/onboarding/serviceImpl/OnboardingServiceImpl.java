package com.hrms.backend.onboarding.serviceImpl;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.hrms.backend.identity.entity.Role;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.StringUtils;

import com.hrms.backend.common.exception.InvalidRequestException;
import com.hrms.backend.common.exception.MailDeliveryException;
import com.hrms.backend.common.exception.ResourceConflictException;
import com.hrms.backend.employee.entity.Employee;
import com.hrms.backend.employee.enums.EmployeeStatus;
import com.hrms.backend.employee.service.EmployeeManagementService;
import com.hrms.backend.identity.entity.User;
import com.hrms.backend.identity.enums.RoleName;
import com.hrms.backend.identity.enums.UserStatus;
import com.hrms.backend.identity.service.AuthorizationService;
import com.hrms.backend.identity.service.RoleService;
import com.hrms.backend.identity.service.UserManagementService;
import com.hrms.backend.onboarding.config.OnboardingProperties;
import com.hrms.backend.onboarding.dto.ActivationRequest;
import com.hrms.backend.onboarding.dto.ActivationResponse;
import com.hrms.backend.onboarding.dto.OnboardingRequest;
import com.hrms.backend.onboarding.dto.OnboardingResponse;
import com.hrms.backend.onboarding.entity.UserActivationToken;
import com.hrms.backend.onboarding.repository.UserActivationTokenRepository;
import com.hrms.backend.onboarding.service.OnboardingMailService;
import com.hrms.backend.onboarding.service.OnboardingService;

@Service
public class OnboardingServiceImpl implements OnboardingService {

	private static final Logger log = LoggerFactory.getLogger(OnboardingServiceImpl.class);

	private static final int ACTIVATION_TOKEN_BYTES = 32;

	private static final String INVALID_ACTIVATION_TOKEN_MESSAGE =
			"Activation token is invalid or has expired.";

	private static final String MAIL_FAILED_MESSAGE =
			"Invite created but email failed; invite was cancelled. Retry onboarding.";

	private static final String RESEND_MAIL_FAILED_MESSAGE =
			"Invite email failed; invite was cancelled. Retry onboarding after fixing mail.";

	private final EmployeeManagementService employeeManagementService;
	private final UserManagementService userManagementService;
	private final RoleService roleService;
	private final AuthorizationService authorizationService;
	private final OnboardingMailService onboardingMailService;
	private final OnboardingProperties onboardingProperties;
	private final UserActivationTokenRepository userActivationTokenRepository;
	private final TransactionTemplate transactionTemplate;
	private final SecureRandom secureRandom = new SecureRandom();

	public OnboardingServiceImpl(
			EmployeeManagementService employeeManagementService,
			UserManagementService userManagementService,
			RoleService roleService,
			AuthorizationService authorizationService,
			OnboardingMailService onboardingMailService,
			OnboardingProperties onboardingProperties,
			UserActivationTokenRepository userActivationTokenRepository,
			PlatformTransactionManager transactionManager) {
		this.employeeManagementService = employeeManagementService;
		this.userManagementService = userManagementService;
		this.roleService = roleService;
		this.authorizationService = authorizationService;
		this.onboardingMailService = onboardingMailService;
		this.onboardingProperties = onboardingProperties;
		this.userActivationTokenRepository = userActivationTokenRepository;
		this.transactionTemplate = new TransactionTemplate(transactionManager);
	}

	@Override
	public OnboardingResponse onboard(OnboardingRequest request) {
		CreatedInvite created = transactionTemplate.execute(status -> createInvite(request));
		if (created == null) {
			throw new IllegalStateException("Invite creation returned no result.");
		}
		sendInviteEmailOrCompensate(created, MAIL_FAILED_MESSAGE);
		return toResponse(created);
	}

	@Override
	public OnboardingResponse resendInvite(Integer userId) {
		if (userId == null) {
			throw new InvalidRequestException("User id is required.");
		}
		CreatedInvite created = transactionTemplate.execute(status -> rotateInviteToken(userId));
		if (created == null) {
			throw new IllegalStateException("Invite resend returned no result.");
		}
		sendInviteEmailOrCompensate(created, RESEND_MAIL_FAILED_MESSAGE);
		return toResponse(created);
	}

	@Override
	@Transactional
	public ActivationResponse activate(ActivationRequest request) {
		if (request == null) {
			throw new InvalidRequestException("Activation request is required.");
		}
		if (!StringUtils.hasText(request.getToken())) {
			throw new InvalidRequestException(INVALID_ACTIVATION_TOKEN_MESSAGE);
		}
		if (!StringUtils.hasText(request.getNewPassword())) {
			throw new InvalidRequestException("New password is required.");
		}
		if (!StringUtils.hasText(request.getConfirmPassword())) {
			throw new InvalidRequestException("Confirm password is required.");
		}
		if (!request.getNewPassword().equals(request.getConfirmPassword())) {
			throw new InvalidRequestException("New password and confirm password must match.");
		}

		String tokenHash = hashToken(request.getToken().trim());
		UserActivationToken activationToken = userActivationTokenRepository.findByTokenHash(tokenHash)
				.orElseThrow(() -> new InvalidRequestException(INVALID_ACTIVATION_TOKEN_MESSAGE));

		Instant now = Instant.now();
		if (activationToken.isUsed() || activationToken.isExpired(now)) {
			throw new InvalidRequestException(INVALID_ACTIVATION_TOKEN_MESSAGE);
		}

		User user = activationToken.getUser();
		if (user == null || user.getStatus() != UserStatus.INVITED) {
			throw new InvalidRequestException(INVALID_ACTIVATION_TOKEN_MESSAGE);
		}
		Employee employee = user.getEmployee();
		if (employee == null || employee.getEmployeeId() == null) {
			throw new InvalidRequestException(INVALID_ACTIVATION_TOKEN_MESSAGE);
		}

		userManagementService.changePassword(user.getUserId(), request.getNewPassword());
		userManagementService.activateUser(user.getUserId());
		employeeManagementService.markInvitedEmployeeActive(employee.getEmployeeId());

		activationToken.setUsedAt(now);
		userActivationTokenRepository.save(activationToken);

		User activatedUser = userManagementService.getUserById(user.getUserId());
		Employee activatedEmployee = employeeManagementService.getEmployeeById(employee.getEmployeeId());

		log.info(
				"Onboarding activation completed: employeeId={} userId={}",
				activatedEmployee.getEmployeeId(),
				activatedUser.getUserId());

		return new ActivationResponse(
				activatedEmployee.getEmployeeId(),
				activatedUser.getUserId(),
				activatedUser.getEmail(),
				activatedEmployee.getStatus(),
				activatedUser.getStatus());
	}

	@Override
	public int expireAbandonedInvites() {
		Instant now = Instant.now();
		List<Integer> userIds = userActivationTokenRepository.findInvitedUserIdsWithNoValidActivationToken(now);
		int expiredCount = 0;
		for (Integer userId : userIds) {
			Boolean expired = transactionTemplate.execute(status -> expireInviteIfStillAbandoned(userId, now));
			if (Boolean.TRUE.equals(expired)) {
				expiredCount++;
			}
		}
		if (expiredCount > 0) {
			log.info("Expired {} abandoned onboarding invite(s)", expiredCount);
		}
		return expiredCount;
	}

	private CreatedInvite createInvite(OnboardingRequest request) {
		if (request == null) {
			throw new InvalidRequestException("Onboarding request is required.");
		}
		RoleName role = requireOnboardableRole(request.getRole());
		authorizeOnboarding(role);
		roleService.getRoleByName(role);

		Optional<User> existingUser = userManagementService.findUserByEmail(request.getEmail());
		if (existingUser.isPresent()) {
			return reopenInvite(existingUser.get(), request, role);
		}

		Employee employee = employeeManagementService.createEmployee(
				request.getEmployeeCode(),
				request.getFirstName(),
				request.getLastName(),
				request.getPhone(),
				request.getDepartmentId(),
				request.getDesignationId(),
				request.getLocationId(),
				request.getShiftId(),
				request.getManagerId(),
				request.getEmploymentType(),
				request.getJoiningDate());

		User user = userManagementService.createInvitedAccount(request.getEmail(), employee);
		roleService.assignRoleToUser(user.getUserId(), RoleName.EMPLOYEE);

		if(role != RoleName.EMPLOYEE) {
			roleService.assignRoleToUser(user.getUserId(), role);
		}

		String rawActivationToken = generateActivationToken();
		persistActivationToken(user, rawActivationToken);
		String activationLink = buildActivationLink(rawActivationToken);

		log.info(
				"Onboarding completed: employeeId={} userId={} role={}",
				employee.getEmployeeId(),
				user.getUserId(),
				role);

		return new CreatedInvite(employee, user, role, activationLink);
	}

	private CreatedInvite reopenInvite(User existingUser, OnboardingRequest request, RoleName role) {
		if (existingUser.getStatus() != UserStatus.INACTIVE) {
			throw new ResourceConflictException("A user with this email already exists.");
		}
		Employee employee = existingUser.getEmployee();
		if (employee == null
				|| employee.getEmployeeId() == null
				|| employee.getStatus() != EmployeeStatus.INACTIVE) {
			throw new ResourceConflictException("A user with this email already exists.");
		}
		boolean hasUsedToken =
				userActivationTokenRepository.existsByUserUserIdAndUsedAtIsNotNull(existingUser.getUserId());
		if (hasUsedToken) {
			throw new ResourceConflictException("A user with this email already exists.");
		}

		Employee updatedEmployee = employeeManagementService.updateEmployeeForReinvite(
				employee.getEmployeeId(),
				request.getEmployeeCode(),
				request.getFirstName(),
				request.getLastName(),
				request.getPhone(),
				request.getDepartmentId(),
				request.getDesignationId(),
				request.getLocationId(),
				request.getShiftId(),
				request.getManagerId(),
				request.getEmploymentType(),
				request.getJoiningDate());

		employeeManagementService.markInactiveEmployeeInvited(updatedEmployee.getEmployeeId());
		userManagementService.markUserInvited(existingUser.getUserId());
		Set<RoleName> roles = role == RoleName.EMPLOYEE ? Set.of(RoleName.EMPLOYEE) : Set.of(RoleName.EMPLOYEE, role);
		roleService.updateUserRoles(existingUser.getUserId(), roles);
		invalidateUnusedTokens(existingUser.getUserId());

		User reopenedUser = userManagementService.getUserById(existingUser.getUserId());
		Employee reopenedEmployee = employeeManagementService.getEmployeeById(updatedEmployee.getEmployeeId());

		String rawActivationToken = generateActivationToken();
		persistActivationToken(reopenedUser, rawActivationToken);
		String activationLink = buildActivationLink(rawActivationToken);

		log.info(
				"Onboarding reopened: employeeId={} userId={} role={}",
				reopenedEmployee.getEmployeeId(),
				reopenedUser.getUserId(),
				role);

		return new CreatedInvite(reopenedEmployee, reopenedUser, role, activationLink);
	}

	private CreatedInvite rotateInviteToken(Integer userId) {
		User user = userManagementService.getUserById(userId);
		if (user.getStatus() != UserStatus.INVITED) {
			throw new InvalidRequestException("Only INVITED users can receive a resent invite.");
		}
		Employee employee = user.getEmployee();
		if (employee == null || employee.getEmployeeId() == null || employee.getStatus() != EmployeeStatus.INVITED) {
			throw new InvalidRequestException("Only INVITED employees can receive a resent invite.");
		}

		RoleName role = requireAssignedOnboardableRole(user.getUserId());
		authorizeOnboarding(role);

		invalidateUnusedTokens(user.getUserId());
		String rawActivationToken = generateActivationToken();
		persistActivationToken(user, rawActivationToken);
		String activationLink = buildActivationLink(rawActivationToken);

		log.info(
				"Onboarding invite resent: employeeId={} userId={} role={}",
				employee.getEmployeeId(),
				user.getUserId(),
				role);

		return new CreatedInvite(employee, user, role, activationLink);
	}

	private Boolean expireInviteIfStillAbandoned(Integer userId, Instant now) {
		User user = userManagementService.getUserById(userId);
		if (user.getStatus() != UserStatus.INVITED) {
			return false;
		}
		boolean hasValidToken = userActivationTokenRepository.findByUserUserId(userId).stream()
				.anyMatch(token -> !token.isUsed() && !token.isExpired(now));
		if (hasValidToken) {
			return false;
		}
		Employee employee = user.getEmployee();
		if (employee == null || employee.getEmployeeId() == null) {
			invalidateUnusedTokens(userId);
			userManagementService.deactivateUser(userId);
			return true;
		}
		if (employee.getStatus() == EmployeeStatus.INVITED) {
			employeeManagementService.markInvitedEmployeeInactive(employee.getEmployeeId());
		}
		invalidateUnusedTokens(userId);
		userManagementService.deactivateUser(userId);
		return true;
	}

	private void sendInviteEmailOrCompensate(CreatedInvite created, String failureMessage) {
		try {
			onboardingMailService.sendOnboardingEmail(created.user().getEmail(), created.activationLink());
		} catch (RuntimeException exception) {
			log.error("Failed to send onboarding email to {}", created.user().getEmail(), exception);
			transactionTemplate.executeWithoutResult(status -> compensateInvite(
					created.user().getUserId(),
					created.employee().getEmployeeId()));
			throw new MailDeliveryException(failureMessage, exception);
		}
	}

	private void compensateInvite(Integer userId, Integer employeeId) {
		invalidateUnusedTokens(userId);
		User user = userManagementService.getUserById(userId);
		if (user.getStatus() == UserStatus.INVITED) {
			userManagementService.deactivateUser(userId);
		}
		Employee employee = employeeManagementService.getEmployeeById(employeeId);
		if (employee.getStatus() == EmployeeStatus.INVITED) {
			employeeManagementService.markInvitedEmployeeInactive(employeeId);
		}
		log.info("Compensated failed invite: employeeId={} userId={}", employeeId, userId);
	}

	private void invalidateUnusedTokens(Integer userId) {
		List<UserActivationToken> tokens = userActivationTokenRepository.findByUserUserId(userId);
		for (UserActivationToken token : tokens) {
			if (!token.isUsed()) {
				// Delete cancelled/rotated tokens so usedAt stays reserved for real activations.
				userActivationTokenRepository.delete(token);
			}
		}
	}

	private RoleName requireAssignedOnboardableRole(Integer userId) {
		List<RoleName> roles = roleService.getRolesForUser(userId);

		if (roles.contains(RoleName.SUPER_ADMIN)) {
			throw new InvalidRequestException("SUPER_ADMIN cannot be onboarded");
		}

		List<RoleName> additionalRoles = roles.stream().filter(role -> role != RoleName.EMPLOYEE).toList();

		if (additionalRoles.size() == 1) {
			return additionalRoles.get(0);
		}

		if (additionalRoles.isEmpty() && roles.contains(RoleName.EMPLOYEE)) {
			return RoleName.EMPLOYEE;
		}

		throw new InvalidRequestException("User does not have a valid role combination for resend.");
	}

	private RoleName requireOnboardableRole(RoleName role) {
		if (role == null) {
			throw new InvalidRequestException("Role is required.");
		}
		return switch (role) {
			case ADMIN, HR, MANAGER, EMPLOYEE -> role;
			case SUPER_ADMIN -> throw new InvalidRequestException(
					"SUPER_ADMIN cannot be created through onboarding.");
		};
	}

	private void authorizeOnboarding(RoleName role) {
		switch (role) {
			case ADMIN -> authorizationService.requirePermission("ADMIN_CREATE");
			case HR -> authorizationService.requirePermission("HR_CREATE");
			case MANAGER -> authorizationService.requirePermission("MANAGER_CREATE");
			case EMPLOYEE -> authorizationService.requirePermission("EMPLOYEE_CREATE");
			case SUPER_ADMIN -> throw new InvalidRequestException(
					"SUPER_ADMIN cannot be created through onboarding.");
		}
	}

	private String 	generateActivationToken() {
		byte[] bytes = new byte[ACTIVATION_TOKEN_BYTES];
		secureRandom.nextBytes(bytes);
		return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
	}

	private void persistActivationToken(User user, String rawToken) {
		int expirationMinutes = onboardingProperties.getActivationTokenExpirationMinutes();
		if (expirationMinutes <= 0) {
			throw new InvalidRequestException("Activation token expiration must be a positive number.");
		}
		Instant createdAt = Instant.now();
		Instant expiresAt = createdAt.plus(expirationMinutes, ChronoUnit.MINUTES);
		UserActivationToken activationToken = new UserActivationToken(
				user,
				hashToken(rawToken),
				expiresAt,
				createdAt);
		userActivationTokenRepository.save(activationToken);
	}

	private String hashToken(String rawToken) {
		try {
			MessageDigest digest = MessageDigest.getInstance("SHA-256");
			byte[] hashed = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
			return HexFormat.of().formatHex(hashed);
		} catch (NoSuchAlgorithmException exception) {
			throw new IllegalStateException("SHA-256 is not available.", exception);
		}
	}

	private String buildActivationLink(String rawToken) {
		String encodedToken = URLEncoder.encode(rawToken, StandardCharsets.UTF_8);
		String baseUrl = onboardingProperties.getActivationBaseUrl();
		String separator = baseUrl.contains("?") ? "&" : "?";
		return baseUrl + separator + "token=" + encodedToken;
	}

	private OnboardingResponse toResponse(CreatedInvite created) {
		return new OnboardingResponse(
				created.employee().getEmployeeId(),
				created.user().getUserId(),
				created.employee().getEmployeeCode(),
				created.user().getEmail(),
				created.employee().getStatus(),
				created.user().getStatus(),
				created.role());
	}

	private record CreatedInvite(
			Employee employee,
			User user,
			RoleName role,
			String activationLink) {
	}
}
