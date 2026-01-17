package com.abhishek.ems.controller;

import com.abhishek.ems.config.SecurityConfig;
import com.abhishek.ems.dto.DepartmentDTO;
import com.abhishek.ems.dto.EmployeeDTO;
import com.abhishek.ems.service.DepartmentService;
import com.abhishek.ems.service.EmployeeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@WebMvcTest(DepartmentController.class)
@Import(SecurityConfig.class)
@AutoConfigureMockMvc
class DepartmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private DepartmentService departmentService;

    @MockitoBean
    private EmployeeService employeeService;

    @Test
    @WithMockUser
    void getAllDepartments_ShouldReturnList() throws Exception {
        DepartmentDTO dto = new DepartmentDTO();
        dto.setId(1L);
        dto.setName("IT");

        when(departmentService.getAllDepartments()).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/departments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].name").value("IT"));
    }

    @Test
    @WithMockUser
    void getDepartmentById_ShouldReturnDepartment() throws Exception {
        DepartmentDTO dto = new DepartmentDTO();
        dto.setId(1L);
        dto.setName("IT");

        when(departmentService.getDepartmentById(1L)).thenReturn(dto);

        mockMvc.perform(get("/api/departments/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("IT"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createDepartment_AsAdmin_ShouldCreate() throws Exception {
        DepartmentDTO dto = new DepartmentDTO();
        dto.setName("HR");
        dto.setLocation("Office");

        DepartmentDTO created = new DepartmentDTO();
        created.setId(2L);
        created.setName("HR");
        created.setLocation("Office");

        when(departmentService.createDepartment(any(DepartmentDTO.class))).thenReturn(created);

        mockMvc.perform(post("/api/departments")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(2));
    }

    @Test
    @WithMockUser(roles = "USER")
    void createDepartment_AsUser_ShouldBeForbidden() throws Exception {
        DepartmentDTO dto = new DepartmentDTO();
        dto.setName("HR");

        mockMvc.perform(post("/api/departments")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser
    void getDepartmentEmployees_ShouldReturnPage() throws Exception {
        EmployeeDTO emp = new EmployeeDTO();
        emp.setId(1L);
        emp.setFullName("John");

        Page<EmployeeDTO> page = new PageImpl<>(List.of(emp));

        when(employeeService.getEmployeesByDepartment(eq(1L), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/departments/1/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].fullName").value("John"));
    }
}
