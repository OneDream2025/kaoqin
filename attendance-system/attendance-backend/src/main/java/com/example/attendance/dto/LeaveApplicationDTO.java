package com.example.attendance.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class LeaveApplicationDTO {
    
    @NotNull(message = "Employee ID cannot be null")
    private Long employeeId;
    
    @NotBlank(message = "Leave type cannot be blank")
    private String leaveType;
    
    @NotNull(message = "Start date cannot be null")
    private LocalDate startDate;
    
    @NotNull(message = "End date cannot be null")
    private LocalDate endDate;
    
    private Integer days;
    
    @NotBlank(message = "Reason cannot be blank")
    private String reason;
    
    private String emergencyContact;
    
    private Boolean isEmergency;
}
