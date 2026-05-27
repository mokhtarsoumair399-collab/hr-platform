package com.hrplatform.application.mapper;

import com.hrplatform.application.dto.EmployeeDtos.EmployeeRequest;
import com.hrplatform.application.dto.EmployeeDtos.EmployeeResponse;
import com.hrplatform.domain.model.Employee;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface EmployeeMapper {
  Employee toEntity(EmployeeRequest request);

  EmployeeResponse toResponse(Employee employee);
}
