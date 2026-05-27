package com.hrplatform.application.service;

import com.hrplatform.application.dto.NotificationDtos.NotificationResponse;
import com.hrplatform.application.mapper.NotificationMapper;
import com.hrplatform.domain.model.Notification;
import com.hrplatform.domain.repository.NotificationRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationService {
  private final NotificationRepository notifications;
  private final NotificationMapper mapper;
  private final SimpMessagingTemplate messagingTemplate;

  @Transactional
  public NotificationResponse notify(String recipient, String title, String message) {
    Notification notification = new Notification();
    notification.setRecipient(recipient);
    notification.setTitle(title);
    notification.setMessage(message);
    NotificationResponse response = mapper.toResponse(notifications.save(notification));
    messagingTemplate.convertAndSendToUser(recipient, "/queue/notifications", response);
    return response;
  }

  @Transactional(readOnly = true)
  public List<NotificationResponse> inbox(String recipient) {
    return notifications.findTop20ByRecipientOrderByCreatedAtDesc(recipient).stream()
        .map(mapper::toResponse)
        .toList();
  }
}
