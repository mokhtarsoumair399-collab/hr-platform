package com.hrplatform.presentation.controller;

import com.hrplatform.application.dto.AdminDtos.AuditLogResponse;
import com.hrplatform.application.dto.AdminDtos.CreateUserRequest;
import com.hrplatform.application.dto.AdminDtos.UpdateUserRequest;
import com.hrplatform.application.dto.AdminDtos.UserResponse;
import com.hrplatform.application.service.AdminService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {
  private final AdminService adminService;

  @GetMapping("/users")
  List<UserResponse> users() {
    return adminService.users();
  }

  @PostMapping("/users")
  UserResponse createUser(@Valid @RequestBody CreateUserRequest request) {
    return adminService.createUser(request);
  }

  @PutMapping("/users/{id}")
  UserResponse updateUser(@PathVariable UUID id, @Valid @RequestBody UpdateUserRequest request) {
    return adminService.updateUser(id, request);
  }

  @GetMapping("/audit-logs")
  List<AuditLogResponse> auditLogs() {
    return adminService.auditLogs();
  }
}
