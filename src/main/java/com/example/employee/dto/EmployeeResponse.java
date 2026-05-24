package com.example.employee.dto;

import com.example.employee.EmployeeStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeResponse {
    private Long id;
    private String employeeCode;
    private String firstName;
    private String lastName;
    private String fullName;
    private String email;
    private String phone;
    private String designation;
    private Double salary;
    private LocalDate dateOfBirth;
    private LocalDate dateOfJoining;
    private String address;
    private String city;
    private EmployeeStatusEnum status;

    private Long departmentId;
    private String departmentName;
    private String departmentCode;

    private Long managerId;
    private String managerName;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
