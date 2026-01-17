package com.abhishek.ems.config;

import com.abhishek.ems.entity.Department;
import com.abhishek.ems.entity.Employee;
import com.abhishek.ems.entity.User;
import com.abhishek.ems.enums.UserRole;
import com.abhishek.ems.repository.DepartmentRepository;
import com.abhishek.ems.repository.EmployeeRepository;
import com.abhishek.ems.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        initializeDefaultUsers();
        initializeSampleData();
    }

    private void initializeDefaultUsers() {
        if (userRepository.count() == 0) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(UserRole.ADMIN);
            admin.setEnabled(true);
            userRepository.save(admin);

            log.info("Default ADMIN user created: admin/admin123");

            User normalUser = new User();
            normalUser.setUsername("user");
            normalUser.setPassword(passwordEncoder.encode("user123"));
            normalUser.setRole(UserRole.USER);
            normalUser.setEnabled(true);
            userRepository.save(normalUser);

            log.info("Default USER created: user/user123");
        }
    }

    private void initializeSampleData() {
        if (departmentRepository.count() == 0) {
            Department engineering = new Department();
            engineering.setName("Engineering");
            engineering.setLocation("Bangalore");
            departmentRepository.save(engineering);

            Department hr = new Department();
            hr.setName("Human Resources");
            hr.setLocation("Mumbai");
            departmentRepository.save(hr);

            log.info("Sample departments created");

            if (employeeRepository.count() == 0) {
                Employee emp1 = new Employee();
                emp1.setFullName("John Doe");
                emp1.setEmail("john.doe@example.com");
                emp1.setDepartment(engineering);
                emp1.setSalary(new BigDecimal("85000.00"));
                emp1.setJoiningDate(LocalDate.of(2023, 1, 15));
                employeeRepository.save(emp1);

                Employee emp2 = new Employee();
                emp2.setFullName("Jane Smith");
                emp2.setEmail("jane.smith@example.com");
                emp2.setDepartment(hr);
                emp2.setSalary(new BigDecimal("75000.00"));
                emp2.setJoiningDate(LocalDate.of(2023, 6, 10));
                employeeRepository.save(emp2);

                log.info("Sample employees created");

                User userAccount = userRepository.findByUsername("user").orElse(null);
                if (userAccount != null) {
                    userAccount.setEmployee(emp2);
                    userRepository.save(userAccount);
                    log.info("Linked 'user' account to Jane Smith employee record");
                }
            }
        }
    }
}
