package com.example.employee.repository;

import com.example.employee.EmployeeStatusEnum;
import com.example.employee.model.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.*;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    Optional<Employee> findByEmail(String email);

    Optional<Employee> findByEmployeeCode(String employeeCode);

    boolean existsByEmail(String email);

    boolean existsByEmployeeCode(String employeeCode);

    List<Employee> findByStatus(EmployeeStatusEnum status);

    List<Employee> findByDepartmentId(Long departmentId);

    Page<Employee> findByDepartmentId(Long departmentId, Pageable pageable);

    List<Employee> findByDepartmentIdAndStatus(Long departmentId, EmployeeStatusEnum status);

    List<Employee> findByManagerId(Long managerId);

    List<Employee> findByCity(String city);

    List<Employee> findByDesignation(String designation);

    long countByDepartmentId(Long departmentId);

    long countByStatus(EmployeeStatusEnum status);

    //  JPQL Queries

    // Fetch employee with department (avoids N+1)
    @Query("SELECT e FROM Employee e LEFT JOIN FETCH e.department WHERE e.id = :id")
    Optional<Employee> findByIdWithDepartment(@Param("id") Long id);

    // Fetch employee with department and manager
    @Query("SELECT e FROM Employee e " +
            "LEFT JOIN FETCH e.department " +
            "LEFT JOIN FETCH e.manager " +
            "WHERE e.id = :id")
    Optional<Employee> findByIdWithDetails(@Param("id") Long id);

    // Full-text search across name, email, designation
    @Query("SELECT e FROM Employee e WHERE " +
            "LOWER(e.firstName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(e.lastName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(e.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(e.designation) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(e.employeeCode) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Employee> searchEmployees(@Param("keyword") String keyword, Pageable pageable);

    // Employees joined in a date range
    @Query("SELECT e FROM Employee e WHERE e.dateOfJoining BETWEEN :start AND :end")
    List<Employee> findByJoiningDateBetween(@Param("start") LocalDate start,
                                            @Param("end") LocalDate end);

    // Salary range
    @Query("SELECT e FROM Employee e WHERE e.salary BETWEEN :min AND :max ORDER BY e.salary DESC")
    List<Employee> findBySalaryRange(@Param("min") Double min, @Param("max") Double max);

    // Average salary per department
    @Query("SELECT e.department.name, AVG(e.salary) FROM Employee e " +
            "WHERE e.status = 'ACTIVE' " +
            "GROUP BY e.department.name")
    List<Object[]> findAvgSalaryPerDepartment();

    // Top earners
    @Query("SELECT e FROM Employee e WHERE e.status = 'ACTIVE' ORDER BY e.salary DESC")
    Page<Employee> findTopEarners(Pageable pageable);

    // Employees by department code
    @Query("SELECT e FROM Employee e JOIN e.department d WHERE d.code = :deptCode")
    List<Employee> findByDepartmentCode(@Param("deptCode") String deptCode);

    // Native Queries

    @Query(value = "SELECT e.* FROM employees e " +
            "WHERE e.department_id = :deptId AND e.status = 'ACTIVE' " +
            "ORDER BY e.date_of_joining ASC",
            nativeQuery = true)
    List<Employee> findActiveEmployeesByDepartmentNative(@Param("deptId") Long deptId);

    // Modifying Queries

    @Modifying
    @Query("UPDATE Employee e SET e.status = :status WHERE e.id = :id")
    int updateStatus(@Param("id") Long id, @Param("status") EmployeeStatusEnum status);

    @Modifying
    @Query("UPDATE Employee e SET e.salary = :salary WHERE e.id = :id")
    int updateSalary(@Param("id") Long id, @Param("salary") Double salary);

    @Modifying
    @Query("UPDATE Employee e SET e.department.id = :deptId WHERE e.id = :empId")
    int transferDepartment(@Param("empId") Long empId, @Param("deptId") Long deptId);

}