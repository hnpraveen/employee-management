package com.example.employee.controller;

import com.example.employee.dto.ApiResponse;
import com.example.employee.dto.DepartmentRequest;
import com.example.employee.dto.DepartmentResponse;
import com.example.employee.dto.PageResponse;
import com.example.employee.model.Department;
import com.example.employee.service.DepartmentService;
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
@RequestMapping("/v1/departments")
@RequiredArgsConstructor
@Slf4j
public class DepartmentController {

    private final DepartmentService departmentService;

    // ── POST /v1/departments ─────────────────────────────────────────────────

    @PostMapping
    public ResponseEntity<ApiResponse<DepartmentResponse>> createDepartment(
            @Valid @RequestBody DepartmentRequest request) {
        log.info("POST /v1/departments - Creating: {}", request.getCode());
        DepartmentResponse response = departmentService.createDepartment(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Department created successfully", response));
    }

    // ── GET /v1/departments ──────────────────────────────────────────────────

    @GetMapping
    public ResponseEntity<ApiResponse<List<DepartmentResponse>>> getAllDepartments() {
        return ResponseEntity.ok(
                ApiResponse.success(departmentService.getAllDepartments()));
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<DepartmentResponse>>> getActiveDepartments() {
        return ResponseEntity.ok(
                ApiResponse.success(departmentService.getAllActiveDepartments()));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResponse<DepartmentResponse>>> searchDepartments(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
        return ResponseEntity.ok(
                ApiResponse.success(departmentService.searchDepartments(keyword, pageable)));
    }

    @GetMapping("/headcount")
    public ResponseEntity<ApiResponse<List<DepartmentResponse>>> getDeptsByHeadcount() {
        return ResponseEntity.ok(
                ApiResponse.success(departmentService.getDepartmentsSortedByHeadcount()));
    }

    // ── GET /v1/departments/{id} ─────────────────────────────────────────────

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DepartmentResponse>> getDepartmentById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                ApiResponse.success(departmentService.getDepartmentById(id)));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<ApiResponse<DepartmentResponse>> getDepartmentByCode(
            @PathVariable String code) {
        return ResponseEntity.ok(
                ApiResponse.success(departmentService.getDepartmentByCode(code)));
    }

    @GetMapping("/{id}/with-employees")
    public ResponseEntity<ApiResponse<DepartmentResponse>> getDeptWithEmployees(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                ApiResponse.success(departmentService.getDepartmentWithEmployees(id)));
    }

    // ── PUT /v1/departments/{id} ─────────────────────────────────────────────

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<DepartmentResponse>> updateDepartment(
            @PathVariable Long id,
            @Valid @RequestBody Department request) {
        log.info("PUT /v1/departments/{}", id);
        DepartmentResponse response = departmentService.updateDepartment(id, request);
        return ResponseEntity.ok(
                ApiResponse.success("Department updated successfully", response));
    }

    @PatchMapping("/{id}/budget")
    public ResponseEntity<ApiResponse<DepartmentResponse>> updateBudget(
            @PathVariable Long id,
            @RequestBody Map<String, Double> body) {
        Double budget = body.get("budget");
        if (budget == null) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("'budget' field is required"));
        }
        return ResponseEntity.ok(
                ApiResponse.success("Budget updated", departmentService.updateBudget(id, budget)));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<Void>> toggleStatus(
            @PathVariable Long id,
            @RequestParam boolean isActive) {
        departmentService.toggleDepartmentStatus(id, isActive);
        return ResponseEntity.ok(
                ApiResponse.success("Department status updated to: " + isActive, null));
    }

    // ── DELETE /v1/departments/{id} ──────────────────────────────────────────

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteDepartment(@PathVariable Long id) {
        log.info("DELETE /v1/departments/{}", id);
        departmentService.deleteDepartment(id);
        return ResponseEntity.ok(
                ApiResponse.success("Department deleted successfully", null));
    }
}
