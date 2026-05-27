package com.hrplatform.application.service;

import com.hrplatform.application.dto.AuthDtos.AuthResponse;
import com.hrplatform.application.dto.AuthDtos.LoginRequest;
import com.hrplatform.application.dto.AuthDtos.RegisterRequest;
import com.hrplatform.domain.model.Role;
import com.hrplatform.domain.model.RefreshToken;
import com.hrplatform.domain.model.UserAccount;
import com.hrplatform.domain.repository.RefreshTokenRepository;
import com.hrplatform.domain.repository.UserAccountRepository;
import com.hrplatform.infrastructure.security.JwtService;
import java.time.Instant;
import java.util.EnumSet;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
  private final UserAccountRepository users;
  private final RefreshTokenRepository refreshTokens;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;
  private final AuthenticationManager authenticationManager;
  private final AuditService auditService;

  @Transactional
  public AuthResponse register(RegisterRequest request) {
    if (users.findByEmail(request.email()).isPresent()) {
      throw new IllegalArgumentException("Email is already registered");
    }
    UserAccount account = new UserAccount();
    account.setEmail(request.email().toLowerCase());
    account.setPasswordHash(passwordEncoder.encode(request.password()));
    account.setEnabled(true);
    account.setEmailVerified(false);
    account.setRoles(EnumSet.of(Role.EMPLOYEE));
    users.save(account);
    auditService.record("AUTH_REGISTER", "user:" + account.getId(), "email=" + account.getEmail());
    return tokens(account.getEmail(), account.getRoles());
  }

  public AuthResponse login(LoginRequest request) {
    authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(request.email(), request.password()));
    UserAccount account = users.findByEmail(request.email().toLowerCase())
        .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
    auditService.record("AUTH_LOGIN", "user:" + account.getId(), "email=" + account.getEmail());
    return tokens(account.getEmail(), account.getRoles());
  }

  @Transactional
  public AuthResponse refresh(String token) {
    RefreshToken stored = refreshTokens.findByToken(token)
        .filter(RefreshToken::isActive)
        .orElseThrow(() -> new IllegalArgumentException("Refresh token is invalid or expired"));
    UserAccount account = users.findById(stored.getUserId())
        .orElseThrow(() -> new IllegalArgumentException("User not found"));
    stored.setRevokedAt(Instant.now());
    auditService.record("AUTH_REFRESH", "user:" + account.getId(), "email=" + account.getEmail());
    return tokens(account.getEmail(), account.getRoles());
  }

  @Transactional
  public void logout(String token) {
    refreshTokens.findByToken(token)
        .filter(RefreshToken::isActive)
        .ifPresent(refreshToken -> {
          refreshToken.setRevokedAt(Instant.now());
          refreshTokens.save(refreshToken);
          users.findById(refreshToken.getUserId())
              .ifPresent(account -> auditService.record(
                  "AUTH_LOGOUT",
                  "user:" + account.getId(),
                  "email=" + account.getEmail()));
        });
  }

  private AuthResponse tokens(String email, Set<Role> roles) {
    UserAccount account = users.findByEmail(email.toLowerCase())
        .orElseThrow(() -> new IllegalArgumentException("User not found"));
    String refreshToken = jwtService.issueRefreshToken(email);
    RefreshToken stored = new RefreshToken();
    stored.setUserId(account.getId());
    stored.setToken(refreshToken);
    stored.setExpiresAt(Instant.now().plusSeconds(60L * 60 * 24 * 14));
    refreshTokens.save(stored);
    return new AuthResponse(jwtService.issueAccessToken(email, roles), refreshToken, roles);
  }
}
