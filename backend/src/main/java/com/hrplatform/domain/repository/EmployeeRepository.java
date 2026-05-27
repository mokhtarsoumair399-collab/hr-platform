package com.hrplatform.domain.repository;

import com.hrplatform.domain.model.Employee;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<Employee, UUID> {
  Optional<Employee> findByWorkEmail(String workEmail);
}
