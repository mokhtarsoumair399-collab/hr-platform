package com.hrplatform.presentation.controller;

import com.hrplatform.application.dto.NotificationDtos.NotificationResponse;
import com.hrplatform.application.service.NotificationService;
import java.security.Principal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {
  private final NotificationService notificationService;

  @GetMapping
  List<NotificationResponse> inbox(Principal principal) {
    return notificationService.inbox(principal.getName());
  }
}
