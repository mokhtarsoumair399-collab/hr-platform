package com.hrplatform.domain.repository;

import com.hrplatform.domain.model.PayrollRun;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PayrollRunRepository extends JpaRepository<PayrollRun, UUID> {
  List<PayrollRun> findByEmployeeIdOrderByPayrollMonthDesc(UUID employeeId);

  Optional<PayrollRun> findByEmployeeIdAndPayrollMonth(UUID employeeId, YearMonth payrollMonth);
}
