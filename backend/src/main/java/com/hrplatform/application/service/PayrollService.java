package com.hrplatform.application.service;

import com.hrplatform.application.dto.PayrollDtos.PayrollResponse;
import com.hrplatform.application.dto.PayrollDtos.PayrollRunCommand;
import com.hrplatform.application.mapper.PayrollMapper;
import com.hrplatform.domain.model.PayrollRun;
import com.hrplatform.domain.repository.PayrollRunRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PayrollService {
  private final PayrollRunRepository payrollRuns;
  private final PayrollMapper mapper;
  private final AuditService auditService;
  private final NotificationService notificationService;

  @Transactional
  public PayrollResponse createOrUpdate(PayrollRunCommand command) {
    PayrollRun run = payrollRuns.findByEmployeeIdAndPayrollMonth(command.employeeId(), command.payrollMonth())
        .orElseGet(PayrollRun::new);
    run.setEmployeeId(command.employeeId());
    run.setPayrollMonth(command.payrollMonth());
    run.setBasicSalary(command.basicSalary());
    run.setAllowances(command.allowances());
    run.setDeductions(command.deductions());
    run.setPayslipPath("payslips/" + command.employeeId() + "/" + command.payrollMonth() + ".pdf");
    PayrollResponse response = mapper.toResponse(payrollRuns.save(run));
    auditService.record("PAYROLL_UPSERT", "payroll:" + response.id(), "employeeId=" + command.employeeId());
    notificationService.notify(command.employeeId().toString(), "Payslip ready", "Your payslip for " + command.payrollMonth() + " is available.");
    return response;
  }

  @Transactional(readOnly = true)
  public List<PayrollResponse> forEmployee(UUID employeeId) {
    return payrollRuns.findByEmployeeIdOrderByPayrollMonthDesc(employeeId).stream()
        .map(mapper::toResponse)
        .toList();
  }
}
