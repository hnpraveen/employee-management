package com.example.employee.repository;

import com.example.employee.model.Department;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {
    Optional<Department> findByCode(String code);

    Optional<Department> findByName(String name);

    boolean existsByCode(String code);

    boolean existsByName(String name);

    List<Department> findByIsActiveTrue();

    List<Department> findByIsActiveFalse();

    List<Department> findByLocation(String location);

  //JPL queries

    // Fetch department with employees (avoids N+1)
    @Query("SELECT d FROM Department d LEFT JOIN FETCH d.employees WHERE d.id = :id")
    Optional<Department> findByIdWithEmployees(@Param("id") Long id);

    // All active departments with employee count
    @Query("SELECT d FROM Department d WHERE d.isActive = true ORDER BY d.name")
    List<Department> findAllActiveDepartments();

    // Search by name or code (case-insensitive)
    @Query("SELECT d FROM Department d WHERE " +
            "LOWER(d.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(d.code) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Department> searchDepartments(@Param("keyword") String keyword, Pageable pageable);

    // Department with employee count
    @Query("SELECT d.id, d.name, d.code, COUNT(e.id) as empCount " +
            "FROM Department d LEFT JOIN d.employees e " +
            "WHERE d.isActive = true " +
            "GROUP BY d.id, d.name, d.code")
    List<Object[]> findDepartmentEmployeeCount();

    //  Native Queries

    @Query(value = "SELECT d.*, COUNT(e.id) as employee_count " +
            "FROM departments d LEFT JOIN employees e ON e.department_id = d.id " +
            "WHERE d.is_active = true " +
            "GROUP BY d.id " +
            "ORDER BY employee_count DESC",
            nativeQuery = true)
    List<Object[]> findDepartmentsSortedByHeadcount();

    // Modifying Queries

    @Modifying
    @Query("UPDATE Department d SET d.isActive = :status WHERE d.id = :id")
    int updateActiveStatus(@Param("id") Long id, @Param("status") Boolean status);

    @Modifying
    @Query("UPDATE Department d SET d.budget = :budget WHERE d.id = :id")
    int updateBudget(@Param("id") Long id, @Param("budget") Double budget);
}
