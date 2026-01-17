package com.abhishek.ems.dto.event;

import com.abhishek.ems.enums.LeaveStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LeaveStatusChangeEvent implements Serializable {

    private Long leaveRequestId;
    private Long employeeId;
    private String employeeName;
    private String employeeEmail;
    private LocalDate startDate;
    private LocalDate endDate;
    private LeaveStatus newStatus;
    private String updatedBy;
    private String subject;
    private String content;
    private LocalDateTime timestamp;
}
