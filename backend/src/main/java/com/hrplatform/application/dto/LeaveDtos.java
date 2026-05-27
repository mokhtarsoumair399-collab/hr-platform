package com.hrplatform.application.dto;

import com.hrplatform.domain.model.LeaveStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.UUID;

public final class LeaveDtos {
  private LeaveDtos() {}

  public record LeaveRequestCommand(
      @NotNull UUID employeeId,
      @NotBlank String leaveType,
      @NotNull LocalDate startsOn,
      @NotNull LocalDate endsOn,
      @NotBlank String reason) {}

  public record LeaveDecisionCommand(@NotNull UUID reviewerId, String reason) {}

  public record LeaveResponse(
      UUID id,
      UUID employeeId,
      String leaveType,
      LocalDate startsOn,
      LocalDate endsOn,
      String reason,
      LeaveStatus status,
      String decisionReason) {}
}
