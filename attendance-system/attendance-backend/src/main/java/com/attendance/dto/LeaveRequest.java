package com.attendance.dto;

import javax.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
public class LeaveRequest {

    @NotNull(message = "Employee ID cannot be null")
    private Long employeeId;

    @NotNull(message = "Leave type cannot be null")
    private String leaveType;

    @NotNull(message = "Start date cannot be null")
    private LocalDate startDate;

    @NotNull(message = "End date cannot be null")
    private LocalDate endDate;

    @NotNull(message = "Reason cannot be null")
    private String reason;

    private String emergencyContact;

    private Boolean isEmergency = false;
}
