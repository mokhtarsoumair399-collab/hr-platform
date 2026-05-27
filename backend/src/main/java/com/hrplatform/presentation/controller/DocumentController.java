package com.hrplatform.presentation.controller;

import com.hrplatform.application.dto.DocumentDtos.DocumentResponse;
import com.hrplatform.application.service.DocumentService;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/employees/{employeeId}/documents")
@RequiredArgsConstructor
public class DocumentController {
  private final DocumentService documentService;

  @PostMapping
  @PreAuthorize("hasAnyRole('ADMIN','HR')")
  DocumentResponse upload(
      @PathVariable UUID employeeId,
      @RequestParam String documentType,
      @RequestParam MultipartFile file) {
    return documentService.upload(employeeId, documentType, file);
  }

  @GetMapping
  List<DocumentResponse> forEmployee(@PathVariable UUID employeeId) {
    return documentService.forEmployee(employeeId);
  }
}
