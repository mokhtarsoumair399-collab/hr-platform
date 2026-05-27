package com.hrplatform.application.dto;

import com.hrplatform.domain.model.EmployeeStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
import java.util.UUID;

public final class EmployeeDtos {
  private EmployeeDtos() {}

  public record EmployeeRequest(
      @NotBlank String employeeNumber,
      @NotBlank String firstName,
      @NotBlank String lastName,
      @Email @NotBlank String workEmail,
      String phone,
      String department,
      String jobTitle,
      LocalDate hireDate) {}

  public record EmployeeResponse(
      UUID id,
      String employeeNumber,
      String firstName,
      String lastName,
      String workEmail,
      String phone,
      String department,
      String jobTitle,
      LocalDate hireDate,
      EmployeeStatus status) {}
}
