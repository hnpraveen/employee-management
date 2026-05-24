package com.example.employee.service.impl;

import com.example.employee.dto.EmployeeRequest;
import com.example.employee.model.Employee;
import com.example.employee.dto.EmployeeResponse;
import com.example.employee.dto.PageResponse;
import com.example.employee.model.Department;
import com.example.employee.EmployeeStatusEnum;
import com.example.employee.exception.BusinessException;
import com.example.employee.exception.DuplicateResourceException;
import com.example.employee.exception.ResourceNotFoundException;
import com.example.employee.repository.DepartmentRepository;
import com.example.employee.repository.EmployeeRepository;
import com.example.employee.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    @Override
    public EmployeeResponse createEmployee(EmployeeRequest request) {
        log.info("Creating employee: {} {}", request.getFirstName(), request.getLastName());

        if (employeeRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException(
                    "Employee with email '" + request.getEmail() + "' already exists");
        }
        if (employeeRepository.existsByEmployeeCode(request.getEmployeeCode())) {
            throw new DuplicateResourceException(
                    "Employee with code '" + request.getEmployeeCode() + "' already exists");
        }

        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Department", request.getDepartmentId()));

        if (!department.getIsActive()) {
            throw new BusinessException("Cannot assign employee to inactive department");
        }

        Employee manager = null;
        if (request.getManagerId() != null) {
            manager = employeeRepository.findById(request.getManagerId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Manager", request.getManagerId()));
        }

        Employee employee = Employee.builder()
                .employeeCode(request.getEmployeeCode())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .designation(request.getDesignation())
                .salary(request.getSalary())
                .dateOfBirth(request.getDateOfBirth())
                .dateOfJoining(request.getDateOfJoining())
                .address(request.getAddress())
                .city(request.getCity())
                .status(request.getStatus() != null ? request.getStatus() : EmployeeStatusEnum.ACTIVE)
                .department(department)
                .manager(manager)
                .build();

        Employee saved = employeeRepository.save(employee);
        log.info("Employee created with ID: {}", saved.getId());
        return mapToResponse(saved);
    }

    @Override
    public EmployeeResponse createEmployee(Employee request) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeById(Long id) {
        Employee emp = employeeRepository.findByIdWithDepartment(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", id));
        return mapToResponse(emp);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeByCode(String code) {
        Employee emp = employeeRepository.findByEmployeeCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "code", code));
        return mapToResponse(emp);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeWithDetails(Long id) {
        Employee emp = employeeRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", id));
        return mapToResponse(emp);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponse> getAllEmployees() {
        return employeeRepository.findAll(Sort.by("firstName"))
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<EmployeeResponse> searchEmployees(String keyword, Pageable pageable) {
        Page<EmployeeResponse> page = employeeRepository
                .searchEmployees(keyword, pageable)
                .map(this::mapToResponse);
        return PageResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponse> getEmployeesByDepartment(Long departmentId) {
        departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department", departmentId));
        return employeeRepository.findByDepartmentId(departmentId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<EmployeeResponse> getEmployeesByDepartmentPaged(Long deptId, Pageable pageable) {
        Page<EmployeeResponse> page = employeeRepository
                .findByDepartmentId(deptId, pageable)
                .map(this::mapToResponse);
        return PageResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponse> getEmployeesByStatus(EmployeeStatusEnum status) {
        return employeeRepository.findByStatus(status)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponse> getEmployeesByManager(Long managerId) {
        return employeeRepository.findByManagerId(managerId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponse> getTopEarners(int limit) {
        Pageable pageable = PageRequest.of(0, limit, Sort.by("salary").descending());
        return employeeRepository.findTopEarners(pageable)
                .getContent()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponse> getEmployeesByJoiningDateRange(LocalDate start, LocalDate end) {
        if (start.isAfter(end)) {
            throw new BusinessException("Start date must be before end date");
        }
        return employeeRepository.findByJoiningDateBetween(start, end)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponse> getEmployeesBySalaryRange(Double min, Double max) {
        if (min > max) {
            throw new BusinessException("Min salary must be less than max salary");
        }
        return employeeRepository.findBySalaryRange(min, max)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Double> getAvgSalaryPerDepartment() {
        List<Object[]> results = employeeRepository.findAvgSalaryPerDepartment();
        Map<String, Double> map = new LinkedHashMap<>();
        for (Object[] row : results) {
            map.put((String) row[0], (Double) row[1]);
        }
        return map;
    }

    @Override
    public EmployeeResponse updateEmployee(Long id, Employee request) {
        return null;
    }

    @Override
    public EmployeeResponse updateEmployee(Long id, EmployeeRequest request) {
        log.info("Updating employee ID: {}", id);

        Employee emp = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", id));

        // Email uniqueness check (excluding self)
        if (!emp.getEmail().equalsIgnoreCase(request.getEmail()) &&
                employeeRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException(
                    "Email '" + request.getEmail() + "' is already in use");
        }

        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Department", request.getDepartmentId()));

        Employee manager = null;
        if (request.getManagerId() != null) {
            if (request.getManagerId().equals(id)) {
                throw new BusinessException("An employee cannot be their own manager");
            }
            manager = employeeRepository.findById(request.getManagerId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Manager", request.getManagerId()));
        }

        emp.setFirstName(request.getFirstName());
        emp.setLastName(request.getLastName());
        emp.setEmail(request.getEmail());
        emp.setPhone(request.getPhone());
        emp.setDesignation(request.getDesignation());
        emp.setSalary(request.getSalary());
        emp.setDateOfBirth(request.getDateOfBirth());
        emp.setDateOfJoining(request.getDateOfJoining());
        emp.setAddress(request.getAddress());
        emp.setCity(request.getCity());
        emp.setStatus(request.getStatus() != null ? request.getStatus() : emp.getStatus());
        emp.setDepartment(department);
        emp.setManager(manager);

        Employee updated = employeeRepository.save(emp);
        log.info("Employee ID {} updated", id);
        return mapToResponse(updated);
    }

    @Override
    public EmployeeResponse updateStatus(Long id, EmployeeStatusEnum status) {
        employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", id));
        employeeRepository.updateStatus(id, status);
        return getEmployeeById(id);
    }

    @Override
    public EmployeeResponse updateSalary(Long id, Double salary) {
        if (salary <= 0) throw new BusinessException("Salary must be positive");
        employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", id));
        employeeRepository.updateSalary(id, salary);
        return getEmployeeById(id);
    }

    @Override
    public EmployeeResponse transferDepartment(Long employeeId, Long newDepartmentId) {
        employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", employeeId));
        Department dept = departmentRepository.findById(newDepartmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department", newDepartmentId));
        if (!dept.getIsActive()) {
            throw new BusinessException("Target department is not active");
        }
        employeeRepository.transferDepartment(employeeId, newDepartmentId);
        log.info("Employee {} transferred to department {}", employeeId, newDepartmentId);
        return getEmployeeById(employeeId);
    }

    @Override
    public void deleteEmployee(Long id) {
        Employee emp = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", id));

        if (emp.getStatus() == EmployeeStatusEnum.ACTIVE) {
            throw new BusinessException(
                    "Cannot delete an ACTIVE employee. Terminate them first.");
        }

        // Check if they are a manager of others
        List<Employee> subordinates = employeeRepository.findByManagerId(id);
        if (!subordinates.isEmpty()) {
            throw new BusinessException(
                    "Cannot delete employee — they manage " + subordinates.size() +
                            " employee(s). Reassign subordinates first.");
        }

        employeeRepository.delete(emp);
        log.info("Employee ID {} deleted", id);
    }

    private EmployeeResponse mapToResponse(Employee emp) {
        EmployeeResponse.EmployeeResponseBuilder builder = EmployeeResponse.builder()
                .id(emp.getId())
                .employeeCode(emp.getEmployeeCode())
                .firstName(emp.getFirstName())
                .lastName(emp.getLastName())
                .fullName(emp.getFullName())
                .email(emp.getEmail())
                .phone(emp.getPhone())
                .designation(emp.getDesignation())
                .salary(emp.getSalary())
                .dateOfBirth(emp.getDateOfBirth())
                .dateOfJoining(emp.getDateOfJoining())
                .address(emp.getAddress())
                .city(emp.getCity())
                .status(emp.getStatus())
                .createdAt(emp.getCreatedAt())
                .updatedAt(emp.getUpdatedAt());

        if (emp.getDepartment() != null) {
            builder.departmentId(emp.getDepartment().getId())
                    .departmentName(emp.getDepartment().getName())
                    .departmentCode(emp.getDepartment().getCode());
        }

        if (emp.getManager() != null) {
            builder.managerId(emp.getManager().getId())
                    .managerName(emp.getManager().getFullName());
        }

        return builder.build();
    }
}
