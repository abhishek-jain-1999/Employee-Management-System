package com.abhishek.ems.dto.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NewEmployeeEvent implements Serializable {

    private Long employeeId;
    private String fullName;
    private String email;
    private String departmentName;
    private String subject;
    private String content;
    private LocalDateTime timestamp;
}
