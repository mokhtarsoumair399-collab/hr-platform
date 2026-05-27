package com.hrplatform.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "payroll_runs")
public class PayrollRun {
  @Id
  @GeneratedValue
  private UUID id;

  @Column(nullable = false)
  private UUID employeeId;

  @Column(nullable = false)
  private YearMonth payrollMonth;

  @Column(nullable = false)
  private BigDecimal basicSalary = BigDecimal.ZERO;

  @Column(nullable = false)
  private BigDecimal allowances = BigDecimal.ZERO;

  @Column(nullable = false)
  private BigDecimal deductions = BigDecimal.ZERO;

  private String payslipPath;

  public BigDecimal netPay() {
    return basicSalary.add(allowances).subtract(deductions);
  }
}
