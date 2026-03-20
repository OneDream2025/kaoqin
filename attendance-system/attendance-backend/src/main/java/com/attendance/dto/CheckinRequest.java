package com.attendance.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CheckinRequest {

    @NotNull(message = "Employee ID is required")
    private Long employeeId;

    @NotBlank(message = "Check-in method is required")
    private String method;

    private Double latitude;

    private Double longitude;

    private String location;

    private String faceData;

    private String fingerprintData;

    private String qrcodeData;
}
