package com.example.attendance.dto;

import lombok.Data;

@Data
public class AttendanceStatsDTO {
    
    private Integer normalDays;
    private Integer lateDays;
    private Integer earlyDays;
    private Integer leaveDays;
    private Integer absentDays;
    
    public AttendanceStatsDTO() {
        this.normalDays = 0;
        this.lateDays = 0;
        this.earlyDays = 0;
        this.leaveDays = 0;
        this.absentDays = 0;
    }
}
