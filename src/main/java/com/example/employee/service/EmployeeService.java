package com.example.employee.service;

import com.example.employee.EmployeeStatusEnum;
import com.example.employee.dto.EmployeeRequest;
import com.example.employee.dto.PageResponse;
import com.example.employee.dto.EmployeeResponse;
import com.example.employee.model.Employee;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface EmployeeService {
    EmployeeResponse createEmployee(EmployeeRequest request);

    EmployeeResponse createEmployee(Employee request);

    EmployeeResponse getEmployeeById(Long id);

    EmployeeResponse getEmployeeByCode(String code);

    EmployeeResponse getEmployeeWithDetails(Long id);

    List<EmployeeResponse> getAllEmployees();

    PageResponse<EmployeeResponse> searchEmployees(String keyword, Pageable pageable);

    List<EmployeeResponse> getEmployeesByDepartment(Long departmentId);

    PageResponse<EmployeeResponse> getEmployeesByDepartmentPaged(Long departmentId, Pageable pageable);

    List<EmployeeResponse> getEmployeesByStatus(EmployeeStatusEnum status);

    List<EmployeeResponse> getEmployeesByManager(Long managerId);

    List<EmployeeResponse> getTopEarners(int limit);

    List<EmployeeResponse> getEmployeesByJoiningDateRange(LocalDate start, LocalDate end);

    List<EmployeeResponse> getEmployeesBySalaryRange(Double min, Double max);

    Map<String, Double> getAvgSalaryPerDepartment();

    EmployeeResponse updateEmployee(Long id, EmployeeRequest request);

    EmployeeResponse updateEmployee(Long id, Employee request);

    EmployeeResponse updateStatus(Long id, EmployeeStatusEnum status);

    EmployeeResponse updateSalary(Long id, Double salary);

    EmployeeResponse transferDepartment(Long employeeId, Long newDepartmentId);


    void deleteEmployee(Long id);

}
