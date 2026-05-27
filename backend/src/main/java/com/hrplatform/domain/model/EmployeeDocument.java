package com.hrplatform.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "employee_documents")
public class EmployeeDocument {
  @Id
  @GeneratedValue
  private UUID id;

  @Column(nullable = false)
  private UUID employeeId;

  @Column(nullable = false)
  private String documentType;

  @Column(nullable = false)
  private String originalFilename;

  @Column(nullable = false)
  private String contentType;

  @Column(nullable = false)
  private long sizeBytes;

  @Column(nullable = false, length = 1000)
  private String storagePath;

  @Column(nullable = false)
  private Instant uploadedAt = Instant.now();
}
