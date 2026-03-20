package com.attendance.dto;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class LeaveApplicationDTO {

    private Long id;
    private Long employeeId;
    private String employeeName;
    private String leaveType;
    private String leaveTypeName;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer days;
    private String reason;
    private String emergencyContact;
    private Boolean isEmergency;
    private String status;
    private String statusName;
    private Long approverId;
    private String approverName;
    private LocalDateTime approveTime;
    private String approveRemark;
    private LocalDateTime createTime;
}
