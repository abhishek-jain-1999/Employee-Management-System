package com.abhishek.ems.service;

import com.abhishek.ems.dto.LeaveRequestDTO;
import com.abhishek.ems.dto.LeaveStatusUpdateDTO;
import com.abhishek.ems.dto.event.LeaveStatusChangeEvent;
import com.abhishek.ems.entity.Employee;
import com.abhishek.ems.entity.LeaveRequest;
import com.abhishek.ems.enums.LeaveStatus;
import com.abhishek.ems.exception.InvalidOperationException;
import com.abhishek.ems.exception.ResourceNotFoundException;
import com.abhishek.ems.repository.EmployeeRepository;
import com.abhishek.ems.repository.LeaveRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LeaveRequestServiceTest {

    @Mock
    private LeaveRequestRepository leaveRequestRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private NotificationProducer notificationProducer;

    @Mock
    private com.abhishek.ems.notification.NotificationMessageBuilder messageBuilder;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private LeaveRequestService leaveRequestService;

    private Employee employee;
    private LeaveRequest leaveRequest;

    @BeforeEach
    void setUp() {
        employee = new Employee();
        employee.setId(1L);
        employee.setFullName("John Doe");
        employee.setEmail("john@example.com");

        leaveRequest = new LeaveRequest();
        leaveRequest.setId(1L);
        leaveRequest.setEmployee(employee);
        leaveRequest.setStartDate(LocalDate.now());
        leaveRequest.setEndDate(LocalDate.now().plusDays(2));
        leaveRequest.setStatus(LeaveStatus.PENDING);
        leaveRequest.setReason("Sick leave");
    }

    @Test
    void submitLeaveRequest_WhenValid_ShouldCreateRequest() {
        LeaveRequestDTO dto = new LeaveRequestDTO();
        dto.setStartDate(LocalDate.now());
        dto.setEndDate(LocalDate.now().plusDays(2));
        dto.setReason("Sick leave");

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(leaveRequestRepository.save(any(LeaveRequest.class))).thenReturn(leaveRequest);

        when(messageBuilder.buildLeaveSubmittedSubject()).thenReturn("Subject");
        when(messageBuilder.buildLeaveSubmittedBody(any(), any(), any(), any(), any())).thenReturn("Body");

        LeaveRequestDTO result = leaveRequestService.submitLeaveRequest(1L, dto);

        assertNotNull(result);
        assertEquals(LeaveStatus.PENDING, result.getStatus());
        verify(leaveRequestRepository, times(1)).save(any(LeaveRequest.class));
    }

    @Test
    void submitLeaveRequest_WhenEndDateBeforeStartDate_ShouldThrowException() {
        LeaveRequestDTO dto = new LeaveRequestDTO();
        dto.setStartDate(LocalDate.now().plusDays(2));
        dto.setEndDate(LocalDate.now());

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        assertThrows(InvalidOperationException.class, () -> leaveRequestService.submitLeaveRequest(1L, dto));
    }

    @Test
    void submitLeaveRequest_WhenEmployeeNotFound_ShouldThrowException() {
        LeaveRequestDTO dto = new LeaveRequestDTO();
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> leaveRequestService.submitLeaveRequest(99L, dto));
    }

    @Test
    void getEmployeeLeaves_ShouldReturnList() {
        when(employeeRepository.existsById(1L)).thenReturn(true);
        when(leaveRequestRepository.findByEmployeeIdOrderByCreatedAtDesc(1L))
                .thenReturn(Collections.singletonList(leaveRequest));

        List<LeaveRequestDTO> result = leaveRequestService.getEmployeeLeaves(1L);

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
    }

    @Test
    void getEmployeeLeaves_WhenEmployeeNotFound_ShouldThrowException() {
        when(employeeRepository.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> leaveRequestService.getEmployeeLeaves(99L));
    }

    @Test
    void updateLeaveStatus_WhenValid_ShouldUpdateAndNotify() {
        // Mock Security Context
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("admin");

        LeaveStatusUpdateDTO updateDTO = new LeaveStatusUpdateDTO();
        updateDTO.setStatus(LeaveStatus.APPROVED);

        when(leaveRequestRepository.findById(1L)).thenReturn(Optional.of(leaveRequest));
        when(leaveRequestRepository.save(any(LeaveRequest.class))).thenReturn(leaveRequest);

        when(messageBuilder.buildLeaveStatusUpdateSubject(any())).thenReturn("Subject");
        when(messageBuilder.buildLeaveStatusUpdateBody(any(), any(), any(), any(), any(), any())).thenReturn("Body");

        LeaveRequestDTO result = leaveRequestService.updateLeaveStatus(1L, updateDTO);

        assertNotNull(result);
        verify(leaveRequestRepository).save(any(LeaveRequest.class));
        verify(notificationProducer).publishLeaveStatusChangeEvent(any(LeaveStatusChangeEvent.class));
    }

    @Test
    void updateLeaveStatus_WhenAlreadyProcessed_ShouldThrowException() {
        leaveRequest.setStatus(LeaveStatus.APPROVED);
        LeaveStatusUpdateDTO updateDTO = new LeaveStatusUpdateDTO();
        updateDTO.setStatus(LeaveStatus.REJECTED);

        when(leaveRequestRepository.findById(1L)).thenReturn(Optional.of(leaveRequest));

        assertThrows(InvalidOperationException.class, () -> leaveRequestService.updateLeaveStatus(1L, updateDTO));
    }
}
