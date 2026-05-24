package com.example.employee.controller;

import com.example.employee.EmployeeStatusEnum;
import com.example.employee.dto.ApiResponse;
import com.example.employee.dto.EmployeeRequest;
import com.example.employee.dto.EmployeeResponse;
import com.example.employee.dto.PageResponse;
import com.example.employee.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/employee")
@RequiredArgsConstructor
@Slf4j
public class EmployeeController {

    private final EmployeeService employeeService;

    @PostMapping
    public ResponseEntity<ApiResponse<EmployeeResponse>> createEmployee(
            @Valid @RequestBody EmployeeRequest request) {
        log.info("POST /v1/employees - Code: {}", request.getEmployeeCode());
        EmployeeResponse employeeResponse = employeeService.createEmployee(request);
        return ResponseEntity.status(HttpStatus.CREATED).
                body(ApiResponse.success("Employee created successfully", employeeResponse));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<EmployeeResponse>>> getAllEmployees() {
        return ResponseEntity.ok(
                ApiResponse.success(employeeService.getAllEmployees()));

    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResponse<EmployeeResponse>>> searchEmployees(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "firstName") String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
        return ResponseEntity.ok(
                ApiResponse.success(employeeService.searchEmployees(keyword, pageable)));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<EmployeeResponse>>> getByStatus(
            @PathVariable EmployeeStatusEnum status) {
        return ResponseEntity.ok(
                ApiResponse.success(employeeService.getEmployeesByStatus(status))
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeResponse>> getEmployeeById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                ApiResponse.success(employeeService.getEmployeeById(id)));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<ApiResponse<EmployeeResponse>> getEmployeeByCode(
            @PathVariable String code) {
        return ResponseEntity.ok(
                ApiResponse.success(employeeService.getEmployeeByCode(code)));
    }

    @GetMapping("/{id}/details")
    public ResponseEntity<ApiResponse<EmployeeResponse>> getEmployeeWithDetails(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                ApiResponse.success(employeeService.getEmployeeWithDetails(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeResponse>> updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeRequest request) {
        log.info("PUT /v1/employees/{}", id);
        EmployeeResponse response = employeeService.updateEmployee(id, request);
        return ResponseEntity.ok(
                ApiResponse.success("Employee updated successfully", response));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<EmployeeResponse>> updateStatus(
            @PathVariable Long id,
            @RequestParam EmployeeStatusEnum status) {
        return ResponseEntity.ok(
                ApiResponse.success("Status updated", employeeService.updateStatus(id, status)));
    }

    @PatchMapping("/{id}/salary")
    public ResponseEntity<ApiResponse<EmployeeResponse>> updateSalary(
            @PathVariable Long id,
            @RequestBody Map<String, Double> body) {
        Double salary = body.get("salary");
        if (salary == null) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("'salary' field is required"));
        }
        return ResponseEntity.ok(
                ApiResponse.success("Salary updated", employeeService.updateSalary(id, salary)));
    }

    @PatchMapping("/{id}/transfer")
    public ResponseEntity<ApiResponse<EmployeeResponse>> transferDepartment(
            @PathVariable Long id,
            @RequestParam Long deptId) {
        return ResponseEntity.ok(
                ApiResponse.success("Employee transferred",
                        employeeService.transferDepartment(id, deptId)));
    }

    //Delete statement
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteEmployee(@PathVariable Long id) {
        log.info("DELETE /v1/employees/{}", id);
        employeeService.deleteEmployee(id);
        return ResponseEntity.ok(
                ApiResponse.success("Employee deleted successfully", null));
    }
}
