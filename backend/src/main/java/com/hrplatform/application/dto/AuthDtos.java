package com.hrplatform.application.dto;

import com.hrplatform.domain.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Set;

public final class AuthDtos {
  private AuthDtos() {}

  public record RegisterRequest(
      @Email @NotBlank String email,
      @Size(min = 8, max = 120) String password,
      Set<Role> roles) {}

  public record LoginRequest(@Email @NotBlank String email, @NotBlank String password) {}

  public record RefreshTokenRequest(@NotBlank String refreshToken) {}

  public record AuthResponse(String accessToken, String refreshToken, Set<Role> roles) {}
}
