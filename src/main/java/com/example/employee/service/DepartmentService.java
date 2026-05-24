package com.example.employee.service;

import com.example.employee.dto.DepartmentRequest;
import com.example.employee.dto.DepartmentResponse;
import com.example.employee.dto.PageResponse;
import com.example.employee.model.Department;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface DepartmentService {
    DepartmentResponse createDepartment(@Valid DepartmentRequest request);

    DepartmentResponse getDepartmentById(Long id);

    DepartmentResponse getDepartmentByCode(String code);

    DepartmentResponse getDepartmentWithEmployees(Long id);

    List<DepartmentResponse> getAllDepartments();

    List<DepartmentResponse> getAllActiveDepartments();

    PageResponse<DepartmentResponse> searchDepartments(String keyword, Pageable pageable);

    DepartmentResponse updateDepartment(Long id, Department request);

    void deleteDepartment(Long id);

    void toggleDepartmentStatus(Long id, boolean isActive);

    DepartmentResponse updateDepartment(Long id, DepartmentRequest request);

    DepartmentResponse updateBudget(Long id, Double budget);

    List<DepartmentResponse> getDepartmentsSortedByHeadcount();
}
