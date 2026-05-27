package com.hrplatform.presentation.controller;

import com.hrplatform.application.dto.AttendanceDtos.AttendanceResponse;
import com.hrplatform.application.dto.AttendanceDtos.ClockCommand;
import com.hrplatform.application.service.AttendanceService;
import jakarta.validation.Valid;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {
  private final AttendanceService attendanceService;

  @PostMapping("/clock-in")
  AttendanceResponse clockIn(@Valid @RequestBody ClockCommand command) {
    return attendanceService.clockIn(command);
  }

  @PostMapping("/clock-out")
  AttendanceResponse clockOut(@Valid @RequestBody ClockCommand command) {
    return attendanceService.clockOut(command);
  }

  @GetMapping("/employee/{employeeId}")
  List<AttendanceResponse> monthlyReport(@PathVariable UUID employeeId, @RequestParam YearMonth month) {
    return attendanceService.monthlyReport(employeeId, month);
  }
}
