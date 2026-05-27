package com.hrplatform.application.service;

import com.hrplatform.application.dto.AttendanceDtos.AttendanceResponse;
import com.hrplatform.application.dto.AttendanceDtos.ClockCommand;
import com.hrplatform.application.mapper.AttendanceMapper;
import com.hrplatform.domain.model.AttendanceRecord;
import com.hrplatform.domain.repository.AttendanceRecordRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AttendanceService {
  private static final LocalTime WORK_START = LocalTime.of(9, 0);
  private static final LocalTime WORK_END = LocalTime.of(17, 0);

  private final AttendanceRecordRepository attendanceRecords;
  private final AttendanceMapper mapper;
  private final AuditService auditService;
  private final Clock clock;

  @Transactional
  public AttendanceResponse clockIn(ClockCommand command) {
    LocalDate today = LocalDate.now(clock);
    AttendanceRecord record = attendanceRecords.findByEmployeeIdAndWorkDate(command.employeeId(), today)
        .orElseGet(() -> newRecord(command.employeeId(), today));
    if (record.getClockInAt() != null) {
      throw new IllegalArgumentException("Employee has already clocked in today");
    }
    record.setClockInAt(clock.instant());
    record.setClockInLocation(command.location());
    record.setLate(LocalTime.now(clock).isAfter(WORK_START.plusMinutes(5)));
    AttendanceResponse response = mapper.toResponse(attendanceRecords.save(record));
    auditService.record("ATTENDANCE_CLOCK_IN", "attendance:" + response.id(), "employeeId=" + command.employeeId());
    return response;
  }

  @Transactional
  public AttendanceResponse clockOut(ClockCommand command) {
    LocalDate today = LocalDate.now(clock);
    AttendanceRecord record = attendanceRecords.findByEmployeeIdAndWorkDate(command.employeeId(), today)
        .orElseThrow(() -> new IllegalArgumentException("Employee must clock in before clocking out"));
    if (record.getClockOutAt() != null) {
      throw new IllegalArgumentException("Employee has already clocked out today");
    }
    record.setClockOutAt(clock.instant());
    record.setClockOutLocation(command.location());
    record.setEarlyDeparture(LocalTime.now(clock).isBefore(WORK_END.minusMinutes(5)));
    AttendanceResponse response = mapper.toResponse(record);
    auditService.record("ATTENDANCE_CLOCK_OUT", "attendance:" + response.id(), "employeeId=" + command.employeeId());
    return response;
  }

  @Transactional(readOnly = true)
  public List<AttendanceResponse> monthlyReport(UUID employeeId, YearMonth month) {
    return attendanceRecords.findByEmployeeIdAndWorkDateBetweenOrderByWorkDateDesc(
            employeeId, month.atDay(1), month.atEndOfMonth())
        .stream()
        .map(mapper::toResponse)
        .toList();
  }

  private AttendanceRecord newRecord(UUID employeeId, LocalDate workDate) {
    AttendanceRecord record = new AttendanceRecord();
    record.setEmployeeId(employeeId);
    record.setWorkDate(workDate);
    return record;
  }
}
