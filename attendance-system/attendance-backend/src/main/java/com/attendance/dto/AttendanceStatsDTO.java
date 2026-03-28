package com.attendance.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class AttendanceStatsDTO {

    private Integer normalDays;
    private Integer lateDays;
    private Integer earlyDays;
    private Integer leaveDays;
    private Integer absentDays;
    private Integer totalDays;
}
