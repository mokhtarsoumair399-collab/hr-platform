package com.hrplatform.application.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.UUID;

public final class PayrollDtos {
  private PayrollDtos() {}

  public record PayrollRunCommand(
      @NotNull UUID employeeId,
      @NotNull YearMonth payrollMonth,
      @PositiveOrZero BigDecimal basicSalary,
      @PositiveOrZero BigDecimal allowances,
      @PositiveOrZero BigDecimal deductions) {}

  public record PayrollResponse(
      UUID id,
      UUID employeeId,
      YearMonth payrollMonth,
      BigDecimal basicSalary,
      BigDecimal allowances,
      BigDecimal deductions,
      BigDecimal netPay,
      String payslipPath) {}
}
