package com.abhishek.ems.service;

import com.abhishek.ems.dto.LeaveRequestDTO;
import com.abhishek.ems.dto.LeaveStatusUpdateDTO;
import com.abhishek.ems.dto.event.LeaveStatusChangeEvent;
import com.abhishek.ems.entity.Employee;
import com.abhishek.ems.entity.LeaveRequest;
import com.abhishek.ems.enums.LeaveStatus;
import com.abhishek.ems.exception.InvalidOperationException;
import com.abhishek.ems.exception.ResourceNotFoundException;
import com.abhishek.ems.notification.NotificationMessageBuilder;
import com.abhishek.ems.repository.EmployeeRepository;
import com.abhishek.ems.repository.LeaveRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class LeaveRequestService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final EmployeeRepository employeeRepository;
    private final NotificationProducer notificationProducer;
    private final NotificationMessageBuilder messageBuilder;

    @Transactional
    public LeaveRequestDTO submitLeaveRequest(Long employeeId, LeaveRequestDTO dto) {
        log.debug("Submitting leave request for employee: {}", employeeId);

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));

        if (dto.getEndDate().isBefore(dto.getStartDate())) {
            throw new InvalidOperationException("End date cannot be before start date");
        }

        LeaveRequest leaveRequest = new LeaveRequest();
        leaveRequest.setEmployee(employee);
        leaveRequest.setStartDate(dto.getStartDate());
        leaveRequest.setEndDate(dto.getEndDate());
        leaveRequest.setReason(dto.getReason());
        leaveRequest.setStatus(LeaveStatus.PENDING);

        LeaveRequest saved = leaveRequestRepository.save(leaveRequest);
        log.info("Leave request submitted successfully with id: {}", saved.getId());

        // Publish notification for the new (pending) leave request
        try {
            String subject = messageBuilder.buildLeaveSubmittedSubject();
            String content = messageBuilder.buildLeaveSubmittedBody(
                    saved.getEmployee().getFullName(),
                    saved.getId(),
                    saved.getStartDate(),
                    saved.getEndDate(),
                    saved.getStatus());

            LeaveStatusChangeEvent event = new LeaveStatusChangeEvent(
                    saved.getId(),
                    saved.getEmployee().getId(),
                    saved.getEmployee().getFullName(),
                    saved.getEmployee().getEmail(),
                    saved.getStartDate(),
                    saved.getEndDate(),
                    saved.getStatus(),
                    saved.getEmployee().getFullName(), // Submitted by self
                    subject,
                    content,
                    java.time.LocalDateTime.now());
            notificationProducer.publishLeaveStatusChangeEvent(event);
        } catch (Exception e) {
            log.error("Failed to publish leave submission event", e);
        }

        return convertToDTO(saved);
    }

    public List<LeaveRequestDTO> getEmployeeLeaves(Long employeeId) {
        log.debug("Fetching leave requests for employee: {}", employeeId);

        if (!employeeRepository.existsById(employeeId)) {
            throw new ResourceNotFoundException("Employee not found with id: " + employeeId);
        }

        return leaveRequestRepository.findByEmployeeIdOrderByCreatedAtDesc(employeeId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public LeaveRequestDTO updateLeaveStatus(Long leaveId, LeaveStatusUpdateDTO statusUpdate) {
        log.debug("Updating leave status for leave id: {}", leaveId);

        LeaveRequest leaveRequest = leaveRequestRepository.findById(leaveId)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found with id: " + leaveId));

        if (!leaveRequest.getStatus().equals(LeaveStatus.PENDING)) {
            throw new InvalidOperationException(
                    "Cannot update status of a leave that is already " + leaveRequest.getStatus());
        }

        leaveRequest.setStatus(statusUpdate.getStatus());
        LeaveRequest updated = leaveRequestRepository.save(leaveRequest);

        log.info("Leave status updated to {} for leave id: {}", statusUpdate.getStatus(), leaveId);

        // Get current user for audit trail
        String updatedBy = org.springframework.security.core.context.SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        // Publish leave status change event
        try {
            String subject = messageBuilder.buildLeaveStatusUpdateSubject(updated.getStatus());
            String content = messageBuilder.buildLeaveStatusUpdateBody(
                    updated.getEmployee().getFullName(),
                    updated.getId(),
                    updated.getStartDate(),
                    updated.getEndDate(),
                    updated.getStatus(),
                    updatedBy);

            LeaveStatusChangeEvent event = new LeaveStatusChangeEvent(
                    updated.getId(),
                    updated.getEmployee().getId(),
                    updated.getEmployee().getFullName(),
                    updated.getEmployee().getEmail(),
                    updated.getStartDate(),
                    updated.getEndDate(),
                    updated.getStatus(),
                    updatedBy,
                    subject,
                    content,
                    java.time.LocalDateTime.now());
            notificationProducer.publishLeaveStatusChangeEvent(event);
        } catch (Exception e) {
            log.error("Failed to publish leave status change event", e);
        }

        return convertToDTO(updated);
    }

    private LeaveRequestDTO convertToDTO(LeaveRequest leaveRequest) {
        LeaveRequestDTO dto = new LeaveRequestDTO();
        dto.setId(leaveRequest.getId());
        dto.setEmployeeId(leaveRequest.getEmployee().getId());
        dto.setEmployeeName(leaveRequest.getEmployee().getFullName());
        dto.setStartDate(leaveRequest.getStartDate());
        dto.setEndDate(leaveRequest.getEndDate());
        dto.setStatus(leaveRequest.getStatus());
        dto.setReason(leaveRequest.getReason());
        return dto;
    }
}
