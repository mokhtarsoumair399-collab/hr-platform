package com.hrplatform.application.mapper;

import com.hrplatform.application.dto.DocumentDtos.DocumentResponse;
import com.hrplatform.domain.model.EmployeeDocument;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface DocumentMapper {
  DocumentResponse toResponse(EmployeeDocument document);
}
