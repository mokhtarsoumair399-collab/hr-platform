package com.hrplatform.application.mapper;

import com.hrplatform.application.dto.NotificationDtos.NotificationResponse;
import com.hrplatform.domain.model.Notification;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface NotificationMapper {
  NotificationResponse toResponse(Notification notification);
}
