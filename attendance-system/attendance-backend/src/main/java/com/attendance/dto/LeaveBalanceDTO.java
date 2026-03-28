package com.attendance.dto;

import lombok.Data;

@Data
public class LeaveBalanceDTO {

    private Long employeeId;
    private Integer annualLeave;
    private Integer annualUsed;
    private Integer annualRemaining;
    private Integer sickLeave;
    private Integer sickUsed;
    private Integer sickRemaining;
    private Integer personalUsed;
}
