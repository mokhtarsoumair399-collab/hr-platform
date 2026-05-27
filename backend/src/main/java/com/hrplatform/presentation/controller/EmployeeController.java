package com.hrplatform.presentation.controller;

import com.hrplatform.application.dto.EmployeeDtos.EmployeeRequest;
import com.hrplatform.application.dto.EmployeeDtos.EmployeeResponse;
import com.hrplatform.application.service.EmployeeService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {
  private final EmployeeService employeeService;

  @GetMapping
  @PreAuthorize("hasAnyRole('ADMIN','HR')")
  List<EmployeeResponse> list() {
    return employeeService.list();
  }

  @GetMapping("/{id}")
  EmployeeResponse get(@PathVariable UUID id) {
    return employeeService.get(id);
  }

  @PostMapping
  @PreAuthorize("hasAnyRole('ADMIN','HR')")
  EmployeeResponse create(@Valid @RequestBody EmployeeRequest request) {
    return employeeService.create(request);
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasAnyRole('ADMIN','HR')")
  EmployeeResponse update(@PathVariable UUID id, @Valid @RequestBody EmployeeRequest request) {
    return employeeService.update(id, request);
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  void delete(@PathVariable UUID id) {
    employeeService.delete(id);
  }
}
