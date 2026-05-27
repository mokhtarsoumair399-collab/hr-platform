package com.hrplatform.application.service;

import com.hrplatform.application.dto.EmployeeDtos.EmployeeRequest;
import com.hrplatform.application.dto.EmployeeDtos.EmployeeResponse;
import com.hrplatform.application.mapper.EmployeeMapper;
import com.hrplatform.domain.model.Employee;
import com.hrplatform.domain.repository.EmployeeRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EmployeeService {
  private final EmployeeRepository employees;
  private final EmployeeMapper mapper;

  @Transactional
  public EmployeeResponse create(EmployeeRequest request) {
    return mapper.toResponse(employees.save(mapper.toEntity(request)));
  }

  @Transactional(readOnly = true)
  public List<EmployeeResponse> list() {
    return employees.findAll().stream().map(mapper::toResponse).toList();
  }

  @Transactional(readOnly = true)
  public EmployeeResponse get(UUID id) {
    return mapper.toResponse(find(id));
  }

  @Transactional
  public EmployeeResponse update(UUID id, EmployeeRequest request) {
    Employee employee = find(id);
    employee.setEmployeeNumber(request.employeeNumber());
    employee.setFirstName(request.firstName());
    employee.setLastName(request.lastName());
    employee.setWorkEmail(request.workEmail());
    employee.setPhone(request.phone());
    employee.setDepartment(request.department());
    employee.setJobTitle(request.jobTitle());
    employee.setHireDate(request.hireDate());
    return mapper.toResponse(employee);
  }

  @Transactional
  public void delete(UUID id) {
    employees.delete(find(id));
  }

  private Employee find(UUID id) {
    return employees.findById(id).orElseThrow(() -> new IllegalArgumentException("Employee not found"));
  }
}
