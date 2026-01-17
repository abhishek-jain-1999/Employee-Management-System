package com.abhishek.ems.repository;

import com.abhishek.ems.entity.Department;
import com.abhishek.ems.entity.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class EmployeeRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private EmployeeRepository employeeRepository;

    private Department department;
    private Employee activeEmployee;
    private Employee deletedEmployee;

    @BeforeEach
    void setUp() {
        department = new Department();
        department.setName("Engineering");
        department.setLocation("Bangalore");
        department.setCreatedBy("ADMIN");
        department.setUpdatedBy("ADMIN");
        department.setCreatedAt(java.time.LocalDateTime.now());
        department.setUpdatedAt(java.time.LocalDateTime.now());
        entityManager.persist(department);

        activeEmployee = new Employee();
        activeEmployee.setFullName("John Active");
        activeEmployee.setEmail("active@example.com");
        activeEmployee.setDepartment(department);
        activeEmployee.setSalary(new BigDecimal("50000"));
        activeEmployee.setJoiningDate(LocalDate.now());
        activeEmployee.setCreatedBy("ADMIN");
        activeEmployee.setUpdatedBy("ADMIN");
        activeEmployee.setCreatedAt(java.time.LocalDateTime.now());
        activeEmployee.setUpdatedAt(java.time.LocalDateTime.now());
        entityManager.persist(activeEmployee);

        deletedEmployee = new Employee();
        deletedEmployee.setFullName("Jane Deleted");
        deletedEmployee.setEmail("deleted@example.com");
        deletedEmployee.setDepartment(department);
        deletedEmployee.setSalary(new BigDecimal("60000"));
        deletedEmployee.setJoiningDate(LocalDate.now());
        deletedEmployee.setCreatedBy("ADMIN");
        deletedEmployee.setUpdatedBy("ADMIN");
        deletedEmployee.setCreatedAt(java.time.LocalDateTime.now());
        deletedEmployee.setUpdatedAt(java.time.LocalDateTime.now());
        deletedEmployee.setDeleted(true);
        deletedEmployee.setDeletedAt(java.time.LocalDateTime.now());
        entityManager.persist(deletedEmployee);

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void findByEmail_ShouldOnlyReturnActiveEmployee() {
        // Test active employee
        Optional<Employee> foundActive = employeeRepository.findByEmail("active@example.com");
        assertThat(foundActive).isPresent();
        assertThat(foundActive.get().getFullName()).isEqualTo("John Active");

        // Test soft-deleted employee - should not be found due to @SQLRestriction
        Optional<Employee> foundDeleted = employeeRepository.findByEmail("deleted@example.com");
        assertThat(foundDeleted).isEmpty();
    }

    @Test
    void existsByEmail_ShouldIgnoredDeletedEmployee() {
        // True for active
        assertThat(employeeRepository.existsByEmail("active@example.com")).isTrue();

        // False for deleted
        assertThat(employeeRepository.existsByEmail("deleted@example.com")).isFalse();
    }

    @Test
    void findByDepartmentId_ShouldOnlyReturnActiveEmployees() {
        Page<Employee> employees = employeeRepository.findByDepartmentId(department.getId(), PageRequest.of(0, 10));

        assertThat(employees.getContent()).hasSize(1);
        assertThat(employees.getContent().getFirst().getFullName()).isEqualTo("John Active");
    }

    @Test
    void delete_ShouldPerformSoftDelete() {
        // Before delete
        assertThat(employeeRepository.existsById(activeEmployee.getId())).isTrue();

        // Act - This should trigger @SQLDelete
        employeeRepository.delete(activeEmployee);
        entityManager.flush();
        entityManager.clear();

        // After delete - should be filtered out by @SQLRestriction
        assertThat(employeeRepository.existsById(activeEmployee.getId())).isFalse();
    }
}
