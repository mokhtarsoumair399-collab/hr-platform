package com.hrplatform.application.dto;

import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public final class AttendanceDtos {
  private AttendanceDtos() {}

  public record ClockCommand(@NotNull UUID employeeId, String location) {}

  public record AttendanceResponse(
      UUID id,
      UUID employeeId,
      LocalDate workDate,
      Instant clockInAt,
      Instant clockOutAt,
      String clockInLocation,
      String clockOutLocation,
      boolean late,
      boolean earlyDeparture) {}
}
