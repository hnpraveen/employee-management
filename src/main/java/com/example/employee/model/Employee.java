package com.example.employee.model;

import com.example.employee.EmployeeStatusEnum;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "employee")
@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message="Employee Code is required")
    @Pattern(regexp="^EMP[0-9]{4,}$", message="Employee code must be like EMP0001")
    @Column(name = "employee_code", nullable = false, unique = true)
    private String employeeCode;

    @NotBlank(message = "First Name is required...")
    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    @NotBlank(message = "Last Name is required...")
    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @NotBlank(message = "Email is required...")
    @Email(message="Invalid email format")
    @Column(name = "email", unique = true, nullable = false)
    private String email;

    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Invalid Indian mobile number")
    @Column(nullable = false, length = 10)
    private String phone;

    @NotBlank(message = "Designation is required")
    @Column(nullable = false, name = "designation")
    private String designation;

    @NotNull(message = "Salary is required")
    @DecimalMin(value="0.0", inclusive = false, message="Salary must be more than 0.")
    @Column(nullable = false, name="salary")
    private Double salary;

    @Column(nullable = false, name="date_of_birth")
    private LocalDate dateOfBirth;

    @Column(nullable = false, name="date_of_joining")
    private LocalDate dateOfJoining;

    @Column(name = "address", length = 255)
    private String address;

    @Column(name = "city", length = 50)
    private String city;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private EmployeeStatusEnum status = EmployeeStatusEnum.ACTIVE;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="department_id", referencedColumnName = "id")
    private Department department;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="manager_id", nullable = true)
    private Employee manager;

    @Transient
    public String getFullName() {
        return firstName + " " + lastName;
    }
}
