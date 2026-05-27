package com.hrplatform.application.service;

import com.hrplatform.application.dto.LeaveDtos.LeaveDecisionCommand;
import com.hrplatform.application.dto.LeaveDtos.LeaveRequestCommand;
import com.hrplatform.application.dto.LeaveDtos.LeaveResponse;
import com.hrplatform.application.mapper.LeaveMapper;
import com.hrplatform.domain.model.LeaveRequest;
import com.hrplatform.domain.repository.LeaveRequestRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LeaveService {
  private final LeaveRequestRepository leaveRequests;
  private final LeaveMapper mapper;

  @Transactional
  public LeaveResponse submit(LeaveRequestCommand command) {
    if (command.endsOn().isBefore(command.startsOn())) {
      throw new IllegalArgumentException("Leave end date must be on or after start date");
    }
    return mapper.toResponse(leaveRequests.save(mapper.toEntity(command)));
  }

  @Transactional(readOnly = true)
  public List<LeaveResponse> forEmployee(UUID employeeId) {
    return leaveRequests.findByEmployeeIdOrderBySubmittedAtDesc(employeeId).stream()
        .map(mapper::toResponse)
        .toList();
  }

  @Transactional
  public LeaveResponse approve(UUID id, LeaveDecisionCommand command) {
    LeaveRequest request = find(id);
    request.approve(command.reviewerId(), command.reason());
    return mapper.toResponse(request);
  }

  @Transactional
  public LeaveResponse reject(UUID id, LeaveDecisionCommand command) {
    LeaveRequest request = find(id);
    request.reject(command.reviewerId(), command.reason());
    return mapper.toResponse(request);
  }

  private LeaveRequest find(UUID id) {
    return leaveRequests.findById(id).orElseThrow(() -> new IllegalArgumentException("Leave request not found"));
  }
}
