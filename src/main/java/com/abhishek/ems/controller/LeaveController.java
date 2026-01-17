package com.abhishek.ems.controller;

import com.abhishek.ems.dto.ApiResponse;
import com.abhishek.ems.dto.LeaveRequestDTO;
import com.abhishek.ems.dto.LeaveStatusUpdateDTO;
import com.abhishek.ems.service.LeaveRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leaves")
@RequiredArgsConstructor
public class LeaveController {

    private final LeaveRequestService leaveRequestService;

    @PostMapping
    public ResponseEntity<ApiResponse<LeaveRequestDTO>> submitLeaveRequest(
            @RequestParam Long employeeId,
            @Valid @RequestBody LeaveRequestDTO dto) {

        LeaveRequestDTO created = leaveRequestService.submitLeaveRequest(employeeId, dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(created, "Leave request submitted successfully"));
    }

    @GetMapping("/employee/{empId}")
    public ResponseEntity<ApiResponse<List<LeaveRequestDTO>>> getEmployeeLeaves(@PathVariable Long empId) {
        List<LeaveRequestDTO> leaves = leaveRequestService.getEmployeeLeaves(empId);
        return ResponseEntity.ok(ApiResponse.success(leaves, "Leave requests retrieved successfully"));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<LeaveRequestDTO>> updateLeaveStatus(
            @PathVariable Long id,
            @Valid @RequestBody LeaveStatusUpdateDTO statusUpdate) {

        LeaveRequestDTO updated = leaveRequestService.updateLeaveStatus(id, statusUpdate);
        return ResponseEntity.ok(ApiResponse.success(updated, "Leave status updated successfully"));
    }
}
