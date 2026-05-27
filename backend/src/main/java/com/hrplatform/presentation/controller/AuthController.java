package com.hrplatform.presentation.controller;

import com.hrplatform.application.dto.AuthDtos.AuthResponse;
import com.hrplatform.application.dto.AuthDtos.LoginRequest;
import com.hrplatform.application.dto.AuthDtos.RefreshTokenRequest;
import com.hrplatform.application.dto.AuthDtos.RegisterRequest;
import com.hrplatform.application.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
  private final AuthService authService;

  @PostMapping("/register")
  AuthResponse register(@Valid @RequestBody RegisterRequest request) {
    return authService.register(request);
  }

  @PostMapping("/login")
  AuthResponse login(@Valid @RequestBody LoginRequest request) {
    return authService.login(request);
  }

  @PostMapping("/refresh")
  AuthResponse refresh(@Valid @RequestBody RefreshTokenRequest request) {
    return authService.refresh(request.refreshToken());
  }

  @PostMapping("/logout")
  void logout(@Valid @RequestBody RefreshTokenRequest request) {
    authService.logout(request.refreshToken());
  }
}
