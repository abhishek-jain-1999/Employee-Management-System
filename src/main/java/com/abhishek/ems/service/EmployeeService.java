package com.abhishek.ems.service;

import com.abhishek.ems.dto.EmployeeDTO;
import com.abhishek.ems.dto.event.NewEmployeeEvent;
import com.abhishek.ems.entity.Department;
import com.abhishek.ems.entity.Employee;
import com.abhishek.ems.exception.DuplicateResourceException;
import com.abhishek.ems.exception.ResourceNotFoundException;
import com.abhishek.ems.notification.NotificationMessageBuilder;
import com.abhishek.ems.repository.DepartmentRepository;
import com.abhishek.ems.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final NotificationProducer notificationProducer;
    private final NotificationMessageBuilder messageBuilder;

    public Page<EmployeeDTO> getAllEmployees(Pageable pageable) {
        log.debug("Fetching employees with pagination: {}", pageable);
        return employeeRepository.findAll(pageable)
                .map(this::convertToDTO);
    }

    public Page<EmployeeDTO> getEmployeesByDepartment(Long departmentId, Pageable pageable) {
        log.debug("Fetching employees for department: {}", departmentId);

        if (!departmentRepository.existsById(departmentId)) {
            throw new ResourceNotFoundException("Department not found with id: " + departmentId);
        }

        return employeeRepository.findByDepartmentId(departmentId, pageable)
                .map(this::convertToDTO);
    }

    @Cacheable(value = "employees", key = "#id")
    public EmployeeDTO getEmployeeById(Long id) {
        log.debug("Fetching employee with id: {}", id);
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
        return convertToDTO(employee);
    }

    @Transactional
    @CacheEvict(value = "employees", allEntries = true)
    public EmployeeDTO createEmployee(EmployeeDTO dto) {
        log.debug("Creating new employee: {}", dto.getEmail());

        if (employeeRepository.existsByEmail(dto.getEmail())) {
            throw new DuplicateResourceException("Employee already exists with email: " + dto.getEmail());
        }

        Department department = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("Department not found with id: " + dto.getDepartmentId()));

        Employee employee = new Employee();
        employee.setFullName(dto.getFullName());
        employee.setEmail(dto.getEmail());
        employee.setDepartment(department);
        employee.setSalary(dto.getSalary());
        employee.setJoiningDate(dto.getJoiningDate());

        Employee saved = employeeRepository.save(employee);
        log.info("Employee created successfully with id: {}", saved.getId());

        // Publish new employee event
        try {
            String subject = messageBuilder.buildWelcomeEmailSubject();
            String content = messageBuilder.buildWelcomeEmailBody(
                    saved.getFullName(),
                    saved.getId(),
                    saved.getDepartment().getName(),
                    saved.getEmail());

            NewEmployeeEvent event = new NewEmployeeEvent(
                    saved.getId(),
                    saved.getFullName(),
                    saved.getEmail(),
                    saved.getDepartment().getName(),
                    subject,
                    content,
                    LocalDateTime.now());
            notificationProducer.publishNewEmployeeEvent(event);
        } catch (Exception e) {
            log.error("Failed to publish new employee event", e);
        }

        return convertToDTO(saved);
    }

    @Transactional
    @CacheEvict(value = "employees", key = "#id")
    public EmployeeDTO updateEmployee(Long id, EmployeeDTO dto) {
        log.debug("Updating employee with id: {}", id);

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));

        if (!employee.getEmail().equals(dto.getEmail()) && employeeRepository.existsByEmail(dto.getEmail())) {
            throw new DuplicateResourceException("Email already in use: " + dto.getEmail());
        }

        Department department = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("Department not found with id: " + dto.getDepartmentId()));

        employee.setFullName(dto.getFullName());
        employee.setEmail(dto.getEmail());
        employee.setDepartment(department);
        employee.setSalary(dto.getSalary());
        employee.setJoiningDate(dto.getJoiningDate());

        Employee updated = employeeRepository.save(employee);
        log.info("Employee updated successfully with id: {}", updated.getId());

        return convertToDTO(updated);
    }

    @Transactional
    @CacheEvict(value = "employees", key = "#id")
    public void deleteEmployee(Long id) {
        log.debug("Soft deleting employee with id: {}", id);

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));

        employeeRepository.delete(employee);

        log.info("Employee soft deleted successfully with id: {}", id);
    }

    private EmployeeDTO convertToDTO(Employee employee) {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setId(employee.getId());
        dto.setFullName(employee.getFullName());
        dto.setEmail(employee.getEmail());
        dto.setDepartmentId(employee.getDepartment().getId());
        dto.setDepartmentName(employee.getDepartment().getName());
        dto.setSalary(employee.getSalary());
        dto.setJoiningDate(employee.getJoiningDate());
        return dto;
    }
}
