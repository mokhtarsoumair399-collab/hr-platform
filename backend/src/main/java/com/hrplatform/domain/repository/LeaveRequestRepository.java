package com.hrplatform.domain.repository;

import com.hrplatform.domain.model.LeaveRequest;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, UUID> {
  List<LeaveRequest> findByEmployeeIdOrderBySubmittedAtDesc(UUID employeeId);
}
