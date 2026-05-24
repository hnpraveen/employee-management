package com.example.employee.service.impl;

import com.example.employee.dto.DepartmentRequest;
import com.example.employee.dto.DepartmentResponse;
import com.example.employee.dto.PageResponse;
import com.example.employee.model.Department;
import com.example.employee.exception.BusinessException;
import com.example.employee.exception.DuplicateResourceException;
import com.example.employee.exception.ResourceNotFoundException;
import com.example.employee.repository.DepartmentRepository;
import com.example.employee.service.DepartmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;

    @Override
    public DepartmentResponse createDepartment(DepartmentRequest request) {
        log.info("Creating department with code: {}", request.getCode());

        if (departmentRepository.existsByCode(request.getCode())) {
            throw new DuplicateResourceException(
                    "Department with code '" + request.getCode() + "' already exists");
        }
        if (departmentRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException(
                    "Department with name '" + request.getName() + "' already exists");
        }

        Department department = Department.builder()
                .name(request.getName())
                .code(request.getCode().toUpperCase())
                .description(request.getDescription())
                .location(request.getLocation())
                .budget(request.getBudget())
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .build();

        Department saved = departmentRepository.save(department);
        log.info("Department created with ID: {}", saved.getId());
        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public DepartmentResponse getDepartmentById(Long id) {
        Department dept = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", id));
        return mapToResponse(dept);
    }

    @Override
    @Transactional(readOnly = true)
    public DepartmentResponse getDepartmentByCode(String code) {
        Department dept = departmentRepository.findByCode(code.toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Department", "code", code));
        return mapToResponse(dept);
    }

    @Override
    @Transactional(readOnly = true)
    public DepartmentResponse getDepartmentWithEmployees(Long id) {
        Department dept = departmentRepository.findByIdWithEmployees(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", id));
        DepartmentResponse response = mapToResponse(dept);
        response.setEmployeeCount(dept.getEmployees().size());
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepartmentResponse> getAllDepartments() {
        return departmentRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepartmentResponse> getAllActiveDepartments() {
        return departmentRepository.findAllActiveDepartments()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<DepartmentResponse> searchDepartments(String keyword, Pageable pageable) {
        Page<DepartmentResponse> page = departmentRepository
                .searchDepartments(keyword, pageable)
                .map(this::mapToResponse);
        return PageResponse.from(page);
    }

    @Override
    public DepartmentResponse updateDepartment(Long id, Department request) {
        return null;
    }

    @Override
    public DepartmentResponse updateDepartment(Long id, DepartmentRequest request) {
        log.info("Updating department ID: {}", id);

        Department dept = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", id));

        // Code uniqueness check (excluding current)
        if (!dept.getCode().equals(request.getCode()) &&
                departmentRepository.existsByCode(request.getCode())) {
            throw new DuplicateResourceException(
                    "Department code '" + request.getCode() + "' already in use");
        }

        dept.setName(request.getName());
        dept.setCode(request.getCode().toUpperCase());
        dept.setDescription(request.getDescription());
        dept.setLocation(request.getLocation());
        dept.setBudget(request.getBudget());
        if (request.getIsActive() != null) {
            dept.setIsActive(request.getIsActive());
        }

        Department updated = departmentRepository.save(dept);
        log.info("Department ID {} updated successfully", id);
        return mapToResponse(updated);
    }

    @Override
    public DepartmentResponse updateBudget(Long id, Double budget) {
        departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", id));
        departmentRepository.updateBudget(id, budget);
        return getDepartmentById(id);
    }

    @Override
    public void deleteDepartment(Long id) {
        Department dept = departmentRepository.findByIdWithEmployees(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", id));

        if (!dept.getEmployees().isEmpty()) {
            throw new BusinessException(
                    "Cannot delete department '" + dept.getName() +
                            "' — it has " + dept.getEmployees().size() + " employee(s). " +
                            "Transfer or remove them first.");
        }

        departmentRepository.delete(dept);
        log.info("Department ID {} deleted", id);
    }

    @Override
    public void toggleDepartmentStatus(Long id, boolean isActive) {
        departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", id));
        departmentRepository.updateActiveStatus(id, isActive);
        log.info("Department ID {} status set to {}", id, isActive);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepartmentResponse> getDepartmentsSortedByHeadcount() {
        List<Object[]> results = departmentRepository.findDepartmentsSortedByHeadcount();
        return results.stream()
                .map(row -> {
                    Department dept = (Department) row[0]; // mapped via native
                    // For native queries, map manually
                    return DepartmentResponse.builder()
                            .id(Long.parseLong(row[0].toString()))
                            .name(row[1].toString())
                            .code(row[2].toString())
                            .employeeCount(Integer.parseInt(row[3].toString()))
                            .build();
                })
                .collect(Collectors.toList());
    }

    private DepartmentResponse mapToResponse(Department dept) {
        return DepartmentResponse.builder()
                .id(dept.getId())
                .name(dept.getName())
                .code(dept.getCode())
                .description(dept.getDescription())
                .location(dept.getLocation())
                .budget(dept.getBudget())
                .isActive(dept.getIsActive())
                .employeeCount(dept.getEmployees() != null ? dept.getEmployees().size() : 0)
                .createdAt(dept.getCreatedAt())
                .updatedAt(dept.getUpdatedAt())
                .build();
    }
}
