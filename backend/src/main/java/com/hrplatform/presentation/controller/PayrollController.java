package com.hrplatform.presentation.controller;

import com.hrplatform.application.dto.PayrollDtos.PayrollResponse;
import com.hrplatform.application.dto.PayrollDtos.PayrollRunCommand;
import com.hrplatform.application.service.PayrollService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payroll")
@RequiredArgsConstructor
public class PayrollController {
  private final PayrollService payrollService;

  @PostMapping
  @PreAuthorize("hasAnyRole('ADMIN','HR')")
  PayrollResponse createOrUpdate(@Valid @RequestBody PayrollRunCommand command) {
    return payrollService.createOrUpdate(command);
  }

  @GetMapping("/employee/{employeeId}")
  List<PayrollResponse> forEmployee(@PathVariable UUID employeeId) {
    return payrollService.forEmployee(employeeId);
  }
}
