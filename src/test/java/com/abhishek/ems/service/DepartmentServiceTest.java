package com.abhishek.ems.service;

import com.abhishek.ems.dto.DepartmentDTO;
import com.abhishek.ems.entity.Department;
import com.abhishek.ems.exception.DuplicateResourceException;
import com.abhishek.ems.exception.ResourceNotFoundException;
import com.abhishek.ems.repository.DepartmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DepartmentServiceTest {

    @Mock
    private DepartmentRepository departmentRepository;

    @InjectMocks
    private DepartmentService departmentService;

    private Department department;

    @BeforeEach
    void setUp() {
        department = new Department();
        department.setId(1L);
        department.setName("Engineering");
        department.setLocation("Bangalore");
    }

    @Test
    void getAllDepartments_ShouldReturnListOfDepartments() {
        when(departmentRepository.findAll()).thenReturn(Collections.singletonList(department));

        List<DepartmentDTO> result = departmentService.getAllDepartments();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Engineering", result.getFirst().getName());
        verify(departmentRepository, times(1)).findAll();
    }

    @Test
    void getDepartmentById_WhenExists_ShouldReturnDepartment() {
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));

        DepartmentDTO result = departmentService.getDepartmentById(1L);

        assertNotNull(result);
        assertEquals("Engineering", result.getName());
        assertEquals("Bangalore", result.getLocation());
    }

    @Test
    void getDepartmentById_WhenNotExists_ShouldThrowException() {
        when(departmentRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> departmentService.getDepartmentById(999L));
    }

    @Test
    void createDepartment_WhenValid_ShouldCreateSuccessfully() {
        DepartmentDTO dto = new DepartmentDTO(null, "HR", "Mumbai");

        when(departmentRepository.existsByName("HR")).thenReturn(false);
        when(departmentRepository.save(any(Department.class))).thenReturn(department);

        DepartmentDTO result = departmentService.createDepartment(dto);

        assertNotNull(result);
        verify(departmentRepository, times(1)).save(any(Department.class));
    }

    @Test
    void createDepartment_WhenDuplicateName_ShouldThrowException() {
        DepartmentDTO dto = new DepartmentDTO(null, "Engineering", "Delhi");

        when(departmentRepository.existsByName("Engineering")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> departmentService.createDepartment(dto));

        verify(departmentRepository, never()).save(any(Department.class));
    }
}
