package com.abhishek.ems.service;

import com.abhishek.ems.dto.DepartmentDTO;
import com.abhishek.ems.entity.Department;
import com.abhishek.ems.exception.DuplicateResourceException;
import com.abhishek.ems.exception.ResourceNotFoundException;
import com.abhishek.ems.repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class DepartmentService {

    private final DepartmentRepository departmentRepository;

    @Cacheable(value = "departments")
    public List<DepartmentDTO> getAllDepartments() {
        log.debug("Fetching all active departments");
        return departmentRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public DepartmentDTO getDepartmentById(Long id) {
        log.debug("Fetching department with id: {}", id);
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + id));
        return convertToDTO(department);
    }

    @Transactional
    @CacheEvict(value = "departments", allEntries = true)
    public DepartmentDTO createDepartment(DepartmentDTO dto) {
        log.debug("Creating new department: {}", dto.getName());

        if (departmentRepository.existsByName(dto.getName())) {
            throw new DuplicateResourceException("Department already exists with name: " + dto.getName());
        }

        Department department = new Department();
        department.setName(dto.getName());
        department.setLocation(dto.getLocation());

        Department saved = departmentRepository.save(department);
        log.info("Department created successfully with id: {}", saved.getId());

        return convertToDTO(saved);
    }

    private DepartmentDTO convertToDTO(Department department) {
        DepartmentDTO dto = new DepartmentDTO();
        dto.setId(department.getId());
        dto.setName(department.getName());
        dto.setLocation(department.getLocation());
        return dto;
    }
}
