package com.hrplatform.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "attendance_records")
public class AttendanceRecord {
  @Id
  @GeneratedValue
  private UUID id;

  @Column(nullable = false)
  private UUID employeeId;

  @Column(nullable = false)
  private LocalDate workDate;

  private Instant clockInAt;
  private Instant clockOutAt;
  private String clockInLocation;
  private String clockOutLocation;
  private boolean late;
  private boolean earlyDeparture;
}
