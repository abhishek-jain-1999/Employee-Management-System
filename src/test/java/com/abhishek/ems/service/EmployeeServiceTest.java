package com.abhishek.ems.service;

import com.abhishek.ems.dto.EmployeeDTO;
import com.abhishek.ems.entity.Department;
import com.abhishek.ems.entity.Employee;
import com.abhishek.ems.exception.DuplicateResourceException;
import com.abhishek.ems.exception.ResourceNotFoundException;
import com.abhishek.ems.repository.DepartmentRepository;
import com.abhishek.ems.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private NotificationProducer notificationProducer;

    @Mock
    private com.abhishek.ems.notification.NotificationMessageBuilder messageBuilder;

    @InjectMocks
    private EmployeeService employeeService;

    private Employee employee;
    private Department department;

    @BeforeEach
    void setUp() {
        department = new Department();
        department.setId(1L);
        department.setName("Engineering");

        employee = new Employee();
        employee.setId(1L);
        employee.setFullName("John Doe");
        employee.setEmail("john@example.com");
        employee.setDepartment(department);
        employee.setSalary(new BigDecimal("80000"));
        employee.setJoiningDate(LocalDate.of(2023, 1, 1));
    }

    @Test
    void getAllEmployees_ShouldReturnPagedEmployees() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Employee> page = new PageImpl<>(Collections.singletonList(employee));

        when(employeeRepository.findAll(pageable)).thenReturn(page);

        Page<EmployeeDTO> result = employeeService.getAllEmployees(pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("John Doe", result.getContent().getFirst().getFullName());
    }

    @Test
    void getEmployeeById_WhenExists_ShouldReturnEmployee() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        EmployeeDTO result = employeeService.getEmployeeById(1L);

        assertNotNull(result);
        assertEquals("John Doe", result.getFullName());
        assertEquals("john@example.com", result.getEmail());
    }

    @Test
    void createEmployee_WhenValid_ShouldCreateAndPublishEvent() {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setFullName("Jane Smith");
        dto.setEmail("jane@example.com");
        dto.setDepartmentId(1L);
        dto.setSalary(new BigDecimal("90000"));
        dto.setJoiningDate(LocalDate.now());

        when(employeeRepository.existsByEmail("jane@example.com")).thenReturn(false);
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));
        when(employeeRepository.save(any(Employee.class))).thenReturn(employee);

        when(messageBuilder.buildWelcomeEmailSubject()).thenReturn("Subject");
        when(messageBuilder.buildWelcomeEmailBody(any(), any(), any(), any())).thenReturn("Body");

        EmployeeDTO result = employeeService.createEmployee(dto);

        assertNotNull(result);
        verify(employeeRepository, times(1)).save(any(Employee.class));
        verify(notificationProducer, times(1)).publishNewEmployeeEvent(any());
    }

    @Test
    void createEmployee_WhenDuplicateEmail_ShouldThrowException() {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setEmail("john@example.com");

        when(employeeRepository.existsByEmail("john@example.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> employeeService.createEmployee(dto));
    }

    @Test
    void deleteEmployee_ShouldCallDelete() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        employeeService.deleteEmployee(1L);

        verify(employeeRepository, times(1)).delete(any(Employee.class));
    }

    @Test
    void getEmployeeById_WhenNotFound_ShouldThrowException() {
        when(employeeRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> employeeService.getEmployeeById(999L));
    }

    @Test
    void updateEmployee_WhenEmployeeNotFound_ShouldThrowException() {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setEmail("test@example.com");
        dto.setFullName("Test User");
        dto.setDepartmentId(1L);
        dto.setSalary(new BigDecimal("50000"));
        dto.setJoiningDate(LocalDate.now());

        when(employeeRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> employeeService.updateEmployee(999L, dto));
    }

    @Test
    void updateEmployee_WhenEmailAlreadyExists_ShouldThrowException() {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setEmail("existing@example.com");
        dto.setFullName("Test User");
        dto.setDepartmentId(1L);
        dto.setSalary(new BigDecimal("50000"));
        dto.setJoiningDate(LocalDate.now());

        Employee existingEmployee = new Employee();
        existingEmployee.setId(1L);
        existingEmployee.setEmail("john@example.com");

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(existingEmployee));
        when(employeeRepository.existsByEmail("existing@example.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> employeeService.updateEmployee(1L, dto));
    }

    @Test
    void createEmployee_WhenDepartmentNotFound_ShouldThrowException() {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setEmail("new@example.com");
        dto.setFullName("New Employee");
        dto.setDepartmentId(999L);
        dto.setSalary(new BigDecimal("50000"));
        dto.setJoiningDate(LocalDate.now());

        when(employeeRepository.existsByEmail(anyString())).thenReturn(false);
        when(departmentRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> employeeService.createEmployee(dto));
    }

    @Test
    void deleteEmployee_WhenEmployeeNotFound_ShouldThrowException() {
        when(employeeRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> employeeService.deleteEmployee(999L));
    }

    @Test
    void getEmployeesByDepartment_WhenDepartmentNotFound_ShouldThrowException() {
        Pageable pageable = PageRequest.of(0, 10);
        when(departmentRepository.existsById(999L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> employeeService.getEmployeesByDepartment(999L, pageable));
    }

    @Test
    void getEmployeesByDepartment_WhenDepartmentExists_ShouldReturnEmployees() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Employee> page = new PageImpl<>(Collections.singletonList(employee));

        when(departmentRepository.existsById(1L)).thenReturn(true);
        when(employeeRepository.findByDepartmentId(1L, pageable)).thenReturn(page);

        Page<EmployeeDTO> result = employeeService.getEmployeesByDepartment(1L, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(departmentRepository).existsById(1L);
        verify(employeeRepository).findByDepartmentId(1L, pageable);
    }

    @Test
    void createEmployee_WhenEventPublishingFails_ShouldStillCreateEmployee() {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setFullName("Jane Smith");
        dto.setEmail("jane@example.com");
        dto.setDepartmentId(1L);
        dto.setSalary(new BigDecimal("90000"));
        dto.setJoiningDate(LocalDate.now());

        when(employeeRepository.existsByEmail("jane@example.com")).thenReturn(false);
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));
        when(employeeRepository.save(any(Employee.class))).thenReturn(employee);

        when(messageBuilder.buildWelcomeEmailSubject()).thenReturn("Subject");
        when(messageBuilder.buildWelcomeEmailBody(any(), any(), any(), any())).thenReturn("Body");

        doThrow(new RuntimeException("RabbitMQ connection failed")).when(notificationProducer)
                .publishNewEmployeeEvent(any());

        EmployeeDTO result = employeeService.createEmployee(dto);

        assertNotNull(result);
        verify(employeeRepository, times(1)).save(any(Employee.class));
        verify(notificationProducer, times(1)).publishNewEmployeeEvent(any());
    }

    @Test
    void updateEmployee_WhenEmailNotChanged_ShouldUpdateSuccessfully() {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setEmail("john@example.com"); // Same email
        dto.setFullName("John Updated");
        dto.setDepartmentId(1L);
        dto.setSalary(new BigDecimal("85000"));
        dto.setJoiningDate(LocalDate.now());

        Employee existingEmployee = new Employee();
        existingEmployee.setId(1L);
        existingEmployee.setEmail("john@example.com");
        existingEmployee.setDepartment(department);

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(existingEmployee));
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));
        when(employeeRepository.save(any(Employee.class))).thenReturn(existingEmployee);

        EmployeeDTO result = employeeService.updateEmployee(1L, dto);

        assertNotNull(result);
        verify(employeeRepository).save(any(Employee.class));
        verify(employeeRepository, never()).existsByEmail(anyString()); // Should not check email since it's the same
    }

    @Test
    void updateEmployee_WhenDepartmentNotFound_ShouldThrowException() {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setEmail("john@example.com");
        dto.setFullName("John Updated");
        dto.setDepartmentId(999L);
        dto.setSalary(new BigDecimal("85000"));
        dto.setJoiningDate(LocalDate.now());

        Employee existingEmployee = new Employee();
        existingEmployee.setId(1L);
        existingEmployee.setEmail("john@example.com");

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(existingEmployee));
        when(departmentRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> employeeService.updateEmployee(1L, dto));
    }
}
