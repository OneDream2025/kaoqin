package com.attendance.dto;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class AttendanceRecordDTO {

    private Long id;
    private Long employeeId;
    private String employeeName;
    private LocalDate attendanceDate;
    private LocalTime checkinTime;
    private LocalTime checkoutTime;
    private String checkinMethod;
    private String checkoutMethod;
    private String checkinLocation;
    private String checkoutLocation;
    private String checkinStatus;
    private String checkoutStatus;
    private Integer workDuration;
    private String remark;
    private String status;
    private String statusText;
}
