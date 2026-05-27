package com.hrplatform.application.service;

import com.hrplatform.domain.model.AuditLog;
import com.hrplatform.domain.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuditService {
  private final AuditLogRepository auditLogs;

  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public void record(String action, String resource, String metadata) {
    AuditLog log = new AuditLog();
    log.setActor(actor());
    log.setAction(action);
    log.setResource(resource);
    log.setMetadata(metadata);
    auditLogs.save(log);
  }

  private String actor() {
    var authentication = SecurityContextHolder.getContext().getAuthentication();
    return authentication == null ? "system" : authentication.getName();
  }
}
