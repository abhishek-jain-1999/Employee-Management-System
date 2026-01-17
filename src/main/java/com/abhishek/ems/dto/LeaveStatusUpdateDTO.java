package com.abhishek.ems.dto;

import com.abhishek.ems.enums.LeaveStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LeaveStatusUpdateDTO {

    @NotNull(message = "Status is required")
    private LeaveStatus status;
}
