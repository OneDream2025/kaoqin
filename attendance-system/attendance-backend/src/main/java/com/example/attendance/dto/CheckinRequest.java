package com.example.attendance.dto;

import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CheckinRequest {
    
    @NotNull(message = "Employee ID cannot be null")
    private Long employeeId;
    
    @NotNull(message = "Checkin method cannot be null")
    private String checkinMethod;
    
    private Double latitude;
    
    private Double longitude;
    
    private String location;
}
