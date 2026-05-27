package com.hrplatform.domain.repository;

import com.hrplatform.domain.model.Notification;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {
  List<Notification> findTop20ByRecipientOrderByCreatedAtDesc(String recipient);
}
