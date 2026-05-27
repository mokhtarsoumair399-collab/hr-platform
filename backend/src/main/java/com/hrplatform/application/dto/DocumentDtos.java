package com.hrplatform.application.dto;

import java.time.Instant;
import java.util.UUID;

public final class DocumentDtos {
  private DocumentDtos() {}

  public record DocumentResponse(
      UUID id,
      UUID employeeId,
      String documentType,
      String originalFilename,
      String contentType,
      long sizeBytes,
      Instant uploadedAt) {}
}
