package com.hrplatform.application.mapper;

import com.hrplatform.application.dto.AttendanceDtos.AttendanceResponse;
import com.hrplatform.domain.model.AttendanceRecord;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AttendanceMapper {
  AttendanceResponse toResponse(AttendanceRecord record);
}
