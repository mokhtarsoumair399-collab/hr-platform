package com.hrplatform.application.dto;

import com.hrplatform.domain.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public final class AdminDtos {
  private AdminDtos() {}

  public record UserResponse(
      UUID id,
      String email,
      boolean enabled,
      boolean emailVerified,
      Set<Role> roles,
      Instant createdAt) {}

  public record CreateUserRequest(
      @Email @NotBlank String email,
      @Size(min = 8, max = 120) String password,
      Set<Role> roles,
      boolean enabled,
      boolean emailVerified) {}

  public record UpdateUserRequest(Set<Role> roles, boolean enabled, boolean emailVerified) {}

  public record AuditLogResponse(
      UUID id,
      String actor,
      String action,
      String resource,
      Instant occurredAt,
      String metadata) {}
}
