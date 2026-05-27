package com.hrplatform.application.service;

import com.hrplatform.application.dto.DocumentDtos.DocumentResponse;
import com.hrplatform.application.mapper.DocumentMapper;
import com.hrplatform.domain.model.EmployeeDocument;
import com.hrplatform.domain.repository.EmployeeDocumentRepository;
import com.hrplatform.infrastructure.storage.LocalFileStorage;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class DocumentService {
  private final EmployeeDocumentRepository documents;
  private final DocumentMapper mapper;
  private final LocalFileStorage storage;
  private final AuditService auditService;

  @Transactional
  public DocumentResponse upload(UUID employeeId, String documentType, MultipartFile file) {
    var stored = storage.store(employeeId, documentType, file);
    EmployeeDocument document = new EmployeeDocument();
    document.setEmployeeId(employeeId);
    document.setDocumentType(documentType);
    document.setOriginalFilename(stored.originalFilename());
    document.setContentType(stored.contentType() == null ? "application/octet-stream" : stored.contentType());
    document.setSizeBytes(stored.sizeBytes());
    document.setStoragePath(stored.path());
    DocumentResponse response = mapper.toResponse(documents.save(document));
    auditService.record("DOCUMENT_UPLOAD", "employee:" + employeeId, "documentId=" + response.id());
    return response;
  }

  @Transactional(readOnly = true)
  public List<DocumentResponse> forEmployee(UUID employeeId) {
    return documents.findByEmployeeIdOrderByUploadedAtDesc(employeeId).stream()
        .map(mapper::toResponse)
        .toList();
  }
}
