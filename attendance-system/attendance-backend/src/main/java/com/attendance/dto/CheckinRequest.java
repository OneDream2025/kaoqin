package com.attendance.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CheckinRequest {

    @NotNull(message = "员工ID不能为空")
    private Long employeeId;

    @NotBlank(message = "打卡方式不能为空")
    private String method;

    private Double latitude;

    private Double longitude;

    private String location;

    private String faceData;

    private String fingerprintData;

    private String qrcodeData;
}
