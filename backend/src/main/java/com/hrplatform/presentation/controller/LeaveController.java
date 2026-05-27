package com.hrplatform.presentation.controller;

import com.hrplatform.application.dto.LeaveDtos.LeaveDecisionCommand;
import com.hrplatform.application.dto.LeaveDtos.LeaveRequestCommand;
import com.hrplatform.application.dto.LeaveDtos.LeaveResponse;
import com.hrplatform.application.service.LeaveService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/leaves")
@RequiredArgsConstructor
public class LeaveController {
  private final LeaveService leaveService;

  @PostMapping
  LeaveResponse submit(@Valid @RequestBody LeaveRequestCommand command) {
    return leaveService.submit(command);
  }

  @GetMapping("/employee/{employeeId}")
  List<LeaveResponse> forEmployee(@PathVariable UUID employeeId) {
    return leaveService.forEmployee(employeeId);
  }

  @PostMapping("/{id}/approve")
  @PreAuthorize("hasAnyRole('ADMIN','HR')")
  LeaveResponse approve(@PathVariable UUID id, @Valid @RequestBody LeaveDecisionCommand command) {
    return leaveService.approve(id, command);
  }

  @PostMapping("/{id}/reject")
  @PreAuthorize("hasAnyRole('ADMIN','HR')")
  LeaveResponse reject(@PathVariable UUID id, @Valid @RequestBody LeaveDecisionCommand command) {
    return leaveService.reject(id, command);
  }
}
