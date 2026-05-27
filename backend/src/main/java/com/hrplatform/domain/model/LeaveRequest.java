package com.hrplatform.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
@Table(name = "leave_requests")
public class LeaveRequest {
  @Id
  @GeneratedValue
  private UUID id;

  @Column(nullable = false)
  private UUID employeeId;

  @Column(nullable = false)
  private String leaveType;

  @Column(nullable = false)
  private LocalDate startsOn;

  @Column(nullable = false)
  private LocalDate endsOn;

  @Column(nullable = false, length = 1000)
  private String reason;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private LeaveStatus status = LeaveStatus.SUBMITTED;

  private String decisionReason;
  private UUID reviewedBy;
  private Instant reviewedAt;
  private Instant submittedAt = Instant.now();

  public void approve(UUID reviewerId, String reason) {
    status = LeaveStatus.APPROVED;
    reviewedBy = reviewerId;
    decisionReason = reason;
    reviewedAt = Instant.now();
  }

  public void reject(UUID reviewerId, String reason) {
    status = LeaveStatus.REJECTED;
    reviewedBy = reviewerId;
    decisionReason = reason;
    reviewedAt = Instant.now();
  }
}
