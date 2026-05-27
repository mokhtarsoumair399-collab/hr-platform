package com.hrplatform.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "employees")
public class Employee {
  @Id
  @GeneratedValue
  private UUID id;

  @Column(nullable = false, unique = true)
  private String employeeNumber;

  @Column(nullable = false)
  private String firstName;

  @Column(nullable = false)
  private String lastName;

  @Column(nullable = false, unique = true)
  private String workEmail;

  private String phone;
  private String department;
  private String jobTitle;
  private LocalDate hireDate;
  private String profilePicturePath;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private EmployeeStatus status = EmployeeStatus.ACTIVE;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "name", column = @Column(name = "emergency_contact_name")),
      @AttributeOverride(name = "relationship", column = @Column(name = "emergency_contact_relationship")),
      @AttributeOverride(name = "phone", column = @Column(name = "emergency_contact_phone"))
  })
  private EmergencyContact emergencyContact;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "bankName", column = @Column(name = "bank_name")),
      @AttributeOverride(name = "accountNumber", column = @Column(name = "bank_account_number")),
      @AttributeOverride(name = "routingNumber", column = @Column(name = "bank_routing_number"))
  })
  private BankDetails bankDetails;

  @Embeddable
  public record EmergencyContact(String name, String relationship, String phone) {}

  @Embeddable
  public record BankDetails(String bankName, String accountNumber, String routingNumber) {}
}
