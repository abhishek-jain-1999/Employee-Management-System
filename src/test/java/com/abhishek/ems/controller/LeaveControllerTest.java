package com.abhishek.ems.controller;

import com.abhishek.ems.config.SecurityConfig;
import com.abhishek.ems.dto.LeaveRequestDTO;
import com.abhishek.ems.dto.LeaveStatusUpdateDTO;
import com.abhishek.ems.enums.LeaveStatus;
import com.abhishek.ems.service.LeaveRequestService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LeaveController.class)
@Import(SecurityConfig.class)
@AutoConfigureMockMvc
class LeaveControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private LeaveRequestService leaveRequestService;

    @Test
    @WithMockUser
    void submitLeaveRequest_ShouldReturnCreated() throws Exception {
        LeaveRequestDTO dto = new LeaveRequestDTO();
        dto.setStartDate(LocalDate.now().plusDays(1));
        dto.setEndDate(LocalDate.now().plusDays(3));
        dto.setReason("Sick");

        LeaveRequestDTO created = new LeaveRequestDTO();
        created.setId(1L);
        created.setStatus(LeaveStatus.PENDING);

        when(leaveRequestService.submitLeaveRequest(eq(1L), any(LeaveRequestDTO.class))).thenReturn(created);

        mockMvc.perform(post("/api/leaves")
                .param("employeeId", "1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(1));
    }

    @Test
    @WithMockUser
    void getEmployeeLeaves_ShouldReturnList() throws Exception {
        LeaveRequestDTO dto = new LeaveRequestDTO();
        dto.setId(1L);

        when(leaveRequestService.getEmployeeLeaves(1L)).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/leaves/employee/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(1));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateLeaveStatus_AsAdmin_ShouldUpdate() throws Exception {
        LeaveStatusUpdateDTO dto = new LeaveStatusUpdateDTO();
        dto.setStatus(LeaveStatus.APPROVED);

        LeaveRequestDTO updated = new LeaveRequestDTO();
        updated.setId(1L);
        updated.setStatus(LeaveStatus.APPROVED);

        when(leaveRequestService.updateLeaveStatus(eq(1L), any(LeaveStatusUpdateDTO.class))).thenReturn(updated);

        mockMvc.perform(put("/api/leaves/1/status")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("APPROVED"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void updateLeaveStatus_AsUser_ShouldBeForbidden() throws Exception {
        LeaveStatusUpdateDTO dto = new LeaveStatusUpdateDTO();
        dto.setStatus(LeaveStatus.APPROVED);

        mockMvc.perform(put("/api/leaves/1/status")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isForbidden());
    }
}
