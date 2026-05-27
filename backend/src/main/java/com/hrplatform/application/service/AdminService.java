package com.hrplatform.application.service;

import com.hrplatform.application.dto.AdminDtos.AuditLogResponse;
import com.hrplatform.application.dto.AdminDtos.CreateUserRequest;
import com.hrplatform.application.dto.AdminDtos.UpdateUserRequest;
import com.hrplatform.application.dto.AdminDtos.UserResponse;
import com.hrplatform.domain.model.AuditLog;
import com.hrplatform.domain.model.Role;
import com.hrplatform.domain.model.UserAccount;
import com.hrplatform.domain.repository.AuditLogRepository;
import com.hrplatform.domain.repository.UserAccountRepository;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminService {
  private final UserAccountRepository users;
  private final AuditLogRepository auditLogs;
  private final PasswordEncoder passwordEncoder;
  private final AuditService auditService;

  @Transactional(readOnly = true)
  public List<UserResponse> users() {
    return users.findAll().stream()
        .sorted(Comparator.comparing(UserAccount::getCreatedAt).reversed())
        .map(this::toUserResponse)
        .toList();
  }

  @Transactional
  public UserResponse createUser(CreateUserRequest request) {
    users.findByEmail(request.email().toLowerCase()).ifPresent(user -> {
      throw new IllegalArgumentException("User already exists");
    });

    UserAccount user = new UserAccount();
    user.setEmail(request.email().toLowerCase());
    user.setPasswordHash(passwordEncoder.encode(request.password()));
    user.setEnabled(request.enabled());
    user.setEmailVerified(request.emailVerified());
    user.setRoles(normalizeRoles(request.roles()));
    UserResponse response = toUserResponse(users.save(user));
    auditService.record("ADMIN_USER_CREATE", "user:" + response.id(), "email=" + response.email());
    return response;
  }

  @Transactional
  public UserResponse updateUser(UUID id, UpdateUserRequest request) {
    UserAccount user = users.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
    user.setEnabled(request.enabled());
    user.setEmailVerified(request.emailVerified());
    user.setRoles(normalizeRoles(request.roles()));
    UserResponse response = toUserResponse(user);
    auditService.record("ADMIN_USER_UPDATE", "user:" + response.id(), "email=" + response.email());
    return response;
  }

  @Transactional(readOnly = true)
  public List<AuditLogResponse> auditLogs() {
    return auditLogs.findAll().stream()
        .sorted(Comparator.comparing(AuditLog::getOccurredAt).reversed())
        .limit(100)
        .map(this::toAuditLogResponse)
        .toList();
  }

  private Set<Role> normalizeRoles(Set<Role> roles) {
    return roles == null || roles.isEmpty() ? EnumSet.of(Role.EMPLOYEE) : EnumSet.copyOf(roles);
  }

  private UserResponse toUserResponse(UserAccount user) {
    return new UserResponse(
        user.getId(),
        user.getEmail(),
        user.isEnabled(),
        user.isEmailVerified(),
        user.getRoles(),
        user.getCreatedAt());
  }

  private AuditLogResponse toAuditLogResponse(AuditLog log) {
    return new AuditLogResponse(
        log.getId(),
        log.getActor(),
        log.getAction(),
        log.getResource(),
        log.getOccurredAt(),
        log.getMetadata());
  }
}
