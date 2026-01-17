package com.abhishek.ems.controller;

import com.abhishek.ems.config.SecurityConfig;
import com.abhishek.ems.dto.EmployeeDTO;
import com.abhishek.ems.service.EmployeeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EmployeeController.class)
@Import(SecurityConfig.class)
@AutoConfigureMockMvc
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private EmployeeService employeeService;

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAllEmployees_WithAdminRole_ShouldReturnEmployees() throws Exception {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setId(1L);
        dto.setFullName("John Doe");
        dto.setEmail("john@example.com");

        Page<EmployeeDTO> page = new PageImpl<>(List.of(dto));
        when(employeeService.getAllEmployees(any())).thenReturn(page);

        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].fullName").value("John Doe"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createEmployee_WithValidData_ShouldReturnCreated() throws Exception {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setFullName("Jane Smith");
        dto.setEmail("jane@example.com");
        dto.setDepartmentId(1L);
        dto.setSalary(new BigDecimal("90000"));
        dto.setJoiningDate(LocalDate.now());

        when(employeeService.createEmployee(any())).thenReturn(dto);

        mockMvc.perform(post("/api/employees")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @WithMockUser(roles = "USER")
    void createEmployee_WithUserRole_ShouldBeForbidden() throws Exception {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setFullName("Jane Smith");
        dto.setEmail("jane@example.com");
        dto.setDepartmentId(1L);
        dto.setSalary(new BigDecimal("90000"));
        dto.setJoiningDate(LocalDate.now());

        mockMvc.perform(post("/api/employees")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser
    void getEmployeeById_ShouldReturnEmployee() throws Exception {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setId(1L);
        dto.setFullName("John Doe");

        when(employeeService.getEmployeeById(1L)).thenReturn(dto);

        mockMvc.perform(get("/api/employees/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.fullName").value("John Doe"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateEmployee_AsAdmin_ShouldUpdate() throws Exception {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setFullName("Updated Name");
        dto.setEmail("updated@example.com");
        dto.setDepartmentId(1L);
        dto.setSalary(new BigDecimal("95000"));
        dto.setJoiningDate(LocalDate.now());

        when(employeeService.updateEmployee(eq(1L), any(EmployeeDTO.class))).thenReturn(dto);

        mockMvc.perform(put("/api/employees/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.fullName").value("Updated Name"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteEmployee_AsAdmin_ShouldDelete() throws Exception {
        mockMvc.perform(delete("/api/employees/1")
                .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Employee deleted successfully"));

        verify(employeeService).deleteEmployee(1L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAllEmployees_WithSortingAndPagination_ShouldReturnSortedPage() throws Exception {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setId(1L);
        dto.setFullName("John Doe");

        Page<EmployeeDTO> page = new PageImpl<>(List.of(dto));
        when(employeeService.getAllEmployees(any())).thenReturn(page);

        mockMvc.perform(get("/api/employees")
                .param("page", "0")
                .param("size", "5")
                .param("sortBy", "fullName")
                .param("direction", "DESC"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].fullName").value("John Doe"));
    }
}
