package com.hrplatform.application.mapper;

import com.hrplatform.application.dto.LeaveDtos.LeaveRequestCommand;
import com.hrplatform.application.dto.LeaveDtos.LeaveResponse;
import com.hrplatform.domain.model.LeaveRequest;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface LeaveMapper {
  LeaveRequest toEntity(LeaveRequestCommand command);

  LeaveResponse toResponse(LeaveRequest request);
}
